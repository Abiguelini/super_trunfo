package com.ecosupertrunfo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Metadados básicos exibidos no Swagger UI (/swagger-ui.html).
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI ecoSuperTrunfoOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Eco Super Trunfo API")
                        .description("API REST educativa de Super Trunfo sobre Meio Ambiente com dados reais e fontes oficiais.")
                        .version("0.1.0"));
    }
}
