package br.com.fichachef.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configura os metadados exibidos na documentação interativa Swagger UI (/swagger-ui.html).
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
                                "API REST acadêmica do sistema FichaChef para gerenciamento de cardápio, "
                                        + "fichas técnicas de receitas, catálogo de ingredientes e controle "
                                        + "operacional de estoque com transações atômicas e auditoria."
                        ));
    }
}
