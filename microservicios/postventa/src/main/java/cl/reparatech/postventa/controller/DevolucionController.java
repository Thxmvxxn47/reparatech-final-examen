package cl.reparatech.postventa.controller;
import static cl.reparatech.common.Data.*;
import cl.reparatech.common.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import java.util.*;
import org.springframework.http.*;
import cl.reparatech.postventa.service.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/interno/postventa") public class DevolucionController {
    private final DevolucionService service;
    public DevolucionController(DevolucionService service) {
        this.service=service;
    }
    @PutMapping("/{id}") public Object devolver(@PathVariable("id") String id, @RequestBody ObjectNode input) {
        return service.devolver(id, input);
    }
}
