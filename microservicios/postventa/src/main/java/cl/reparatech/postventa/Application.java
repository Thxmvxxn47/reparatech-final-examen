package cl.reparatech.postventa;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
@SpringBootApplication(scanBasePackages= {
    "cl.reparatech.postventa","cl.reparatech.common"
}
) public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class,args);
    }
}
