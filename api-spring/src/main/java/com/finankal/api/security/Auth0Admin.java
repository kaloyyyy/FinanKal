package com.finankal.api.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.Map;

/** Removes a user from Auth0 through the Management API (machine-to-machine app with only delete:users). */
@Component
public class Auth0Admin {

    private final String domain;
    private final String clientId;
    private final String clientSecret;
    private static final Logger log = LoggerFactory.getLogger(Auth0Admin.class);

    private final RestClient http;

    public Auth0Admin(@Value("${auth0.domain}") String domain,
                      @Value("${auth0.management.client-id:}") String clientId,
                      @Value("${auth0.management.client-secret:}") String clientSecret) {
        this.domain = domain;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(5));
        this.http = RestClient.builder().requestFactory(factory).build();
        if (clientId.isBlank() || clientSecret.isBlank()) {
            log.warn("AUTH0_MGMT_CLIENT_ID/SECRET not set: account deletion will not remove users from Auth0");
        }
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
