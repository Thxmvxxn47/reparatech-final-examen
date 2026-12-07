package cl.reparatech.equipos.service;
import static cl.reparatech.common.Data.*;
import cl.reparatech.common.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import java.util.*;
import org.springframework.http.*;
import cl.reparatech.equipos.repository.*;
import org.springframework.stereotype.Service;
import java.time.*;
@Service public class ProductoService {
    private final ProductoRepository repo;
    private final Remote remote;
    public ProductoService(ProductoRepository repo, Remote remote) {
        this.repo=repo;
        this.remote=remote;
    }
    private ObjectNode view(ObjectNode row) {
        if(row.path("archivado").asBoolean())throw error(404,"Producto eliminado");
        return row;
    }
    public Object listar() {
        return repo.list().stream().filter(r->!r.path("archivado").asBoolean()).map(this::view).toList();
    }
    public Object buscar(String id) {
        return view(repo.get(id));
    }
    private Object guardar(String id,ObjectNode input) {
        ObjectNode old=id==null?obj():repo.get(id);
        if(old.path("archivado").asBoolean())throw error(404,"Producto eliminado");
        ObjectNode row=old.deepCopy();
        if(id==null)row.put("id","D"+UUID.randomUUID());
        for(String field:"nombre marca categoria descripcion precio stock imagen".split(" "))if(input.has(field))row.set(field,input.get(field));
        required(row,"nombre");
        required(row,"categoria");
        number(row,"precio");
        number(row,"stock");
        if(!row.has("fallas_comunes"))row.set("fallas_comunes",arr());
        return view(repo.save(row));
    }
    public synchronized Object crear(ObjectNode input) {
        return guardar(null,input);
    }
    public synchronized Object editar(String id, ObjectNode input) {
        return guardar(id,input);
    }
    public synchronized Object eliminar(String id) {
        repo.save(repo.get(id).put("archivado",true));
        return obj().put("eliminado",true);
    }
    @org.springframework.transaction.annotation.Transactional
    public synchronized Object mover(ObjectNode input) {
        String key=required(input,"clave");
        var changes=input.path("cambios");
        if(!changes.isArray())throw error(400,"Movimiento inválido");
        var logged=repo.movimientos(key);
        if(!logged.isEmpty()) {
            if(!logged.get(0).equals(changes.toString()))throw error(409,"Movimiento en conflicto");
            return true;
        }
        for(var change:changes) {
            var row=repo.get(required(change,"id"));
            if(!change.path("delta").isInt()||change.get("delta").asInt()==0)throw error(400,"Cantidad inválida");
            int delta=change.get("delta").asInt();
            int stock=Math.addExact(row.path("stock").asInt(),delta);
            if(stock<0||delta<0&&row.path("archivado").asBoolean())throw error(409,"Stock insuficiente");
            repo.save(row.put("stock",stock));
        }
        repo.registrar(key,changes.toString());
        return true;
    }
}
