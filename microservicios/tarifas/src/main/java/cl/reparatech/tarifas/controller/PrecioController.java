package cl.reparatech.tarifas.controller;
import static cl.reparatech.common.Data.*;
import cl.reparatech.common.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import java.util.*;
import org.springframework.http.*;
import cl.reparatech.tarifas.service.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/interno/tarifas") public class PrecioController {
    private final PrecioService service;
    public PrecioController(PrecioService service) {
        this.service=service;
    }
    @PostMapping("") public Object cotizar(@RequestBody ObjectNode input) {
        return service.cotizar(input);
    }
}
