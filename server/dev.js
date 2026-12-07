import {spawn} from 'node:child_process'
import {randomBytes} from 'node:crypto'
import {delimiter} from 'node:path'
import {setTimeout as delay} from 'node:timers/promises'
import {fileURLToPath} from 'node:url'
import {createServer} from 'node:net'
import {services} from './domains.js'

const path=file=>fileURLToPath(new URL(file,import.meta.url))
const env={...process.env,REPARATECH_GATEWAY_SECRET:randomBytes(32).toString('hex')}
const children=[]
let stopping=false
function stop(code) {
  if(stopping) return
  stopping=true
  for(const child of children) child.kill()
  process.exitCode=code
}
function start(command,...args) {
  const child=spawn(command,args,{env,stdio:'inherit'})
  children.push(child)
  child.on('exit',code=>stop(code ?? 1))
  child.on('error',error=>{console.error(error.message);stop(1)})
}
process.on('SIGINT',()=>stop(0)); process.on('SIGTERM',()=>stop(0))
const ports=[4100,...Object.values(services).map(([port])=>port),5173]
await Promise.all(ports.map(port=>new Promise((resolve,reject)=>{
  const probe=createServer().once('error',()=>reject(Error('Puerto '+port+' ocupado. Cierra la instancia anterior de ReparaTech.')))
  probe.listen(port,'127.0.0.1',()=>probe.close(resolve))
})))
function launch(directory) {
  const classpath=[path('../microservicios/'+directory+'/'+directory+'.jar'),path('../infraestructura/infraestructura.jar'),path('../runtime/lib/*')].join(delimiter)
  start('java','-Xms16m','-Xmx100m','-Xss512k','-XX:+UseSerialGC','-XX:ActiveProcessorCount=2','-cp',classpath,'cl.reparatech.'+directory+'.Application')
}
async function waitFor(url) {
  for(let attempt=0;attempt<240 && !stopping;attempt++){
    try { if((await fetch(url,{signal:AbortSignal.timeout(2000)})).ok)return } catch {}
    await delay(500)
  }
  if(!stopping){console.error('Tiempo de inicio agotado: '+url);stop(1)}
}
for(const batch of [['cuentas','personas'],['identidad','piezas','tarifas'],['prestaciones','clasificacion','equipos'],['publicaciones','trabajos','especialistas'],['estadisticas','postventa','transacciones']]) {
  if(stopping)break
  for(const dir of batch) launch(dir)
  await Promise.all(batch.map(dir=>{
    const [port]=Object.values(services).find(([,directory])=>directory===dir)
    return waitFor('http://127.0.0.1:'+port+(dir==='identidad'?'/interno/identidad/salud':'/health'))
  }))
}
if(stopping) process.exit(1)
start(process.execPath,path('../api-gateway/index.js'))
for(let attempt=0;attempt<120 && !stopping;attempt++) {
  try {
    const result=await fetch('http://127.0.0.1:4100/api/estado',{signal:AbortSignal.timeout(3000)})
    const {servicios}=await result.json()
    if(servicios.length===15 && servicios.every(s=>s.activo)) {
      console.log('ReparaTech: 14 servicios de negocio y Gateway activos.')
      if(!process.argv.includes('--solo-backend')) start(process.execPath,path('../node_modules/vite/bin/vite.js'),'--host','127.0.0.1','--strictPort')
      break
    }
  } catch {}
  if(attempt===119){console.error('Falló el inicio de los servicios');stop(1)}
  else await delay(500)
}
