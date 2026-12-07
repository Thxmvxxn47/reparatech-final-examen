package cl.reparatech.transacciones.service;
import static cl.reparatech.common.Data.*;
import cl.reparatech.common.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import java.util.*;
import org.springframework.http.*;
import cl.reparatech.transacciones.repository.*;
import org.springframework.stereotype.Service;
import java.time.*;
@Service public class VentaService {
    private final VentaRepository repo;
    private final Remote remote;
    public VentaService(VentaRepository repo, Remote remote) {
        this.repo=repo;
        this.remote=remote;
    }
    private ObjectNode view(ObjectNode row) {
        return row;
    }
    public synchronized Object listar() {
        recuperar();
        return repo.list().stream().map(this::view).toList();
    }
    public synchronized Object buscar(String id) {
        recuperar();
        return view(repo.get(id));
    }
    private ObjectNode movimiento(JsonNode item,int delta) {
        return obj().put("id",item.path("id").asText()).put("delta",delta);
    }
    private Object aplicar(ObjectNode job) {
        String key=job.path("clave").asText();
        try {
            if(!job.path("cambios").isEmpty())remote.call("dispositivos","/movimientos",HttpMethod.POST,job);
        }
        catch(org.springframework.web.server.ResponseStatusException e) {
            if(Set.of(400,404,409).contains(e.getStatusCode().value()))repo.cerrar(key);
            throw e;
        }
        var sale=repo.save((ObjectNode)job.get("venta"));
        repo.cerrar(key);
        return sale;
    }
    private void recuperar() {
        for(var job:repo.pendientes())try {
            aplicar(job);
        }
        catch(org.springframework.web.server.ResponseStatusException e) {
            if(!Set.of(400,404,409).contains(e.getStatusCode().value()))throw e;
        }
    }
    private Object registrar(String key,ObjectNode sale,ArrayNode changes) {
        var job=obj().put("clave",key);
        job.set("venta",sale);
        job.set("cambios",changes);
        repo.pendiente(key,job);
        return aplicar(job);
    }
    public synchronized Object comprar(ObjectNode input) {
        recuperar();
        String ref=required(input,"referencia"),email=required(input,"correo");
        int total=number(input,"total");
        var ids=input.path("servicios");
        if(!email.contains("@")||ref.length()>100||!ids.isArray()||ids.isEmpty()||ids.size()>30)throw error(400,"Compra incompleta");
        for(var old:repo.list())if(ref.equals(old.path("referencia").asText())) {
            var previous=arr();
            for(var i:old.path("items"))previous.add(i.path("id"));
            if(!previous.equals(ids)||old.path("total").asInt()!=total||!email.equals(old.path("correo").asText())||old.path("estado").asText().equals("Anulada"))throw error(409,"Referencia utilizada");
            return old;
        }
        var productos=remote.read("dispositivos","");
        var servicios=remote.read("servicios","");
        var items=arr();
        var cambios=arr();
        long sum=0;
        for(var id:ids) {
            JsonNode article=null;
            boolean product=false;
            for(var p:productos)if(p.path("id").equals(id)) {
                article=p;
                product=true;
                break;
            }
            if(article==null)for(var s:servicios)if(s.path("id").equals(id)) {
                article=s;
                break;
            }
            if(article==null)throw error(409,"Artículo no disponible");
            int price=remote.call("precios","",HttpMethod.POST,article).asInt();
            sum+=price;
            var item=obj().put("id",id.asText()).put("precio",price).put("nombre",article.path("nombre").asText()).put("tipo",product?"producto":"servicio");
            items.add(item);
            if(product)cambios.add(movimiento(item,-1));
        }
        if(sum!=total)throw error(409,"El precio cambió");
        var sale=obj().put("id",UUID.randomUUID().toString()).put("referencia",ref).put("correo",email).put("total",total).put("fecha",Instant.now().toString()).put("estado","Pagada (simulación)").put("controlStock",true);
        sale.set("devoluciones",arr());
        sale.set("items",items);
        for(String field:List.of("cliente","entrega"))if(input.has(field))sale.set(field,input.get(field));
        return registrar("venta-"+sale.path("id").asText(),sale,cambios);
    }
    public synchronized Object anular(String id, ObjectNode input) {
        recuperar();
        String motivo=required(input,"motivo");
        var sale=repo.get(id);
        if(sale.path("estado").asText().equals("Anulada")||!sale.path("devoluciones").isEmpty())throw error(409,"La venta ya tiene reintegros");
        sale.put("estado","Anulada").put("motivo",motivo).put("fechaAnulacion",Instant.now().toString());
        var changes=arr();
        if(sale.path("controlStock").asBoolean())for(var item:sale.path("items"))if(item.path("tipo").asText().equals("producto"))changes.add(movimiento(item,1));
        return registrar("anular-"+id,sale,changes);
    }
    public synchronized Object reintegrar(String id, ObjectNode input) {
        recuperar();
        var sale=repo.get(id);
        String motivo=required(input,"motivo");
        if(motivo.length()>250)throw error(400,"Motivo demasiado largo");
        if(sale.path("estado").asText().equals("Anulada"))throw error(409,"Venta anulada");
        int line=number(input,"linea");
        var item=sale.path("items").path(line);
        if(!item.has("precio")||!(item.path("tipo").asText().equals("producto")||!item.has("tipo")&&item.path("id").asText().startsWith("D"))||number(input,"importe")!=item.get("precio").asInt())throw error(400,"Línea inválida");
        var returns=sale.withArray("devoluciones");
        for(var r:returns)if(r.path("linea").asInt()==line) {
            if(motivo.equals(r.path("motivo").asText()))return sale;
            throw error(409,"Unidad devuelta");
        }
        returns.add(obj().put("linea",line).put("motivo",motivo).put("productoId",item.path("id").asText()).put("importe",number(input,"importe")).put("fecha",Instant.now().toString()));
        sale.put("estado",returns.size()==sale.path("items").size()?"Devuelta":"Devolución parcial");
        var changes=arr();
        if(sale.path("controlStock").asBoolean())changes.add(movimiento(item,1));
        return registrar("devolver-"+id+"-"+line,sale,changes);
    }
}
