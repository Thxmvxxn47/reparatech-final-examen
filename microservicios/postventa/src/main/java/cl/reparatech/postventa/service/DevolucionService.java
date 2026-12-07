package cl.reparatech.postventa.service;
import static cl.reparatech.common.Data.*;
import cl.reparatech.common.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import java.util.*;
import org.springframework.http.*;
import cl.reparatech.postventa.repository.*;
import org.springframework.stereotype.Service;
import java.time.*;
@Service public class DevolucionService {
    private final DevolucionRepository repo;
    private final Remote remote;
    public DevolucionService(DevolucionRepository repo, Remote remote) {
        this.repo=repo;
        this.remote=remote;
    }
    public synchronized Object devolver(String id, ObjectNode input) {
        int linea=number(input,"linea");
        required(input,"motivo");
        var item=repo.venta(id).path("items").path(linea);
        if(!item.has("precio"))throw error(400,"Línea inválida");
        input.set("importe",item.get("precio"));
        return repo.reintegrar(id,input);
    }
}
