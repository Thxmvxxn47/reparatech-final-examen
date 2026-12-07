package cl.reparatech.common;
import static cl.reparatech.common.Data.*;
import com.fasterxml.jackson.databind.node.*;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
public class Database {
    protected final JdbcTemplate db;
    public Database(JdbcTemplate db) {
        this.db=db;
        db.execute("CREATE TABLE IF NOT EXISTS registros(id VARCHAR(160) PRIMARY KEY, datos CLOB NOT NULL)");
        db.execute("CREATE SEQUENCE IF NOT EXISTS identificadores START WITH 101");
        db.execute("CREATE TABLE IF NOT EXISTS metadata(k VARCHAR(100) PRIMARY KEY)");
    }
    public boolean seeded() {
        return !db.queryForList("SELECT k FROM metadata WHERE k='semilla'").isEmpty();
    }
    public void markSeed() {
        db.update("MERGE INTO metadata KEY(k) VALUES('semilla')");
    }
    public void seedResource() {
        if(seeded())return;
        try(var in=getClass().getResourceAsStream("/semilla.json")) {
            for(var row:JSON.readTree(in)) save((ObjectNode)row);
            markSeed();
        }
        catch(Exception e) {
            throw new IllegalStateException("Error al cargar la semilla",e);
        }
    }
    public List<ObjectNode> list() {
        return db.query("SELECT datos FROM registros ORDER BY id",(r,i)->decode(r.getString(1)));
    }
    public ObjectNode get(String id) {
        return db.query("SELECT datos FROM registros WHERE id=?",(r,i)->decode(r.getString(1)),id).stream().findFirst().orElseThrow(()->error(404,"Registro no encontrado"));
    }
    public ObjectNode save(ObjectNode row) {
        db.update("MERGE INTO registros KEY(id) VALUES(?,?)",row.path("id").asText(),row.toString());
        return row;
    }
    public void delete(String id) {
        get(id);
        db.update("DELETE FROM registros WHERE id=?",id);
    }
    public int next() {
        int n;
        do {
            n=db.queryForObject("SELECT NEXT VALUE FOR identificadores",Integer.class);
        }
        while(db.queryForObject("SELECT COUNT(*) FROM registros WHERE id=?",Integer.class,String.valueOf(n))>0);
        return n;
    }
    public static ObjectNode decode(String s) {
        try {
            return (ObjectNode)JSON.readTree(s);
        }
        catch(Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
