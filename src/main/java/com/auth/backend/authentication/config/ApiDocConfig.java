package com.auth.backend.authentication.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Authentication Service API By Rahul ",
                version = "1.0",
                description = "API documentation for the Authentication Service",
                contact = @Contact(
                        name = "Rahul Kumar",
                        email = "rahulkumar.230501@gmail.com"
        ),
                summary = "This documentation provides details about the endpoints, " +
                        "request/response models, and authentication mechanisms used in the Authentication Service."
        ),
        security=@SecurityRequirement(
                name="bearerAuth"
)
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
public class ApiDocConfig {

}
