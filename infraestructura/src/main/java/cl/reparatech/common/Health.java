package cl.reparatech.common;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
@RestController
public class Health {
    @Value("${reparatech.nombre}") String nombre;
    @GetMapping("/health") public Map<String,Object> health() {
        return Map.of("name",nombre,"pid",ProcessHandle.current().pid());
    }
}
