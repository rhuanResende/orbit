package com.desenvolvimento.logica.orbit_api.auth.controller;

import com.desenvolvimento.logica.orbit_api.auth.dto.AuthSessionResponse;
import com.desenvolvimento.logica.orbit_api.auth.dto.CsrfResponse;
import com.desenvolvimento.logica.orbit_api.auth.dto.UserProfile;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticação", description = "Sessão do usuário, proteção CSRF e encerramento de sessão.")
public class AuthController {

    @GetMapping("/login")
    @Operation(summary = "Iniciar login", description = "Redireciona o navegador ao fluxo OpenID Connect do Keycloak. Deve ser aberto como navegação do navegador, não como chamada AJAX.")
    @ApiResponses({
            @ApiResponse(responseCode = "302", description = "Redirecionamento para o início do login OIDC")
    })
    ResponseEntity<Void> login() {
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, "/oauth2/authorization/keycloak")
                .build();
    }

    @GetMapping("/csrf")
    @Operation(summary = "Obter token CSRF", description = "Retorna o token que deve ser enviado no header informado para operações POST, PUT, PATCH e DELETE. Consulte novamente após login ou logout.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Token CSRF emitido", content = @Content(schema = @Schema(implementation = CsrfResponse.class), examples = @ExampleObject(value = "{\"headerName\":\"X-CSRF-TOKEN\",\"parameterName\":\"_csrf\",\"token\":\"token-de-exemplo\"}")))
    })
    CsrfResponse csrf(CsrfToken csrfToken) {
        return new CsrfResponse(csrfToken.getHeaderName(), csrfToken.getParameterName(), csrfToken.getToken());
    }

    @GetMapping("/me")
    @Operation(summary = "Consultar sessão", description = "Retorna authenticated=false quando não há sessão autenticada. O endpoint não retorna tokens OAuth.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado da sessão", content = @Content(schema = @Schema(implementation = AuthSessionResponse.class), examples = {
                    @ExampleObject(name = "Sem sessão", value = "{\"authenticated\":false,\"user\":null}"),
                    @ExampleObject(name = "Sessão autenticada", value = "{\"authenticated\":true,\"user\":{\"subject\":\"e5a7b8d1-1234-4567-8901-123456789abc\",\"username\":\"usuario\",\"email\":\"usuario@example.com\",\"name\":\"Usuário CashPilot\"}}")
            }))
    })
    AuthSessionResponse me(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return new AuthSessionResponse(false, null);
        }

        if (authentication.getPrincipal() instanceof OAuth2User user) {
            Map<String, Object> claims = user.getAttributes();
            String username = firstNonBlank(
                    stringClaim(claims, "preferred_username"),
                    stringClaim(claims, "email"),
                    user.getName());
            String name = firstNonBlank(stringClaim(claims, "name"), username);
            return new AuthSessionResponse(true, new UserProfile(
                    firstNonBlank(stringClaim(claims, "sub"), user.getName()),
                    username,
                    stringClaim(claims, "email"),
                    name));
        }

        return new AuthSessionResponse(true, new UserProfile(
                authentication.getName(), authentication.getName(), null, authentication.getName()));
    }

    @PostMapping("/logout")
    @Operation(
            summary = "Encerrar sessão",
            description = "Encerra a sessão HTTP atual. Envie no header o token obtido em GET /api/auth/csrf.",
            parameters = @Parameter(name = "X-CSRF-TOKEN", in = ParameterIn.HEADER, required = true, description = "Token retornado pelo endpoint /api/auth/csrf."),
            security = @SecurityRequirement(name = "SessionCookie"))
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Sessão encerrada"),
            @ApiResponse(responseCode = "403", description = "Token CSRF ausente ou inválido")
    })
    void logoutDocumentation() {
        // O Spring Security processa /api/auth/logout antes que a requisição chegue ao controller.
    }

    private static String stringClaim(Map<String, Object> claims, String name) {
        Object value = claims.get(name);
        return value instanceof String stringValue ? stringValue : null;
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }
}
