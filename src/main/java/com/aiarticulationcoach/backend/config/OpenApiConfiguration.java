package com.aiarticulationcoach.backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    @Bean
    OpenAPI articulationCoachOpenApi() {
        return new OpenAPI().info(new Info()
                .title("AI Articulation Coach API")
                .version("v1")
                .description("API foundation for the AI Articulation Coach proof of concept."));
    }
}
