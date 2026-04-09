package com.example.backend.security;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;


import java.math.BigInteger;
import java.net.URL;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.RSAPublicKeySpec;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Profile("dev")
public class ClerkJwksProvider {

    private static final long CACHE_TTL = 3600000; //1 hour
    private final Map<String, PublicKey> keyCache = new ConcurrentHashMap<>();
    private long lastFetchTime = 0;

    @Value("${clerk.jwks-url}")
    private String jwksUrl;

    public PublicKey getPublicKey(String kid) throws Exception {
        boolean expired = System.currentTimeMillis() - lastFetchTime >= CACHE_TTL;

        if (!keyCache.containsKey(kid) || expired) {
            synchronized (this) {
                // 👇 ダブルチェック（超重要）
                expired = System.currentTimeMillis() - lastFetchTime >= CACHE_TTL;

                if (!keyCache.containsKey(kid) || expired) {
                    refreshKeys();
                }
            }
        }

        PublicKey key = keyCache.get(kid);

        if (key == null) {
            throw new RuntimeException("Public key not found for kid: " + kid);
        }
        return key;
    }

    private void refreshKeys() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode jwks = mapper.readTree(new URL(jwksUrl));

        JsonNode keys = jwks.get("keys");

        // 👇 新しいマップを作る
        Map<String, PublicKey> newCache = new HashMap<>();

        for (JsonNode node : keys) {
            String kid = node.get("kid").asText();
            String kty = node.get("kty").asText();
            String alg = node.get("alg").asText();

            if ("RSA".equals(kty) && "RS256".equals(alg)) {
                String n = node.get("n").asText();
                String e = node.get("e").asText();

                PublicKey key = createPublicKey(n, e);
                newCache.put(kid, key);
            }
        }

        keyCache.clear();
        keyCache.putAll(newCache);

        lastFetchTime = System.currentTimeMillis();    }

    private PublicKey createPublicKey(String modulus, String exponent) throws Exception {
        byte[] modulusBytes = Base64.getUrlDecoder().decode(modulus);
        byte[] exponentBytes = Base64.getUrlDecoder().decode(exponent);

        BigInteger modulusBigInt = new BigInteger(1, modulusBytes);
        BigInteger exponentBigInt = new BigInteger(1, exponentBytes);

        RSAPublicKeySpec spec = new RSAPublicKeySpec(modulusBigInt, exponentBigInt);
        KeyFactory factory = KeyFactory.getInstance("RSA");
        return factory.generatePublic(spec);

    }

}
