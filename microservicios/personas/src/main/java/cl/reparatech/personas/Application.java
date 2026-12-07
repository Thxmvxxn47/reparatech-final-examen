package cl.reparatech.personas;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
@SpringBootApplication(scanBasePackages= {
    "cl.reparatech.personas","cl.reparatech.common"
}
) public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class,args);
    }
}
