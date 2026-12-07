package cl.reparatech.estadisticas.repository;
import static cl.reparatech.common.Data.*;
import cl.reparatech.common.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import java.util.*;
import org.springframework.http.*;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
@Repository public class ReporteRepository {
    private final Remote remote;
    public ReporteRepository(Remote remote) {
        this.remote=remote;
    }
    public JsonNode ventas() {
        return remote.read("compras","");
    }
}
