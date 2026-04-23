package com.example.backend.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.security.PublicKey;
import java.util.Base64;
import java.util.Collections;

@Component
@RequiredArgsConstructor
public class ClerkJwtAuthFilter extends OncePerRequestFilter {


    private final ClerkJwksProvider jwksProvider;
    @Value("${clerk.issuer}")
    private String clerkIssuer;
    @Value("${app.security.allow-public-register:false}")
    private boolean allowPublicRegister;
    @Value("${app.security.allow-public-file-upload:false}")
    private boolean allowPublicFileUpload;
    @Value("${app.security.allow-public-file-myFiles:false}")
    private boolean allowPublicFileMyFiles;
    @Value("${app.security.allow-public-file-public:false}")
    private boolean allowPublicFilePublic;
    @Value("${app.security.dev-public-file-upload-clerk-id:}")
    private String devPublicFileUploadClerkId;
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
    @Value("${app.security.allow-public-payments:false}")
    private boolean allowPublicPayments;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        if (isHealthCheckRequest(request) || isWebhookRequest(request) || isPublicFileRequest(request) || isDevelopmentPublicRequest(request)) {
            filterChain.doFilter(request, response);
            return;
        }
        if (isDevelopmentMockAuthenticationRequest(request)) {
            setDevelopmentAuthentication();
            filterChain.doFilter(request, response);
            return;
        }
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Authorization header missing/invalid");
            return;
        }

        try {
            String token = authHeader.substring(7);
            String[] chunks = token.split("\\.");
            if (chunks.length < 3) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid JWT token ");
                return;
            }

            String headerJson = new String(Base64.getUrlDecoder().decode(chunks[0]));
            ObjectMapper mapper = new ObjectMapper();
            JsonNode node = mapper.readTree(headerJson);

            if (!node.has("kid")) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "token had is missing");
                return;
            }
            String kid = node.get("kid").asText();

            PublicKey publicKey = jwksProvider.getPublicKey(kid);

            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(publicKey)
                    .setAllowedClockSkewSeconds(60)
                    .requireIssuer(clerkIssuer)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            String clerkId = claims.getSubject();
            String role = claims.get("role", String.class);
            UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(clerkId, null, Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role)));
            SecurityContextHolder.getContext().setAuthentication(authenticationToken);

        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "invalid JWT token:" + e.getMessage());
            return;
        }

        // review-before-edit: only JWT validation errors should become 403; let downstream upload/service errors surface normally.
        filterChain.doFilter(request, response);
    }

    private void setDevelopmentAuthentication() {
        if (devPublicFileUploadClerkId == null || devPublicFileUploadClerkId.isBlank()) {
            throw new IllegalStateException("app.security.dev-public-file-upload-clerk-id must be set when public file upload is enabled");
        }

        // review-before-edit: inject a dev-only principal so upload services can resolve clerkId
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                devPublicFileUploadClerkId,
                null,
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_DEV"))
        );
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);
    }

    private boolean isWebhookRequest(HttpServletRequest request) {
        return request.getRequestURI().contains("/webhooks");
    }

    private boolean isHealthCheckRequest(HttpServletRequest request) {
        return request.getRequestURI().endsWith("/actuator/health");
    }

    private boolean isPublicFileRequest(HttpServletRequest request) {
        return request.getRequestURI().contains("/files/public/");
    }

    private boolean isDevelopmentPublicRequest(HttpServletRequest request) {
        String requestUri = request.getRequestURI();
        return (allowPublicRegister && requestUri.endsWith("/register"))
                || (allowPublicFileDownload && requestUri.contains("/files/download/"));
    }

    private boolean isDevelopmentMockAuthenticationRequest(HttpServletRequest request) {
        String requestUri = request.getRequestURI();
        return (allowPublicFileUpload && requestUri.endsWith("/files/upload"))
                || (allowPublicFileMyFiles && requestUri.endsWith("/files/my"))
                || (allowPublicFilePreview && requestUri.matches(".*/files/preview/[^/]+$"))
                || (allowPublicFileDelete && requestUri.matches(".*/files/[^/]+$"))
                || (allowPublicFileTogglePublic && requestUri.matches(".*/files/[^/]+/toggle-public$"))
                || (allowPublicUserCredits && requestUri.contains("/users/credits"))
                || (allowPublicPayments && requestUri.contains("/payments/"))
                ;
    }
}
