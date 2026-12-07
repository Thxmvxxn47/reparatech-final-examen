package cl.reparatech.postventa.repository;
import static cl.reparatech.common.Data.*;
import cl.reparatech.common.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import java.util.*;
import org.springframework.http.*;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
@Repository public class DevolucionRepository {
    private final Remote remote;
    public DevolucionRepository(Remote remote) {
        this.remote=remote;
    }
    public JsonNode venta(String id) {
        return remote.read("compras","/"+id);
    }
    public JsonNode reintegrar(String id,ObjectNode b) {
        return remote.call("compras","/"+id+"/reintegrar",HttpMethod.PUT,b);
    }
}
