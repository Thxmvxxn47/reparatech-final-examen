package cl.reparatech.publicaciones.service;
import static cl.reparatech.common.Data.*;
import cl.reparatech.common.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import java.util.*;
import org.springframework.http.*;
import cl.reparatech.publicaciones.repository.*;
import org.springframework.stereotype.Service;
import java.time.*;
@Service public class PublicacionService {
    private final PublicacionRepository repo;
    private final Remote remote;
    public PublicacionService(PublicacionRepository repo, Remote remote) {
        this.repo=repo;
        this.remote=remote;
    }
    private ObjectNode view(ObjectNode row) {
        return row;
    }
    public Object listar() {
        return repo.list().stream().sorted(Comparator.comparing((ObjectNode r)->r.path("fecha").asText()).reversed()).map(this::view).toList();
    }
    public Object buscar(String id) {
        return view(repo.get(id));
    }
}
