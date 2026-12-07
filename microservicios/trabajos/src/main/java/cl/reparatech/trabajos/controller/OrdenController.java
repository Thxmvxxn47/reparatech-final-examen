package cl.reparatech.trabajos.controller;
import static cl.reparatech.common.Data.*;
import cl.reparatech.common.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import java.util.*;
import org.springframework.http.*;
import cl.reparatech.trabajos.service.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/interno/trabajos") public class OrdenController {
    private final OrdenService service;
    public OrdenController(OrdenService service) {
        this.service=service;
    }
    @GetMapping("") public Object listar() {
        return service.listar();
    }
    @GetMapping("/{id}") public Object buscar(@PathVariable("id") String id) {
        return service.buscar(id);
    }
    @PostMapping("") @ResponseStatus(HttpStatus.CREATED) public Object crear(@RequestBody ObjectNode input) {
        return service.crear(input);
    }
    @PutMapping("/{id}") public Object editar(@PathVariable("id") String id, @RequestBody ObjectNode input) {
        return service.editar(id, input);
    }
    @DeleteMapping("/{id}") public Object eliminar(@PathVariable("id") String id) {
        return service.eliminar(id);
    }
    @PutMapping("/{id}/estado") public Object cambiarEstado(@PathVariable("id") String id, @RequestBody ObjectNode input) {
        return service.cambiarEstado(id, input);
    }
}
