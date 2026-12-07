package cl.reparatech.equipos.repository;
import static cl.reparatech.common.Data.*;
import cl.reparatech.common.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import java.util.*;
import org.springframework.http.*;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
@Repository public class ProductoRepository extends Database {
    public ProductoRepository(JdbcTemplate db) {
        super(db);
        seedResource();
    }
    @jakarta.annotation.PostConstruct void init() {
        db.execute("CREATE TABLE IF NOT EXISTS movimientos(k VARCHAR PRIMARY KEY,detalle CLOB)");
    }
    public List<String> movimientos(String k) {
        return db.queryForList("SELECT detalle FROM movimientos WHERE k=?",String.class,k);
    }
    public void registrar(String k,String v) {
        db.update("INSERT INTO movimientos VALUES(?,?)",k,v);
    }
}
