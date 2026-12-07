package cl.reparatech.publicaciones.config;
import cl.reparatech.common.Remote;
import org.springframework.context.annotation.*;
@Configuration public class ApplicationConfig {
    @Bean public Remote remote() {
        return new Remote();
    }
}
