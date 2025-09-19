package com.gowatch.security;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component
public class JwtUtil {

    @Value("${JWT_SECRET}")
    private String secret;

    private static String staticSecretKey;

    @PostConstruct
    public void init() {
        staticSecretKey = secret;
    }

    private static final String HMAC_ALGO = "HmacSHA256";
    private static final long EXPIRATION_TIME = 1000 * 60 * 60 * 24;

    private static String base64UrlEncode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String sign(String data) throws Exception {
        Mac hmac = Mac.getInstance(HMAC_ALGO);
        SecretKeySpec keySpec = new SecretKeySpec(staticSecretKey.getBytes(StandardCharsets.UTF_8), HMAC_ALGO);
        hmac.init(keySpec);
        return base64UrlEncode(hmac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
    }

    public static String generateToken(String email) throws Exception {
        System.out.println("email dari method generate token " + email);
        long nowMillis = System.currentTimeMillis();
        long expMillis = nowMillis + EXPIRATION_TIME;

        String headerJson = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
        String payloadJson = String.format("{\"sub\":\"%s\",\"exp\":%d}", email, expMillis);

        String header = base64UrlEncode(headerJson.getBytes(StandardCharsets.UTF_8));
        String payload = base64UrlEncode(payloadJson.getBytes(StandardCharsets.UTF_8));

        String signature = sign(header + "." + payload);

        return header + "." + payload + "." + signature;
    }

    public static String validateTokenAndExtractEmail(String token) throws Exception {
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new RuntimeException("Token tidak valid");
        }

        String header = parts[0];
        String payload = parts[1];
        String signature = parts[2];

        String expectedSig = sign(header + "." + payload);
        if (!expectedSig.equals(signature)) {
            throw new RuntimeException("Signature tidak cocok");
        }

        String payloadJson = new String(Base64.getUrlDecoder().decode(payload), StandardCharsets.UTF_8);

        String sub = payloadJson.split("\"sub\":\"")[1].split("\"")[0];
        System.out.println("sub " + sub);
        long exp = Long.parseLong(payloadJson.split("\"exp\":")[1].replaceAll("[^0-9]", ""));

        if (System.currentTimeMillis() > exp) {
            throw new RuntimeException("Token sudah expired");
        }

        return sub;
    }
}
