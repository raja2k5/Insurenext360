package com.insurenext360.claims.config;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration
public class SwaggerConfig {
    @Bean
    OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("InsureNext360 - Claims Service API")
                        .description("Claims Management and Settlement Service.\n\n"
                                + "Claim Types:\n"
                                + "- ACCIDENT\n"
                                + "- THEFT\n"
                                + "- FIRE\n"
                                + "- NATURAL_DISASTER\n"
                                + "- HEALTH\n"
                                + "- DEATH\n"
                                + "- PROPERTY_DAMAGE\n"
                                + "- LIABILITY\n"
                                + "- TRAVEL\n"
                                + "- OTHER\n\n"
                                + "Claim Status:\n"
                                + "- SUBMITTED\n"
                                + "- UNDER_REVIEW\n"
                                + "- DOCUMENTS_REQUIRED\n"
                                + "- APPROVED\n"
                                + "- REJECTED\n"
                                + "- SETTLED\n"
                                + "- CLOSED")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("InsureNext360")
                                .email("insurenext360@gmail.com")))
                .addSecurityItem(new SecurityRequirement()
                        .addList("Bearer Authentication"))
                .components(new Components()
                        .addSecuritySchemes("Bearer Authentication",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Enter JWT token here")));
    }
}
