package cl.reparatech.piezas.service;
import static cl.reparatech.common.Data.*;
import cl.reparatech.common.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import java.util.*;
import org.springframework.http.*;
import cl.reparatech.piezas.repository.*;
import org.springframework.stereotype.Service;
import java.time.*;
@Service public class RepuestoService {
    private final RepuestoRepository repo;
    private final Remote remote;
    public RepuestoService(RepuestoRepository repo, Remote remote) {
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
    public synchronized Object ajustar(String id, ObjectNode input) {
        var r=repo.get(id);
        if(!input.path("delta").isIntegralNumber())throw error(400,"Cantidad inválida");
        int n=r.path("stock").asInt()+input.get("delta").asInt();
        if(n<0)throw error(409,"Stock insuficiente");
        return repo.save(r.put("stock",n));
    }
}
