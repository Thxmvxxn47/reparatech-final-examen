import {createServer} from 'node:http'
import {services, origin, endpoint} from '../server/domains.js'
import {publicReads,routes} from './routes.js'
import {readBody,reply,fail} from '../server/shared/http.js'

const key = process.env.REPARATECH_GATEWAY_SECRET
if (!key) throw Error('Falta la clave interna')
async function health(name) {
  const [port] = services[name]
  try {
    const url = origin(name) + (name === 'identidad' ? endpoint(name)+'/salud' : '/health')
    const response = await fetch(url,{signal:AbortSignal.timeout(2000)})
    const data = await response.json()
    return {name,port,pid:data.pid,activo:response.ok && data.name === name && Number.isInteger(data.pid)}
  } catch {return {name,port,activo:false}}
}
createServer(async(req,res)=>{
  try {
    const path = new URL(req.url,'http://localhost').pathname
    if (path === '/api/estado' && req.method === 'GET') {
      const servicios = [{name:'gateway',port:4100,pid:process.pid,activo:true},...await Promise.all(Object.keys(services).map(health))]
      return reply(res,200,{fecha:new Date().toISOString(),servicios})
    }
    const [api,area,alias,...parts] = path.split('/').slice(1).map(decodeURIComponent)
    if(api!=='api' || area!=='reparaciones' || !Object.hasOwn(routes,alias) ||
       parts.some(p=>!p || !/^[\w-]+$/.test(p)) || parts.length>2) fail(404,'Ruta no disponible')
    const method = req.method
    let target=routes[alias]
    let tail=parts
    let access='staff'
    const [id,action]=parts
    if (publicReads.has(alias) && method==='GET') access='public'
    if (alias==='usuarios') access='admin'
    if (alias==='sesion') {
      if (!(parts.length===0 && ['GET','DELETE'].includes(method) || parts.length===1 && (id==='renovar' && method==='POST' || id==='perfil' && method==='PUT'))) fail(404,'Ruta no disponible')
      tail=['sesion',...parts]; access='public'
    } else if (['usuarios','clientes'].includes(alias) && parts.length===1 && id==='login' && method==='POST') {
      target='identidad'; tail=[alias,'login']; access='public'
    } else if (alias==='clientes' && id==='registro' && parts.length===1 && method==='POST') {
      tail=['registro']; access='public'
    } else if (alias==='compras' && action==='devolucion' && method==='PUT') {
      target='devoluciones'; tail=[id]
    } else if(alias==='compras' && !parts.length && method==='POST') access='public'
    else if (alias==='resumen-ventas') {
      if (method!=='GET' || parts.length) fail(404,'Ruta no disponible')
    }
    // Whitelist the public surface before forwarding, including item IDs.
    if (target!=='identidad' && target!=='devoluciones' && parts.length) {
      const special=alias==='clientes' && id==='registro' && method==='POST'
      if (!special && (!/^(?:\d+|(?:OT-|SE|RP|D)[\w-]+|[a-f\d]{8}-[a-f\d-]{27})$/i.test(id) ||
          (action && !(method==='PUT' && ({compras:'anulacion',ordenes:'estado',repuestos:'stock'})[alias]===action)))) fail(404,'Ruta no disponible')
    }
    const headers={'Content-Type':'application/json','x-internal-key':key,cookie:req.headers.cookie || ''}
    if(access!=='public') {
      const auth=await fetch(origin('identidad')+endpoint('identidad')+'/sesion',{headers,signal:AbortSignal.timeout(4000)})
      if(!auth.ok) fail(auth.status,'Inicia sesión en el panel')
      if(access==='admin' && (await auth.json()).rol!=='administrador') fail(403,'Se requiere rol administrador')
    }
    const body=['POST','PUT'].includes(method) ? JSON.stringify(await readBody(req)) : undefined
    const result=await fetch(origin(target)+endpoint(target)+tail.map(p=>'/'+encodeURIComponent(p)).join(''),{method,headers,body,signal:AbortSignal.timeout(18000)})
    const cookies=result.headers.getSetCookie()
    if(cookies.length) res.setHeader('Set-Cookie',cookies)
    const data=await result.json()
    reply(res,result.status,result.ok ? data : {error:data.message || data.error || 'No se pudo completar la operación'})
  } catch(error) {reply(res,error.status || 502,{error:error.status ? error.message : 'Servicio temporalmente no disponible'})}
}).listen(4100,'127.0.0.1')
