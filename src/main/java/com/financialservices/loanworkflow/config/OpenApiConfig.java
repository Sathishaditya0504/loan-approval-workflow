package com.financialservices.loanworkflow.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI loanWorkflowOpenApi() {

        Contact contact = new Contact()
                .name("Sathishkumar A T");

        Info apiInfo = new Info()
                .title("Loan Approval Workflow API")
                .description(
                        "Multi-stage loan verification, "
                        + "risk assessment and approval system"
                )
                .version("1.0.0")
                .contact(contact);

        return new OpenAPI().info(apiInfo);
    }
}