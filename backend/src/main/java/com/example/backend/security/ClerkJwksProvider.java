package com.example.backend.security;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


import java.net.URL;
import java.security.PublicKey;
import java.util.HashMap;
import java.util.Map;

@Component
public class ClerkJwksProvider {

    private static final long CACHE_TTL = 3600000; //1 hour
    private final Map<String, PublicKey> keyCache = new HashMap<>();
    private final long lastFetchTime = 0;

    @Value("${clerk.jwks-url}")
    private String jwksUrl;

    public PublicKey getPublicKey(String kid) throws Exception {
        if (keyCache.containsKey(kid) && System.currentTimeMillis() - lastFetchTime < CACHE_TTL) {
            return keyCache.get(kid);
        }
        refreshKeys();
        return keyCache.get(kid);

    }

    private void refreshKeys() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode jwks = mapper.readTree(new URL(jwksUrl));

        JsonNode keys = jwks.get("keys");
    }

}
