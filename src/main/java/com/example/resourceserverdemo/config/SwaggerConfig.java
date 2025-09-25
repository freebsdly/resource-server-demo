package com.example.resourceserverdemo.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig
{

    @Bean
    public OpenAPI customOpenAPI()
    {
        Info apiInfo = new Info().title("Demo Api").version("1.0");
        SecurityRequirement srs = new SecurityRequirement().addList("bearerAuth");
        SecurityScheme authorization = new SecurityScheme()
                .name("bearerAuth")
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .in(SecurityScheme.In.HEADER)
                .description("输入Bearer Token，格式: Bearer <token>");
        Components components = new Components().addSecuritySchemes("bearerAuth", authorization);
        return new OpenAPI()
                .info(apiInfo)
                .addSecurityItem(srs)
                .components(components);
    }
}