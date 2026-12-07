// Ports are stable so an individual service can be restarted independently.
export const services = {
  devoluciones: [4101, 'postventa'], identidad: [4102, 'identidad'],
  servicios: [4103, 'prestaciones'], categorias: [4104, 'clasificacion'],
  dispositivos: [4105, 'equipos'], blogs: [4106, 'publicaciones'],
  repuestos: [4107, 'piezas'], ordenes: [4108, 'trabajos'],
  tecnicos: [4109, 'especialistas'], clientes: [4110, 'personas'],
  usuarios: [4111, 'cuentas'], compras: [4112, 'transacciones'],
  precios: [4113, 'tarifas'], reportes: [4114, 'estadisticas'],
}
export const origin = name => 'http://127.0.0.1:' + services[name][0]
export const endpoint = name => '/interno/' + services[name][1]
