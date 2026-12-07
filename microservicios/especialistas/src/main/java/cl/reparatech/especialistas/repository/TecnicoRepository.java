package cl.reparatech.especialistas.repository;
import static cl.reparatech.common.Data.*;
import cl.reparatech.common.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import java.util.*;
import org.springframework.http.*;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
@Repository public class TecnicoRepository extends Database {
    public TecnicoRepository(JdbcTemplate db) {
        super(db);
        seedResource();
    }
}
