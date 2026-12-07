package cl.reparatech.transacciones.repository;
import static cl.reparatech.common.Data.*;
import cl.reparatech.common.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import java.util.*;
import org.springframework.http.*;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
@Repository public class VentaRepository extends Database {
    public VentaRepository(JdbcTemplate db) {
        super(db);
        seedResource();
    }
    @jakarta.annotation.PostConstruct void init() {
        db.execute("CREATE TABLE IF NOT EXISTS pendientes(k VARCHAR PRIMARY KEY,datos CLOB)");
    }
    public void pendiente(String k,ObjectNode job) {
        db.update("MERGE INTO pendientes KEY(k) VALUES(?,?)",k,job.toString());
    }
    public List<ObjectNode> pendientes() {
        return db.query("SELECT datos FROM pendientes",(r,i)->decode(r.getString(1)));
    }
    public void cerrar(String k) {
        db.update("DELETE FROM pendientes WHERE k=?",k);
    }
}
