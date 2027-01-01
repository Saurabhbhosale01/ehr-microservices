package com.helthyfy.common.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(title = "Helthify API", version = "v1"),
//    - security = @SecurityRequirement(name = "bearerAuth"): says every endpoint needs the scheme named bearerAuth. This puts the lock icon on each endpoint and makes "Try it out" send the token./''
        security = @SecurityRequirement(name = "bearerAuth"))
// @SecurityScheme:defines how authentication works; this is what creates the Authorize button.
@SecurityScheme(
        name = "bearerAuth",
//     - type = SecuritySchemeType.HTTP: the credential travels in the standard HTTP Authorization header.
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT")
public class OpenApiConfig {
}
