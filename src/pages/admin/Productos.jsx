import {useState} from 'react'
import {dispositivosDB,categoriasDB,formatCLP} from '../../data/db'
import {Modal,Confirm} from '../../components/ui'
export default function Productos({toast}) {
  const [rows,setRows]=useState(dispositivosDB.getAll)
  const [form,setForm]=useState(null)
  const [remove,setRemove]=useState(null)
  const [busy,setBusy]=useState(false)
  const categories=[...new Set([...categoriasDB.getAll().map(c=>c.nombre),...rows.map(r=>r.categoria)])]
  function field(key,value){setForm({...form,[key]:value})}
  async function save(event) {
    event.preventDefault();setBusy(true)
    try {
      const data={...form,precio:Number(form.precio),stock:Number(form.stock)}
      if(form.id) await dispositivosDB.update(form.id,data)
      else await dispositivosDB.create(data)
      setRows(dispositivosDB.getAll());setForm(null);toast('Producto guardado')
    } catch(error){toast(error.message,'error')} finally{setBusy(false)}
  }
  async function erase() {
    setBusy(true)
    try {
      await dispositivosDB.delete(remove.id)
      setRows(dispositivosDB.getAll());setRemove(null);toast('Producto eliminado')
    } catch(error){toast(error.message,'error')} finally{setBusy(false)}
  }
  return <section className="a-card">
    <div className="a-card-header"><h5>Productos de la tienda</h5>
      <button className="btn btn-primary" onClick={()=>setForm({nombre:'',marca:'',categoria:categories[0] || 'Smartphones',precio:'',stock:'',imagen:''})}>Nuevo producto</button></div>
    <div className="table-responsive"><table className="rt-table"><thead><tr><th>Producto</th><th>Categoría</th><th>Precio</th><th>Stock</th><th>Acciones</th></tr></thead>
      <tbody>{rows.map(p=><tr key={p.id}><td>{p.nombre}</td><td>{p.categoria}</td><td>{formatCLP(p.precio)}</td><td>{p.stock}</td>
        <td><button className="btn btn-sm btn-outline-primary me-2" onClick={()=>setForm({...p})}>Editar</button>
        <button className="btn btn-sm btn-outline-danger" onClick={()=>setRemove(p)}>Eliminar</button></td></tr>)}</tbody></table></div>
    {form && <Modal open title={form.id?'Editar producto':'Nuevo producto'} onClose={()=>setForm(null)}>
      <form onSubmit={save}>
        {['nombre','marca'].map(k=><label key={k} className="d-block mb-2 text-capitalize">{k}<input className="f-input" required={k==='nombre'} value={form[k] || ''} onChange={e=>field(k,e.target.value)}/></label>)}
        <label className="d-block mb-2">Categoría<select className="f-input" value={form.categoria} onChange={e=>field('categoria',e.target.value)}>{categories.map(c=><option key={c}>{c}</option>)}</select></label>
        {['precio','stock'].map(k=><label className="d-block mb-2 text-capitalize" key={k}>{k}<input className="f-input" type="number" min="0" step="1" required value={form[k]} onChange={e=>field(k,e.target.value)}/></label>)}
        <label className="d-block mb-3">Imagen (opcional)<input className="f-input" value={form.imagen || ''} onChange={e=>field('imagen',e.target.value)}/></label>
        <button className="btn btn-primary" disabled={busy}>Guardar producto</button>
      </form></Modal>}
    {remove && <Confirm open msg={'¿Eliminar '+remove.nombre+' de la tienda?'} onConfirm={erase} onCancel={()=>setRemove(null)}/>}
  </section>
}
