package com.insurenext360.payment.config;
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
                        .title("InsureNext360 - Payment Service API")
                        .description("Premium Invoice and Payment Management.\n\n"
                                + "Payment Methods Available:\n"
                                + "- ONLINE_BANKING\n"
                                + "- CREDIT_CARD\n"
                                + "- DEBIT_CARD\n"
                                + "- UPI\n"
                                + "- NEFT\n"
                                + "- RTGS\n"
                                + "- CHEQUE\n"
                                + "- CASH")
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
