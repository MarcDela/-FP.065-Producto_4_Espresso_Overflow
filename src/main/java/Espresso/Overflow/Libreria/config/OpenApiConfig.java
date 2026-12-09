package Espresso.Overflow.Libreria.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("Espresso Library API - Producto 4")
                        .version("1.0")
                        .description("API RESTful de gestión de biblioteca con endpoints públicos y securizados mediante JWT."))
                // 1. Indica a Swagger que la API soporta este esquema de seguridad
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                // 2. Define el botón "Authorize" para pegar el Token JWT (Bearer)
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                        ));
    }
}
