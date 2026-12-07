import {useState} from 'react'
import {comprasDB,formatCLP} from '../../data/db'
export default function Devolucion({venta,onUpdate,toast}) {
  const [line,setLine]=useState('')
  const [reason,setReason]=useState('')
  const [busy,setBusy]=useState(false)
  const available=venta.items.map((item,index)=>({item,index})).filter(({item,index})=>
    (item.tipo==='producto' || !item.tipo && String(item.id).startsWith('D')) && !venta.devoluciones?.some(d=>d.linea===index))
  async function submit(event) {
    event.preventDefault();setBusy(true)
    try {
      await comprasDB.devolver(venta.id,Number(line),reason)
      setLine('');setReason('');onUpdate();toast('Devolución registrada')
    } catch(error){toast(error.message,'error')} finally{setBusy(false)}
  }
  return <>
    {venta.devoluciones?.map(d=><small className="d-block" key={d.linea}>Devuelto: {venta.items[d.linea].nombre} · {formatCLP(d.importe)} · {d.motivo}</small>)}
    {venta.estado!=='Anulada' && available.length>0 && <form onSubmit={submit}>
      <select className="f-input" aria-label="Unidad a devolver" required value={line} onChange={e=>setLine(e.target.value)}>
        <option value="">Seleccionar unidad</option>{available.map(({item,index})=><option key={index} value={index}>{index+1}. {item.nombre} · {formatCLP(item.precio)}</option>)}</select>
      <input className="f-input" aria-label="Motivo de devolución" placeholder="Motivo de devolución" maxLength="250" required value={reason} onChange={e=>setReason(e.target.value)}/>
      <button className="btn-rt btn-ghost-rt" disabled={busy || line==='' || !reason.trim()}>Devolver unidad</button>
    </form>}
  </>
}
