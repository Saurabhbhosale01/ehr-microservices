package com.helthyfy.keycloak;

import org.springframework.boot.context.properties.ConfigurationProperties;

// Holds everything under "keycloak.admin" in application.yml
@ConfigurationProperties(prefix = "keycloak.admin")
public record KeycloakAdminProperties(
        String serverUrl,         // http://localhost:8092
        String realm,         // master - the realm we log in to
        String clientId,         // helthify-admin - the client you create in Step 0
        String clientSecret         // that client's secret (from env var)
) {
}
