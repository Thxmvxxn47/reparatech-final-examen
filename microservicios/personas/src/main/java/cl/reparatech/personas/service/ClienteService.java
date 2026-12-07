package cl.reparatech.personas.service;
import static cl.reparatech.common.Data.*;
import cl.reparatech.common.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import java.util.*;
import org.springframework.http.*;
import cl.reparatech.personas.repository.*;
import org.springframework.stereotype.Service;
import java.time.*;
@Service public class ClienteService {
    private final ClienteRepository repo;
    private final Remote remote;
    public ClienteService(ClienteRepository repo, Remote remote) {
        this.repo=repo;
        this.remote=remote;
    }
    private ObjectNode view(ObjectNode row) {
        row.remove("password");
        return row;
    }
    public Object listar() {
        return repo.list().stream().map(this::view).toList();
    }
    public Object buscar(String id) {
        return view(repo.get(id));
    }
    private Object guardar(String id,ObjectNode input) {
        ObjectNode old=id==null?obj():repo.get(id);
        ObjectNode row=old.deepCopy();
        if(id==null)row.put("id",repo.next());
        for(String field:"nombre apellido correo password telefono direccion".split(" "))if(input.has(field))row.set(field,input.get(field));
        required(row,"nombre");
        required(row,"apellido");
        required(row,"correo");
        String email=required(row,"correo").toLowerCase(Locale.ROOT);
        if(!email.matches("[^ @]+@[^ @]+[.][^ @]+"))throw error(400,"Correo inválido");
        if(repo.list().stream().anyMatch(r->!r.path("id").equals(row.path("id")) && email.equalsIgnoreCase(r.path("correo").asText())))throw error(409,"Correo registrado");
        row.put("correo",email);
        if(input.hasNonNull("password")&&!input.path("password").asText().isBlank()) {
            row.set("password",remote.call("identidad","/hash",HttpMethod.POST,obj().put("password",input.path("password").asText())).get("password"));
        }
        else if(old.has("password"))row.set("password",old.get("password"));
        else row.remove("password");
        return view(repo.save(row));
    }
    public synchronized Object crear(ObjectNode input) {
        return guardar(null,input);
    }
    public synchronized Object editar(String id, ObjectNode input) {
        return guardar(id,input);
    }
    public synchronized Object eliminar(String id) {
        for(var o:remote.read("ordenes",""))if(o.path("clienteId").asText().equals(id))throw error(409,"Tiene órdenes asociadas");
        repo.delete(id);
        return obj().put("eliminado",true);
    }
    public synchronized Object inicializado() {
        return repo.seeded();
    }
    public synchronized Object importar(JsonNode rows) {
        if(!repo.seeded()) {
            for(var row:rows)repo.save((ObjectNode)row);
            repo.markSeed();
        }
        return true;
    }
    public synchronized Object credencial(ObjectNode input) {
        String email=input.path("correo").asText();
        Map<String,String> alias=Map.of();
        String[] parts=email.split("@",2);
        String alternate=parts.length==2&&parts[1].equals("reparatech.cl")?alias.get(parts[0])+"@reparatech.cl":"";
        var cuentas=repo.list();
        for(var r:cuentas)if(r.path("correo").asText().equals(email))return r;
        for(var r:cuentas)if(r.path("correo").asText().equals(alternate))return r;
        return obj();
    }
    public synchronized Object registrar(ObjectNode input) {
        required(input,"password");
        return guardar(null,input);
    }
}
