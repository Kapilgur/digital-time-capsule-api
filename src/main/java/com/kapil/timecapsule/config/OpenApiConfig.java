package com.kapil.timecapsule.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
                .title("Digital Time Capsule API - No Authentication")
                .version("2.0.0")
                .description("Public local-development API for creating, sharing, locking, and conditionally unlocking digital time capsules. No authentication or authorization is required."));
    }
}
