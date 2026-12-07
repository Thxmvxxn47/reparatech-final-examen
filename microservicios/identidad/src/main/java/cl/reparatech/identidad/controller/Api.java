package cl.reparatech.identidad.controller;
import cl.reparatech.identidad.service.IdentidadService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController
@RequestMapping("/interno/identidad")
public class Api {
    private final IdentidadService service;
    public Api(IdentidadService service) {
        this.service=service;
    }
    @GetMapping("/salud")
    public Map<String,Object> health() {
        return service.health();
    }
    @PostMapping("/hash")
    public Map<String,String> hash(@RequestBody Map<String,String> input) {
        return service.hash(input);
    }
    @PostMapping("/{type:usuarios|clientes}/login")
    public Map<String,Object> login(@PathVariable String type, @RequestBody Map<String,String> input, HttpServletResponse response) {
        return service.login(type,input,response);
    }
    @GetMapping("/sesion")
    public Map<String,Object> session(HttpServletRequest request) {
        return service.session(request);
    }
    @PostMapping("/sesion/renovar")
    public Map<String,Object> renew(HttpServletRequest req,HttpServletResponse res) {
        return service.renew(req,res);
    }
    @DeleteMapping("/sesion")
    public Map<String,Boolean> logout(HttpServletRequest req,HttpServletResponse res) {
        return service.logout(req,res);
    }
    @PutMapping("/sesion/perfil")
    public Map<String,Object> profile(HttpServletRequest req,@RequestBody Map<String,Object> input) {
        return service.profile(req,input);
    }
    @ExceptionHandler(org.springframework.web.client.HttpClientErrorException.class)
    public org.springframework.http.ResponseEntity<String> downstream(org.springframework.web.client.HttpClientErrorException ex) {
        return org.springframework.http.ResponseEntity.status(ex.getStatusCode()).contentType(org.springframework.http.MediaType.APPLICATION_JSON).body(ex.getResponseBodyAsString());
    }
}
