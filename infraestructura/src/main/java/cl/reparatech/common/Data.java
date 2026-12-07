package cl.reparatech.common;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.server.ResponseStatusException;
public class Data {
    public static final ObjectMapper JSON=new ObjectMapper();
    public static ObjectNode obj() {
        return JSON.createObjectNode();
    }
    public static ArrayNode arr() {
        return JSON.createArrayNode();
    }
    public static ResponseStatusException error(int status,String msg) {
        return new ResponseStatusException(HttpStatusCode.valueOf(status),msg);
    }
    public static String required(JsonNode data,String key) {
        String value=data.path(key).asText("").trim();
        if(value.isEmpty()) throw error(400,"Completa "+key);
        return value;
    }
    public static int number(JsonNode data,String key) {
        JsonNode n=data.path(key);
        if(!n.isIntegralNumber() || !n.canConvertToInt() || n.intValue()<0) throw error(400,"Valor inválido para "+key);
        return n.intValue();
    }
}
