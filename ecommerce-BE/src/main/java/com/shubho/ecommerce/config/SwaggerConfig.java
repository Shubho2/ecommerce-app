package com.shubho.ecommerce.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        SecurityScheme securityScheme = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description("JWT Bearer token");

        SecurityRequirement securityRequirement = new SecurityRequirement()
                .addList("Bearer Auth");

        return new OpenAPI()
                .info(new Info()
                    .title("E-Commerce API")
                    .version("1.0")
                    .description("API documentation for the E-Commerce application")
                )
                .components(
                new Components()
                        .addSecuritySchemes("Bearer Auth", securityScheme)
        ).addSecurityItem(securityRequirement);
    }
}
