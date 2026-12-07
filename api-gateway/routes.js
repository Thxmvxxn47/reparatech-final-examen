// Public aliases and privileges. Internal service names and paths stay server-side.
export const routes = {
  servicios:'servicios', categorias:'categorias', dispositivos:'dispositivos', blogs:'blogs',
  repuestos:'repuestos', ordenes:'ordenes', tecnicos:'tecnicos', clientes:'clientes',
  usuarios:'usuarios', compras:'compras', sesion:'identidad', 'resumen-ventas':'reportes',
}
export const publicReads = new Set(['servicios','categorias','dispositivos','blogs'])
