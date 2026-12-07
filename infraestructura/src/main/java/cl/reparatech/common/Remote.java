package cl.reparatech.common;
import java.util.Map;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.*;
import org.springframework.web.client.*;
public class Remote {
    private static final Map<String,String> URL=Map.ofEntries(Map.entry("devoluciones","http://127.0.0.1:4101/interno/postventa"),Map.entry("identidad","http://127.0.0.1:4102/interno/identidad"),Map.entry("servicios","http://127.0.0.1:4103/interno/prestaciones"),Map.entry("categorias","http://127.0.0.1:4104/interno/clasificacion"),Map.entry("dispositivos","http://127.0.0.1:4105/interno/equipos"),Map.entry("blogs","http://127.0.0.1:4106/interno/publicaciones"),Map.entry("repuestos","http://127.0.0.1:4107/interno/piezas"),Map.entry("ordenes","http://127.0.0.1:4108/interno/trabajos"),Map.entry("tecnicos","http://127.0.0.1:4109/interno/especialistas"),Map.entry("clientes","http://127.0.0.1:4110/interno/personas"),Map.entry("usuarios","http://127.0.0.1:4111/interno/cuentas"),Map.entry("compras","http://127.0.0.1:4112/interno/transacciones"),Map.entry("precios","http://127.0.0.1:4113/interno/tarifas"),Map.entry("reportes","http://127.0.0.1:4114/interno/estadisticas"));
    public JsonNode call(String name,String path,HttpMethod method,JsonNode body) {
        var req=RestClient.create().method(method).uri(URL.get(name)+path).header("X-Internal-Key",System.getenv("REPARATECH_GATEWAY_SECRET"));
        if(body!=null)req.contentType(MediaType.APPLICATION_JSON).body(body);
        try {
            return req.retrieve().body(JsonNode.class);
        }
        catch(RestClientResponseException e) {
            throw Data.error(e.getStatusCode().value(),e.getResponseBodyAsString());
        }
    }
    public JsonNode read(String name,String path) {
        return call(name,path,HttpMethod.GET,null);
    }
}
