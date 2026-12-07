package cl.reparatech.especialistas.service;
import static cl.reparatech.common.Data.*;
import cl.reparatech.common.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import java.util.*;
import org.springframework.http.*;
import cl.reparatech.especialistas.repository.*;
import org.springframework.stereotype.Service;
import java.time.*;
@Service public class TecnicoService {
    private final TecnicoRepository repo;
    private final Remote remote;
    public TecnicoService(TecnicoRepository repo, Remote remote) {
        this.repo=repo;
        this.remote=remote;
    }
    private ObjectNode view(ObjectNode row) {
        long n=0;
        for(var o:remote.read("ordenes",""))if(o.path("tecnicoId").asText().equals(row.path("id").asText())&&!Set.of("Cancelado","Listo para retirar").contains(o.path("estado").asText()))n++;
        row.put("ordenesActivas",n);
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
        for(String field:"nombre apellido correo telefono especialidad activo".split(" "))if(input.has(field))row.set(field,input.get(field));
        required(row,"nombre");
        required(row,"apellido");
        return view(repo.save(row));
    }
    public synchronized Object crear(ObjectNode input) {
        return guardar(null,input);
    }
    public synchronized Object editar(String id, ObjectNode input) {
        return guardar(id,input);
    }
    public synchronized Object eliminar(String id) {
        for(var o:remote.read("ordenes",""))if(o.path("tecnicoId").asText().equals(id))throw error(409,"Tiene órdenes asociadas");
        repo.delete(id);
        return obj().put("eliminado",true);
    }
    public Object ficha(String id) {
        return repo.get(id);
    }
}
