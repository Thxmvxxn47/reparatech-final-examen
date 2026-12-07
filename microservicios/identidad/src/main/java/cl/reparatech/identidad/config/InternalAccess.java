package cl.reparatech.identidad.config;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
@Configuration
public class InternalAccess implements WebMvcConfigurer {
    @Override public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override public boolean preHandle(HttpServletRequest req,HttpServletResponse res,Object handler) throws Exception {
                if (req.getRequestURI().equals("/interno/identidad/salud")) return true; String key = System.getenv("REPARATECH_GATEWAY_SECRET"); if (key != null && key.equals(req.getHeader("X-Internal-Key"))) return true; res.sendError(403); return false;
            }
        }
        ).addPathPatterns("/interno/**");
    }
}
