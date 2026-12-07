package cl.reparatech.transacciones.controller;
import static cl.reparatech.common.Data.*;
import cl.reparatech.common.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import java.util.*;
import org.springframework.http.*;
import cl.reparatech.transacciones.service.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/interno/transacciones") public class VentaController {
    private final VentaService service;
    public VentaController(VentaService service) {
        this.service=service;
    }
    @GetMapping("") public Object listar() {
        return service.listar();
    }
    @GetMapping("/{id}") public Object buscar(@PathVariable("id") String id) {
        return service.buscar(id);
    }
    @PostMapping("") @ResponseStatus(HttpStatus.CREATED) public Object comprar(@RequestBody ObjectNode input) {
        return service.comprar(input);
    }
    @PutMapping("/{id}/anulacion") public Object anular(@PathVariable("id") String id, @RequestBody ObjectNode input) {
        return service.anular(id, input);
    }
    @PutMapping("/{id}/reintegrar") public Object reintegrar(@PathVariable("id") String id, @RequestBody ObjectNode input) {
        return service.reintegrar(id, input);
    }
}
