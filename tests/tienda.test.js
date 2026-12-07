import {test} from 'node:test'
import assert from 'node:assert/strict'
import {randomUUID} from 'node:crypto'
const root=(process.env.REPARATECH_TEST_URL || 'http://127.0.0.1:5173')+'/api/reparaciones/'
let cookie
async function api(path,method='GET',body,status=200) {
  const response=await fetch(root+path,{method,headers:{'Content-Type':'application/json',cookie:cookie || ''},body:body===undefined?undefined:JSON.stringify(body)})
  const data=await response.json()
  assert.equal(response.status,status,JSON.stringify(data))
  if(response.headers.has('set-cookie')) cookie=response.headers.getSetCookie().at(-1).split(';')[0]
  return data
}
test('Las diez cuentas originales acceden con el rol correspondiente',async()=>{
  for(const [name,role] of Object.entries({encargado:'encargado',admin:'administrador',recepcion:'recepcionista',tecnico:'tecnico','victor.gutierrez':'tecnico','carlos.ramirez':'tecnico','mizahel.huaman':'tecnico','sebastian.covarrubias':'tecnico','matias.estobar':'tecnico','rodrigo.chacon':'cliente'})) {
    const group=role==='cliente'?'clientes':'usuarios'
    const account=await api(group+'/login','POST',{correo:name+'@reparatech.cl',password:'1234'})
    assert.equal(account.rol || 'cliente',role)
    assert.equal(account.password,undefined)
  }
  await api('sesion','DELETE')
})
test('CRUD de equipos, ventas concurrentes, devolución parcial, inventario y ventas netas',async()=>{
  await api('usuarios/login','POST',{correo:'admin@reparatech.cl',password:'1234'})
  const initial=await api('resumen-ventas')
  const product=await api('dispositivos','POST',{nombre:'Equipo prueba',categoria:'Smartphones',precio:9000,stock:2},201)
  const path='dispositivos/'+product.id
  const readStock=async()=>(await api(path)).stock
  assert.equal((await api(path,'PUT',{precio:10000})).precio,10000)
  const payload={correo:'demo@example.com',referencia:randomUUID(),servicios:[product.id,product.id],total:20000}
  const purchases=await Promise.all([api('compras','POST',payload,201),api('compras','POST',payload,201)])
  assert.equal(purchases[0].id,purchases[1].id)
  assert.equal(await readStock(),0)
  await api('compras','POST',{...payload,referencia:randomUUID()},409)
  const sale='compras/'+purchases[0].id
  const refund={linea:0,motivo:'Unidad defectuosa'}
  assert.equal((await api(sale+'/devolucion','PUT',refund)).estado,'Devolución parcial')
  await api(sale+'/devolucion','PUT',refund)
  assert.equal(await readStock(),1)
  const partial=await api('resumen-ventas')
  assert.equal(partial.neto-initial.neto,10000)
  assert.equal(partial.reembolsos-initial.reembolsos,10000)
  await api(sale+'/anulacion','PUT',{motivo:'Duplicaría el reintegro'},409)
  await api(sale+'/devolucion','PUT',{...refund,linea:4},400)
  assert.equal((await api(sale+'/devolucion','PUT',{...refund,linea:1})).estado,'Devuelta')
  assert.equal(await readStock(),2)
  assert.equal((await api('resumen-ventas')).neto,initial.neto)
  await api(path,'DELETE')
  await api(path,'GET',undefined,404)
  assert.ok(!(await api('dispositivos')).some(d=>d.id===product.id))
  assert.equal((await api(sale)).items[0].nombre,'Equipo prueba')
})
test('Operaciones reales de los demás servicios y aislamiento de rutas privadas',async()=>{
  await api('usuarios/login','POST',{correo:'admin@reparatech.cl',password:'1234'})
  const cats=await api('categorias')
  assert.ok(cats.some(c=>c.nombre==='Smartphones'))
  const article=(await api('blogs'))[0]
  assert.ok((await api('blogs/'+article.id)).contenido)
  const part=(await api('repuestos'))[0]
  assert.equal((await api('repuestos/'+part.id+'/stock','PUT',{delta:1})).stock,part.stock+1)
  await api('repuestos/'+part.id+'/stock','PUT',{delta:-1})
  assert.ok((await api('tecnicos')).every(t=>Number.isInteger(t.ordenesActivas)))
  await api('usuarios/credencial','POST',{correo:'admin@reparatech.cl'},404)
  await api('dispositivos/movimientos','POST',{},404)
  await api('sesion','DELETE')
})
