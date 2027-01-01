package com.helthyfy.keycloak;

import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(KeycloakAdminProperties.class)
public class KeycloakAdminConfig {


    // One shared client for the whole app.
    // Create a Keycloak client that our backend can use
    // to perform administrative operations.
    // and the client gets a new token by itself when the old one expires.
    @Bean
    public Keycloak keycloak(KeycloakAdminProperties properties) {
        return KeycloakBuilder.builder()
                .serverUrl(properties.serverUrl())
                .realm(properties.realm())
//               A grant type tells Keycloak which OAuth 2.0 authentication flow your application wants to use. the line that says "log in with a client secret". Without it the builder expects a username and password.
                .grantType(OAuth2Constants.CLIENT_CREDENTIALS)
                .clientId(properties.clientId())
                .clientSecret(properties.clientSecret())
                .build();
    }
}
