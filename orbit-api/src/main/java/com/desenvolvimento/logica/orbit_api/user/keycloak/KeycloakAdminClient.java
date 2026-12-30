package com.desenvolvimento.logica.orbit_api.user.keycloak;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class KeycloakAdminClient {

    private final RestClient rest;
    private final String realm;
    private final String clientId;
    private final String clientSecret;

    public KeycloakAdminClient(@Value("${orbit.keycloak.base-url}") String baseUrl,
                               @Value("${orbit.keycloak.realm}") String realm,
                               @Value("${orbit.keycloak.client-id}") String clientId,
                               @Value("${orbit.keycloak.client-secret}") String clientSecret) {
        this.rest = RestClient.create(baseUrl);
        this.realm = realm;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    public Optional<String> findUserId(String username) {
        List<KeycloakUser> users = rest.get()
                .uri("/admin/realms/{realm}/users?username={username}&exact=true", realm, username)
                .headers(headers -> headers.setBearerAuth(token()))
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });
        return users.stream().map(KeycloakUser::id).findFirst();
    }

    public String createUser(String username, String email, String firstName,
                             String lastName, String temporaryPassword) {
        var body = Map.of(
                "username", username,
                "email", email,
                "firstName", firstName,
                "lastName", lastName,
                "enabled", true,
                "credentials", List.of(Map.of(
                        "type", "password",
                        "value", temporaryPassword,
                        "temporary", true)));

        var location = rest.post()
                .uri("/admin/realms/{realm}/users", realm)
                .headers(headers -> headers.setBearerAuth(token()))
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .toBodilessEntity()
                .getHeaders()
                .getLocation();

        var path = location.getPath();
        return path.substring(path.lastIndexOf('/') + 1);
    }

    private String token() {
        var form = new LinkedMultiValueMap<String, String>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);

        TokenResponse body = rest.post()
                .uri("/realms/{realm}/protocol/openid-connect/token", realm)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(TokenResponse.class);
        assert body != null;
        return body
                .accessToken();
    }

    private record KeycloakUser(String id) {
    }

    private record TokenResponse(@JsonProperty("access_token") String accessToken) {
    }
}