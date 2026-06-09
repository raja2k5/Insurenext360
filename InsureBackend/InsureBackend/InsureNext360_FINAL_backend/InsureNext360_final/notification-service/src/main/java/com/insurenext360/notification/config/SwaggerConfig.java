package com.insurenext360.notification.config;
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
                        .title("InsureNext360 - Notification Service API")
                        .description("Email Notification and Alert Service.\n\n"
                                + "Notification Categories:\n"
                                + "- CLAIM_SUBMITTED\n"
                                + "- CLAIM_APPROVED\n"
                                + "- CLAIM_REJECTED\n"
                                + "- CLAIM_SETTLED\n"
                                + "- POLICY_CREATED\n"
                                + "- POLICY_RENEWED\n"
                                + "- POLICY_CANCELLED\n"
                                + "- POLICY_EXPIRY_REMINDER\n"
                                + "- PAYMENT_DUE\n"
                                + "- PAYMENT_RECEIVED\n"
                                + "- PAYMENT_FAILED\n"
                                + "- KYC_UPLOADED\n"
                                + "- KYC_VERIFIED\n"
                                + "- KYC_REJECTED\n"
                                + "- ACCOUNT_CREATED\n"
                                + "- PASSWORD_CHANGED\n"
                                + "- GENERAL\n\n"
                                + "Channels: EMAIL, SMS, IN_APP")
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
