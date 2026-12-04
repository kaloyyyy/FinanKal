package com.finankal.api.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

/** Removes a user from Auth0 through the Management API (machine-to-machine app with only delete:users). */
@Component
public class Auth0Admin {

    private final String domain;
    private final String clientId;
    private final String clientSecret;
    private final RestClient http = RestClient.create();

    public Auth0Admin(@Value("${auth0.domain}") String domain,
                      @Value("${auth0.management.client-id:}") String clientId,
                      @Value("${auth0.management.client-secret:}") String clientSecret) {
        this.domain = domain;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    public void deleteUser(String subject) {
        @SuppressWarnings("unchecked")
        Map<String, Object> token = http.post().uri("https://" + domain + "/oauth/token")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("grant_type", "client_credentials", "client_id", clientId,
                        "client_secret", clientSecret, "audience", "https://" + domain + "/api/v2/"))
                .retrieve().body(Map.class);
        http.delete().uri("https://" + domain + "/api/v2/users/{id}", subject)
                .headers(h -> h.setBearerAuth((String) token.get("access_token")))
                .retrieve().toBodilessEntity();
    }
}
