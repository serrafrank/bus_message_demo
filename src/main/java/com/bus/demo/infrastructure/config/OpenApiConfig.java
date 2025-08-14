package com.bus.demo.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI bankingServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Banking Service API")
                        .description("API for managing bank accounts, credits, and debits")
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("Banking Service Team")
                                .email("support@bankingservice.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")));
    }
}