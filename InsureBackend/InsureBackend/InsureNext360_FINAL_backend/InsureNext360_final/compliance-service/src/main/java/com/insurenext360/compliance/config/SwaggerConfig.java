package com.insurenext360.compliance.config;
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
                        .title("InsureNext360 - Compliance Service API")
                        .description("Compliance and Regulatory Reporting Service.\n\n"
                                + "Report Types:\n"
                                + "- IRDAI_QUARTERLY\n"
                                + "- IRDAI_ANNUAL\n"
                                + "- GDPR_COMPLIANCE\n"
                                + "- CLAIMS_ANALYSIS\n"
                                + "- PREMIUM_COLLECTION\n"
                                + "- POLICY_SUMMARY\n"
                                + "- AUDIT_SUMMARY\n"
                                + "- KPI_REPORT\n"
                                + "- CUSTOM\n\n"
                                + "Report Status:\n"
                                + "- GENERATED\n"
                                + "- SUBMITTED\n"
                                + "- APPROVED\n"
                                + "- ARCHIVED")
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
