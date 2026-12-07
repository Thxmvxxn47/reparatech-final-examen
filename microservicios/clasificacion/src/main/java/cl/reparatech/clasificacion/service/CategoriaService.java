package cl.reparatech.clasificacion.service;
import static cl.reparatech.common.Data.*;
import cl.reparatech.common.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import java.util.*;
import org.springframework.http.*;
import cl.reparatech.clasificacion.repository.*;
import org.springframework.stereotype.Service;
import java.time.*;
@Service public class CategoriaService {
    private final CategoriaRepository repo;
    private final Remote remote;
    public CategoriaService(CategoriaRepository repo, Remote remote) {
        this.repo=repo;
        this.remote=remote;
    }
    private ObjectNode view(ObjectNode row) {
        return row;
    }
    public Object listar() {
        return repo.list().stream().map(this::view).toList();
    }
    public Object buscar(String id) {
        return view(repo.get(id));
    }
    private Object guardar(String id,ObjectNode input) {
        ObjectNode old=id==null?obj():repo.get(id);
        ObjectNode row=old.deepCopy();
        if(id==null)row.put("id",repo.next());
        for(String field:"nombre descripcion icono".split(" "))if(input.has(field))row.set(field,input.get(field));
        required(row,"nombre");
        if(repo.list().stream().anyMatch(r->!r.path("id").equals(row.path("id"))&&r.path("nombre").asText().equalsIgnoreCase(row.path("nombre").asText())))throw error(409,"Categoría duplicada");
        return view(repo.save(row));
    }
    public synchronized Object crear(ObjectNode input) {
        return guardar(null,input);
    }
    public synchronized Object editar(String id, ObjectNode input) {
        return guardar(id,input);
    }
    public synchronized Object eliminar(String id) {
        repo.delete(id);
        return obj().put("eliminado",true);
    }
}
