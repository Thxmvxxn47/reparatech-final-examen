import {createServer} from 'node:http'
import {services, origin, endpoint} from '../domains.js'

export function fail(status, message) { throw Object.assign(new Error(message), {status}) }
export const integer = (n, label) => {
  if (!Number.isSafeInteger(n) || n < 0) fail(400, label + ' debe ser un entero mayor o igual a cero')
  return n
}
export const required = (value,label) => {
  if (typeof value !== 'string' || !value.trim()) fail(400, 'Completa ' + label)
  return value.trim()
}
export async function readBody(req) {
  let size = 0
  const chunks = []
  for await (const chunk of req) {
    size += chunk.length
    if (size > 64000) fail(413,'Solicitud demasiado grande')
    chunks.push(chunk)
  }
  if (!size) return {}
  try { return JSON.parse(Buffer.concat(chunks).toString()) } catch { fail(400,'JSON inválido') }
}
export function reply(res,status,data) {
  res.writeHead(status,{'Content-Type':'application/json; charset=utf-8','Cache-Control':'no-store'})
  res.end(JSON.stringify(data))
}
export async function call(name, parts=[], method='GET', body) {
  const response = await fetch(origin(name) + endpoint(name) + parts.map(p=>'/'+encodeURIComponent(p)).join(''), {
    method, headers:{'x-internal-key':process.env.REPARATECH_GATEWAY_SECRET,'Content-Type':'application/json'},
    body:body === undefined ? undefined : JSON.stringify(body), signal:AbortSignal.timeout(8000),
  })
  const data = await response.json()
  if (!response.ok) fail(response.status,data.error || data.message || 'Dependencia no disponible')
  return data
}
export function listen(name,handler) {
  const key = process.env.REPARATECH_GATEWAY_SECRET
  if (!key) throw Error('Falta REPARATECH_GATEWAY_SECRET')
  createServer(async (req,res)=>{
    try {
      const path = new URL(req.url,origin(name)).pathname
      if (path === '/health' && req.method === 'GET') return reply(res,200,{name,pid:process.pid})
      if (req.headers['x-internal-key'] !== key) fail(403,'Acceso interno')
      const [prefix, domain, ...parts] = path.split('/').slice(1).map(decodeURIComponent)
      if (prefix !== 'interno' || domain !== services[name][1]) fail(404,'Ruta desconocida')
      const result = await handler(req.method,parts,await readBody(req))
      reply(res, result.status ?? 200, result.data)
    } catch (error) {
      if (!error.status) console.error(name,error.message)
      reply(res,error.status || 503,{error:error.status ? error.message : 'Servicio temporalmente no disponible'})
    }
  }).listen(services[name][0],'127.0.0.1')
}
