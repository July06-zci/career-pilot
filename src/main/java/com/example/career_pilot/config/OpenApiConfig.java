package com.example.career_pilot.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class OpenApiConfig {

  private static final String SECURITY_SCHEME = "bearerAuth";

  @Bean
  public OpenAPI careerPilotOpenAPI() {
    return new OpenAPI()
        .info(new Info()
            .title("CareerPilot API")
            .description("AI 智能求职招聘平台接口文档。\n\n"
                + "除 /api/auth/** 外，所有接口需在请求头携带 JWT：Authorization: Bearer <token>。\n\n"
                + "角色：CANDIDATE（求职者）、RECRUITER（招聘方）。")
            .version("v1.0")
            .contact(new Contact().name("CareerPilot")))
        .components(new Components().addSecuritySchemes(SECURITY_SCHEME,
            new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description("登录后返回的 JWT，格式：Bearer <token>")))
        .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME));
  }
}
