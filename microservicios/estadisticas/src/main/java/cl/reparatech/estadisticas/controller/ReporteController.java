package cl.reparatech.estadisticas.controller;
import static cl.reparatech.common.Data.*;
import cl.reparatech.common.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import java.util.*;
import org.springframework.http.*;
import cl.reparatech.estadisticas.service.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/interno/estadisticas") public class ReporteController {
    private final ReporteService service;
    public ReporteController(ReporteService service) {
        this.service=service;
    }
    @GetMapping("") public Object resumen() {
        return service.resumen();
    }
}
