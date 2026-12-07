package cl.reparatech.identidad.service;
import cl.reparatech.identidad.repository.Records;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@org.springframework.stereotype.Service
public class IdentidadService {
    private final Sessions sessions;
    private final Records accounts;
    private final BCryptPasswordEncoder passwords = new BCryptPasswordEncoder();
    public IdentidadService(Records accounts, Sessions sessions) {
        this.accounts = accounts;
        this.sessions = sessions;
    }
    public Map<String,Object> health() {
        return Map.of("name","identidad","pid",ProcessHandle.current().pid());
    }
    public Map<String,String> hash(Map<String,String> input) {
        String password = input.getOrDefault("password","");
        if (password.length()<4 || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Contraseña inválida");
        return Map.of("password",passwords.encode(password));
    }
    public Map<String,Object> login(String type, Map<String,String> input, HttpServletResponse response) {
        var account = accounts.credential(type,input.getOrDefault("correo","").trim().toLowerCase(java.util.Locale.ROOT));
        if (!(account.remove("password") instanceof String hash) || !passwords.matches(input.getOrDefault("password",""),hash)) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Correo o contraseña incorrectos");
        if (type.equals("usuarios")) sessions.issue(response,account.get("id"));
        return account;
    }
    public Map<String,Object> session(HttpServletRequest request) {
        var id = sessions.user(request);
        if (id != null) {
            try {
                return accounts.get(id);
            }
            catch (org.springframework.web.client.HttpClientErrorException.NotFound ignored) {
            }
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Inicia sesión en el panel");
    }
    public Map<String,Object> renew(HttpServletRequest req,HttpServletResponse res) {
        var user = session(req);
        sessions.remove(req,res);
        sessions.issue(res,user.get("id"));
        return user;
    }
    public Map<String,Boolean> logout(HttpServletRequest req,HttpServletResponse res) {
        sessions.remove(req,res);
        return Map.of("cerrada",true);
    }
    public Map<String,Object> profile(HttpServletRequest req,Map<String,Object> input) {
        var user = session(req);
        var changes = new LinkedHashMap<>(input);
        changes.remove("rol");
        if (changes.containsKey("password")) {
            var account = accounts.credential("usuarios",user.get("correo").toString());
            if (!passwords.matches(String.valueOf(changes.remove("actual")),(String)account.get("password"))) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Contraseña actual incorrecta");
        }
        return accounts.update(user.get("id"),changes);
    }
}
