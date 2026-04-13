package com.example.backend.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class ClerkJwtAuthFilterTest {

    @Mock
    private ClerkJwksProvider jwksProvider;

    private ClerkJwtAuthFilter clerkJwtAuthFilter;

    @BeforeEach
    void setUp() {
        clerkJwtAuthFilter = new ClerkJwtAuthFilter(jwksProvider);
        ReflectionTestUtils.setField(clerkJwtAuthFilter, "clerkIssuer", "https://clerk.test");
        SecurityContextHolder.clearContext();
    }

    @Test
    void doFilterInternal_skipsAuthenticationForWebhookPath() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/webhooks/clerk");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain filterChain = new MockFilterChain();

        clerkJwtAuthFilter.doFilterInternal(request, response, filterChain);

        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        then(jwksProvider).should(never()).getPublicKey(anyString());
    }

    @Test
    void doFilterInternal_returnsForbiddenWhenAuthorizationHeaderMissing() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/profiles");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain filterChain = new MockFilterChain();

        clerkJwtAuthFilter.doFilterInternal(request, response, filterChain);

        assertThat(response.getStatus()).isEqualTo(403);
        assertThat(response.getErrorMessage()).isEqualTo("Authorization header missing/invalid");
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        then(jwksProvider).should(never()).getPublicKey(anyString());
    }

    @Test
    void doFilterInternal_returnsForbiddenWhenKidIsMissing() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/profiles");
        request.addHeader("Authorization", "Bearer " + jwtWithoutKid());
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain filterChain = new MockFilterChain();

        clerkJwtAuthFilter.doFilterInternal(request, response, filterChain);

        assertThat(response.getStatus()).isEqualTo(403);
        assertThat(response.getErrorMessage()).isEqualTo("token had is missing");
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        then(jwksProvider).should(never()).getPublicKey(anyString());
    }

    @Test
    void doFilterInternal_setsAuthenticationWhenJwtIsValid() throws Exception {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(2048);
        KeyPair keyPair = keyPairGenerator.generateKeyPair();

        given(jwksProvider.getPublicKey("kid_123")).willReturn(keyPair.getPublic());

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/profiles");
        request.addHeader("Authorization", "Bearer " + validJwt(keyPair, "kid_123"));
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain filterChain = new MockFilterChain();

        clerkJwtAuthFilter.doFilterInternal(request, response, filterChain);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(authentication).isNotNull();
        assertThat(authentication.getPrincipal()).isEqualTo("clerk_123");
        assertThat(authentication.getAuthorities()).extracting("authority").containsExactly("ROLE_USER");
        then(jwksProvider).should().getPublicKey("kid_123");
    }

    private String jwtWithoutKid() {
        String header = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"alg\":\"RS256\",\"typ\":\"JWT\"}".getBytes());
        String payload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"sub\":\"clerk_123\",\"iss\":\"https://clerk.test\",\"role\":\"USER\"}".getBytes());
        return header + "." + payload + ".signature";
    }

    private String validJwt(KeyPair keyPair, String kid) {
        return Jwts.builder()
                .setHeaderParam("kid", kid)
                .setSubject("clerk_123")
                .setIssuer("https://clerk.test")
                .claim("role", "USER")
                .signWith(keyPair.getPrivate(), SignatureAlgorithm.RS256)
                .compact();
    }
}
