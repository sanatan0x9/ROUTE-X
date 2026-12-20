package com.sanatan.routex.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI routeXOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("ROUTE-X — Intelligent Payment Traffic Router API")
                        .version("1.0.0")
                        .description("Dynamic payment traffic routing with circuit breakers, exponential backoff, failover, and Redis rate limiting.")
                        .contact(new Contact()
                                .name("Sanatan Sharma")
                                .email("work.sanatan18@gmail.com")
                                .url("https://github.com/sanatan0x9")));
    }
}
