package cl.reparatech.estadisticas.service;
import static cl.reparatech.common.Data.*;
import cl.reparatech.common.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import java.util.*;
import org.springframework.http.*;
import cl.reparatech.estadisticas.repository.*;
import org.springframework.stereotype.Service;
import java.time.*;
@Service public class ReporteService {
    private final ReporteRepository repo;
    private final Remote remote;
    public ReporteService(ReporteRepository repo, Remote remote) {
        this.repo=repo;
        this.remote=remote;
    }
    public synchronized Object resumen() {
        int ventas=0,anuladas=0,unidades=0;
        long neto=0,reembolsos=0;
        for(var sale:repo.ventas()) {
            ventas++;
            if(sale.path("estado").asText().equals("Anulada")) {
                anuladas++;
                continue;
            }
            neto+=sale.path("total").asLong();
            for(var r:sale.path("devoluciones")) {
                unidades++;
                reembolsos+=r.path("importe").asLong();
            }
        }
        return obj().put("ventas",ventas).put("anuladas",anuladas).put("neto",neto-reembolsos).put("reembolsos",reembolsos).put("unidadesDevueltas",unidades);
    }
}
