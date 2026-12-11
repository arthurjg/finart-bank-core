package br.com.finart.corebanking.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class OpenApiConfig {
    
    @Bean
    OpenAPI customOpenAPI(@Value("${info.app.name}") String appName, 
    		@Value("${info.app.description}") String appDescription,
    		@Value("${info.app.version}") String appVersion) {
        return new OpenAPI()
        	.info(new io.swagger.v3.oas.models.info.Info()
        			.title(appName)
					.version(appVersion)
					.description(appDescription))
            .addSecurityItem(new SecurityRequirement().addList("BearerAuth"))
            .components(new Components()
                .addSecuritySchemes("BearerAuth", new SecurityScheme()
                    .name("BearerAuth")
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")));
    }
}
