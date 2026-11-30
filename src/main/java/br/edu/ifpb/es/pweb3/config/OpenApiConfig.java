package br.edu.ifpb.es.pweb3.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI crystalGrottoOpenAPI() {
        final String esquemaBearer = "bearer-jwt";

        return new OpenAPI()
            .info(new Info()
                .title("Crystal Grotto API")
                .version("1.0.0")
                .description(
                    "API REST para gerenciamento de expedições científicas subterrâneas. "
                    + "Utiliza autenticação stateless com JWT Bearer."
                )
            )
            .components(new Components()
                .addSecuritySchemes(esquemaBearer, new SecurityScheme()
                    .name(esquemaBearer)
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")
                )
            )
            .addSecurityItem(new SecurityRequirement().addList(esquemaBearer));
    }
}
