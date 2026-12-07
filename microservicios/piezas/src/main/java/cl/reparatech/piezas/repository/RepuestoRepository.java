package cl.reparatech.piezas.repository;
import static cl.reparatech.common.Data.*;
import cl.reparatech.common.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import java.util.*;
import org.springframework.http.*;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
@Repository public class RepuestoRepository extends Database {
    public RepuestoRepository(JdbcTemplate db) {
        super(db);
        seedResource();
    }
}
