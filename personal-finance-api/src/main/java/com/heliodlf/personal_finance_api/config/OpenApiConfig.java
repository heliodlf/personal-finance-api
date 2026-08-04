package com.heliodlf.personal_finance_api.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("Personal Finance API")
                        .description("API REST para gerenciamento de finanças pessoais")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Helio Lima")
                                .email("heliodlf@outlook.com")
                                .url("https://www.linkedin.com/in/limahdev/")))
                .externalDocs(new ExternalDocumentation()
                        .description("Repositório no Github")
                        .url("https://github.com/heliodlf"));
    }
}
