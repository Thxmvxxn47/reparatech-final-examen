package cl.reparatech.identidad.repository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestClient;
@Repository
public class Records {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    private static final ParameterizedTypeReference<Map<String,Object>> ROW = new ParameterizedTypeReference<>() {
    }
    ;
    public Records(JdbcTemplate jdbc, ObjectMapper json) {
        this.jdbc=jdbc;
        this.json=json;
    }
    private RestClient service(String type) {
        String address = type.equals("usuarios") ? "4111/interno/cuentas" : "4110/interno/personas";
        return RestClient.builder().baseUrl("http://127.0.0.1:"+address) .defaultHeader("X-Internal-Key",System.getenv("REPARATECH_GATEWAY_SECRET")).build();
    }
    // Old installations have BCrypt credentials in H2. Import once into each owning service.
    @PostConstruct void initialize() throws IOException {
        jdbc.execute("CREATE TABLE IF NOT EXISTS registros (recurso VARCHAR(25), codigo VARCHAR(120), datos CLOB NOT NULL, PRIMARY KEY (recurso,codigo))");
        try (var input = getClass().getResourceAsStream("/demo.json")) {
            var demo = json.readValue(input,new TypeReference<Map<String,List<Map<String,Object>>>>() {
            }
            );
            for (String type : List.of("usuarios","clientes")) {
                if (Boolean.TRUE.equals(service(type).get().uri("/inicializado").retrieve().body(Boolean.class))) continue;
                var old = jdbc.queryForList("SELECT datos FROM registros WHERE recurso=?",String.class,type);
                var rows = new ArrayList<Map<String,Object>>();
                if (old.isEmpty()) {
                    var bcrypt = new BCryptPasswordEncoder();
                    for (var row : demo.get(type)) {
                        if(row.get("password") instanceof String password) row.put("password",bcrypt.encode(password));
                        rows.add(row);
                    }
                }
                else {
                    for(String value:old) rows.add(json.readValue(value,new TypeReference<Map<String,Object>>() {
                    }
                    ));
                }
                service(type).post().uri("/importar").body(rows).retrieve().toBodilessEntity();
            }
        }
    }
    public Map<String,Object> credential(String type,String email) {
        return service(type).post().uri("/credencial").body(Map.of("correo",email)).retrieve().body(ROW);
    }
    public Map<String,Object> get(String id) {
        return service("usuarios").get().uri("/{id}",id).retrieve().body(ROW);
    }
    public Map<String,Object> update(Object id,Map<String,Object> changes) {
        return service("usuarios").put().uri("/{id}",id).body(changes).retrieve().body(ROW);
    }
}
