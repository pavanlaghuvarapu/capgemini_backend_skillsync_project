package com.skillsync.session.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI sessionReviewOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("SkillSync Session Review Service")
                        .version("1.0")
                        .description("Mentoring session booking, session status management, ratings, and reviews."))

                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080/api")
                                .description("API Gateway")
                ))

                .components(new Components()
                        .addSecuritySchemes(
                                "BearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                        ))

                .addSecurityItem(
                        new SecurityRequirement()
                                .addList("BearerAuth")
                );
    }
}