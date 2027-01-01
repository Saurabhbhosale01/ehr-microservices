package com.helthyfy.common.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {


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
                // Accept Keycloak JWTs sent as "Authorization: Bearer <token>"
                // The issuer-uri in application.yml says which Keycloak to trust
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
        return httpSecurity.build();
    }
}
