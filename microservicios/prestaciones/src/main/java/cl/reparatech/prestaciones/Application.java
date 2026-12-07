package cl.reparatech.prestaciones;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
@SpringBootApplication(scanBasePackages= {
    "cl.reparatech.prestaciones","cl.reparatech.common"
}
) public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class,args);
    }
}
