package com.bookengine.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI bookEngineOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("BookEngine API")
                        .description(
                                "Multi-tenant booking platform API. "
                                + "Manage tenants and their services."
                        )
                        .version("1.0.0"));
    }
}