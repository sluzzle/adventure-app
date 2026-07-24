package com.adventurebook.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI adventureBookOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Adventure Book API")
                .version("1.0.0")
                .description("REST API for adventure book)."));
    }
}
