package cl.reparatech.publicaciones.controller;
import static cl.reparatech.common.Data.*;
import cl.reparatech.common.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import java.util.*;
import org.springframework.http.*;
import cl.reparatech.publicaciones.service.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/interno/publicaciones") public class PublicacionController {
    private final PublicacionService service;
    public PublicacionController(PublicacionService service) {
        this.service=service;
    }
    @GetMapping("") public Object listar() {
        return service.listar();
    }
    @GetMapping("/{id}") public Object buscar(@PathVariable("id") String id) {
        return service.buscar(id);
    }
}
