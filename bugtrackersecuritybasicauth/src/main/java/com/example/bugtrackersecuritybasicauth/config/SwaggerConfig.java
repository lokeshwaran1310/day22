package com.example.bugtrackersecuritybasicauth.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

@OpenAPIDefinition(info= @Info(title="Bug Tracker",version="v1",description="Bug Tracker API"))
@SecurityScheme(
    name="bearerAuth", type = SecuritySchemeType.HTTP,scheme="bearer",bearerFormat="JWT"    
)
public class SwaggerConfig {
    
}
