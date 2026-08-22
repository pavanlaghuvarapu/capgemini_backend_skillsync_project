package com.skillsync.mentor.config;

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
    public OpenAPI mentorSkillOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("SkillSync Mentor Skill Service")
                        .version("1.0")
                        .description("Mentor discovery, skill catalog management, mentor applications, and administrator approval workflow."))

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