package com.example.backend.config;


import com.example.backend.security.ClerkJwtAuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;
import java.util.stream.Stream;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final ClerkJwtAuthFilter clerkJwtAuthFilter;
    @Value("${app.security.allow-public-register:false}")
    private boolean allowPublicRegister;
    @Value("${app.security.allow-public-file-upload:false}")
    private boolean allowPublicFileUpload;
    @Value("${app.security.allow-public-file-myFiles:false}")
    private boolean allowPublicFileMyFiles;
    @Value("${app.security.allow-public-file-public:false}")
    private boolean allowPublicFilePublic;
    @Value("${app.security.allow-public-file-download:false}")
    private boolean allowPublicFileDownload;
    @Value("${app.security.allow-public-file-preview:false}")
    private boolean allowPublicFilePreview;
    @Value("${app.security.allow-public-file-delete:false}")
    private boolean allowPublicFileDelete;
    @Value("${app.security.allow-public-file-toggle-public:false}")
    private boolean allowPublicFileTogglePublic;
    @Value("${app.security.allow-public-user-credits:false}")
    private boolean allowPublicUserCredits;
    @Value("${app.cors.allowed-origins:http://localhost:5173}")
    private String allowedOrigins;
    @Value("${app.security.allow-public-payments:false}")
    private boolean allowPublicPayments;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        httpSecurity.cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> {
                    auth.requestMatchers("/actuator/health", "/webhooks/**", "/files/public/**").permitAll();
                    String[] devPublicPaths = devPublicPaths();
                    if (devPublicPaths.length > 0) {
                        auth.requestMatchers(devPublicPaths).permitAll();
                    }
                    auth.anyRequest().authenticated();
                })
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(clerkJwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return httpSecurity.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        return urlBasedCorsConfigurationSource();
    }


    private UrlBasedCorsConfigurationSource urlBasedCorsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(parseAllowedOrigins());
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    private String[] devPublicPaths() {
        return Stream.of(
                        allowPublicRegister ? "/register" : null,
                        allowPublicFileUpload ? "/files/upload" : null,
                        allowPublicFileMyFiles ? "/files/my" : null,
                        allowPublicFileDelete ? "/files/*" : null,
                        allowPublicFilePreview ? "/files/preview/*" : null,
                        allowPublicFileTogglePublic ? "/files/*/toggle-public" : null,
                        allowPublicUserCredits ? "/users/credits" : null,
                        allowPublicFileDownload ? "/files/download/*" : null,
                        allowPublicPayments ? "/payments/**" : null
                )
                .filter(path -> path != null)
                .toArray(String[]::new);
    }

    private List<String> parseAllowedOrigins() {
        return Stream.of(allowedOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isBlank())
                .toList();
    }
}
