package cl.reparatech.tarifas.repository;
import static cl.reparatech.common.Data.*;
import cl.reparatech.common.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import java.util.*;
import org.springframework.http.*;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
@Repository public class PrecioRepository {
    private final int max;
    public PrecioRepository(@org.springframework.beans.factory.annotation.Value("${precios.descuento-maximo:100}") int max) {
        this.max=max;
    }
    public int descuentoMaximo() {
        return max;
    }
}
