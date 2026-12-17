package com.example.waitlist.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Configures the service's OpenAPI description and Swagger UI metadata. */
@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI courseWaitlistOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Course Waitlist Service API")
                .description("Enrollment, drop, dynamic capacity, and strict-FIFO waitlist operations.")
                .version("1.0.0")
                .contact(new Contact().name("Course Waitlist Service")));
    }
}
