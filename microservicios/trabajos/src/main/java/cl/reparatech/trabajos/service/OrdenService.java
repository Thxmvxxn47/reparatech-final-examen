package cl.reparatech.trabajos.service;
import static cl.reparatech.common.Data.*;
import cl.reparatech.common.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import java.util.*;
import org.springframework.http.*;
import cl.reparatech.trabajos.repository.*;
import org.springframework.stereotype.Service;
import java.time.*;
@Service public class OrdenService {
    private final OrdenRepository repo;
    private final Remote remote;
    public OrdenService(OrdenRepository repo, Remote remote) {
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
        if(id==null)row.put("id","OT-"+UUID.randomUUID());
        for(String field:"clienteId tecnicoId dispositivo marca falla servicioId prioridad fechaEstimada notas diagnostico estado repuestosUsados costoTotal".split(" "))if(input.has(field))row.set(field,input.get(field));
        required(row,"dispositivo");
        required(row,"falla");
        remote.read("clientes","/"+required(row,"clienteId"));
        remote.read("tecnicos","/ficha/"+required(row,"tecnicoId"));
        if(!row.has("estado"))row.put("estado","Recibido");
        estadoValido(row);
        if(!row.has("repuestosUsados"))row.set("repuestosUsados",arr());
        if(id==null)row.put("fechaIngreso",LocalDate.now(ZoneId.of("America/Santiago")).toString());
        if(row.has("costoTotal"))number(row,"costoTotal");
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
    private void estadoValido(JsonNode r) {
        if(!Set.of("Recibido","En diagnóstico","En reparación","Listo para retirar","Cancelado").contains(r.path("estado").asText()))throw error(400,"Estado inválido");
    }
    public synchronized Object cambiarEstado(String id, ObjectNode input) {
        estadoValido(input);
        return repo.save(repo.get(id).put("estado",input.path("estado").asText()));
    }
}
