package com.helthyfy.common.config;



import com.helthyfy.practice.dto.PracticeStatus;
import com.helthyfy.practice.repository.PracticeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.oauth2.server.resource.authentication.JwtIssuerAuthenticationManagerResolver;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final PracticeRepository practiceRepository;

    // Our Keycloak address, e.g. http://localhost:8092
    @Value("${keycloak.admin.server-url}")
    private String keycloakUrl;

    // The realm for platform users (not tied to one practice)
    @Value("${keycloak.admin.platform-realm}")
    private String platformRealm;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        httpSecurity
                // CSRF attacks rely on cookies the browser sends by itself
                // We use a token in the Authorization header, so it isn't needed(CSRF attack is not possible so disabled it).
                .csrf(AbstractHttpConfigurer::disable)
                //needs logged-in user
                .authorizeHttpRequests(auth -> auth
                        // public: Swagger UI page, its static files, and the OpenAPI spec (paths set in application.yml)
                        .requestMatchers(
                                "/api/helthify/swagger-ui.html",
                                "/api/helthify/swagger-ui/**",
                                "/api/helthify/api-docs/**").permitAll()
                        .anyRequest().authenticated());
        httpSecurity
                // Accept Keycloak JWTs sent as "Authorization: Bearer <token>".
                // Every practice has its own realm, so there is no single issuer to trust.
                // Spring reads "iss" from each token, asks isTrusted(), and if the answer is yes
                // it downloads that realm's public keys (once, then cached) and checks the token.
                .oauth2ResourceServer(oauth2 -> oauth2.authenticationManagerResolver(JwtIssuerAuthenticationManagerResolver.fromTrustedIssuers(this::isTrusted)));
        return httpSecurity.build();
    }

    // True only for a realm on OUR Keycloak that is the platform realm or an ACTIVE practice.
    // Without this check anyone could run their own Keycloak and sign their own tokens.
    private boolean isTrusted(String issuer) {
        String prefix = keycloakUrl + "/realms/";
        if (!issuer.startsWith(prefix)) {
            return false;
        }
        String realm = issuer.substring(prefix.length());
        return realm.equals(platformRealm) || practiceRepository.existsBySchemaNameAndStatus(realm, PracticeStatus.ACTIVE);
    }
}
