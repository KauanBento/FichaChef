package br.com.fichachef.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração do SpringDoc OpenAPI responsável pelos metadados exibidos
 * na interface interativa do Swagger UI (http://localhost:8080/swagger-ui.html).
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI fichaChefOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("FichaChef API")
                        .version("1.0.0")
                        .description(
                                "API REST para gerenciamento de cardápio, fichas técnicas, ingredientes e controle de estoque de restaurantes."
                        ));
    }
}
