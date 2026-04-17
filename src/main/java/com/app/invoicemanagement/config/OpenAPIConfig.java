package com.app.invoicemanagement.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAPIConfig {

    @Bean
    public OpenAPI myOpenAPI() {
        Contact contact = new Contact();
        contact.setEmail("hamzabenbrahim6060@gmail.com");
        contact.setName("Hamza's Team");

        Info info = new Info()
                .title("Invoice Management API")
                .version("1.0")
                .contact(contact)
                .description("This API exposes endpoints to manage invoices.");

        return new OpenAPI().info(info);
    }
}
