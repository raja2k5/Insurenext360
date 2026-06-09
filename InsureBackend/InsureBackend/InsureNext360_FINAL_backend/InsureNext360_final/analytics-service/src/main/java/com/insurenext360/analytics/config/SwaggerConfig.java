package com.insurenext360.analytics.config;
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
                        .title("InsureNext360 - Analytics Service API")
                        .description("Real-time Analytics and KPI Dashboard Service.\n\n"
                                + "Fetches live data from all microservices:\n"
                                + "- Policy Service (port 8083)\n"
                                + "- Claims Service (port 8084)\n"
                                + "- Payment Service (port 8085)\n"
                                + "- Customer Service (port 8082)\n\n"
                                + "KPI Metrics:\n"
                                + "- Claim Ratio = Total Claims / Total Policies * 100\n"
                                + "- Settlement Rate = Settled Claims / Total Claims * 100\n"
                                + "- Collection Rate = Paid Invoices / Total Invoices * 100")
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
