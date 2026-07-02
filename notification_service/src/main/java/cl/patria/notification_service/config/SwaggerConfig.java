package cl.patria.notification_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI notificacionOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Notificaciones")
                        .description("API REST para las notificaciones del sistema patrIA con HATEOAS")
                        .version("1.0.0")
                        .contact(new Contact()
                                //TODO: Cambiar correo de contacto
                                .name("DUOC")
                                .email("contacto@duoc.cl")));
    }
}
