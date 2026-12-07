package cl.reparatech.tarifas.service;
import static cl.reparatech.common.Data.*;
import cl.reparatech.common.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import java.util.*;
import org.springframework.http.*;
import cl.reparatech.tarifas.repository.*;
import org.springframework.stereotype.Service;
import java.time.*;
@Service public class PrecioService {
    private final PrecioRepository repo;
    private final Remote remote;
    public PrecioService(PrecioRepository repo, Remote remote) {
        this.repo=repo;
        this.remote=remote;
    }
    public synchronized Object cotizar(ObjectNode input) {
        int base=number(input,"precio");
        int discount=input.path("enOferta").asBoolean()&&input.has("descuento")?number(input,"descuento"):0;
        if(discount>repo.descuentoMaximo())throw error(400,"Descuento inválido");
        return Math.round(base*(1-discount/100.0));
    }
}
