package cl.reparatech.piezas.controller;
import static cl.reparatech.common.Data.*;
import cl.reparatech.common.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import java.util.*;
import org.springframework.http.*;
import cl.reparatech.piezas.service.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/interno/piezas") public class RepuestoController {
    private final RepuestoService service;
    public RepuestoController(RepuestoService service) {
        this.service=service;
    }
    @GetMapping("") public Object listar() {
        return service.listar();
    }
    @GetMapping("/{id}") public Object buscar(@PathVariable("id") String id) {
        return service.buscar(id);
    }
    @PutMapping("/{id}/stock") public Object ajustar(@PathVariable("id") String id, @RequestBody ObjectNode input) {
        return service.ajustar(id, input);
    }
}
