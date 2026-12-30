package com.desenvolvimento.logica.orbit_api.configurations;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Orbit API",
        version = "1.0.0",
        description = "API do Orbit. A autenticação de usuário é feita pelo Keycloak e mantida pela API em uma sessão HTTP."))
@SecurityScheme(
        name = "SessionCookie",
        type = SecuritySchemeType.APIKEY,
        in = SecuritySchemeIn.COOKIE,
        paramName = "SESSION",
        description = "Cookie HttpOnly de sessão emitido pela API após o login OIDC.")
public class OpenApiConfig {
}
