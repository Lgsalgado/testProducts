package com.example.testback.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Test Back API")
                        .version("1.0.0")
                        .description("API documentation for Test Back application using Hexagonal Architecture")
                        .contact(new Contact()
                                .name("Developer")
                                .email("dev@example.com")));
    }
}
