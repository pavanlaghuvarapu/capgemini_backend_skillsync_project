//package com.skillsync.group.config;
//
//
//import io.swagger.v3.oas.models.OpenAPI;
//import io.swagger.v3.oas.models.info.Info;
//import io.swagger.v3.oas.models.servers.Server;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//import java.util.List;
//
//@Configuration
//public class OpenApiConfig {
//
//    @Bean
//    public OpenAPI customOpenAPI() {
//        return new OpenAPI()
//                .info(new Info()
//                        .title("Group Community Service")
//                        .version("1.0")
//                        .description("SkillSync Group Community APIs"))
//                .servers(List.of(
//                        new Server()
//                                .url("http://localhost:8080/api")
//                                .description("API Gateway")
//                ));
//    }
//}


package com.skillsync.group.config;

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
    public OpenAPI groupCommunityOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("SkillSync Group Community Service")
                        .version("1.0")
                        .description("Learning community creation, discovery, membership, and collaboration APIs."))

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