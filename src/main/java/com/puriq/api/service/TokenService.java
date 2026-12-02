
package com.puriq.api.service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

@Service
public class TokenService {

    private final SecureRandom random = new SecureRandom();

    private record TokenInfo(
            String correo, Instant expiracion) {}

    private final Map<String, TokenInfo> tokens =
            new ConcurrentHashMap<>();

    // Generar token
    public String generar(String correo) {

        Instant ahora = Instant.now();

        tokens.entrySet().removeIf(entry ->
            !entry.getValue().expiracion().isAfter(ahora));

        byte[] bytes = new byte[32];
        random.nextBytes(bytes);

        String token = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);

        tokens.put(token, new TokenInfo(
                correo, ahora.plusSeconds(1800)));

        return token;
    }

    // Validar token
    public String validar(String token) {

        TokenInfo info = tokens.get(token);

        if (info == null) {
            return null;
        }

        if (!info.expiracion().isAfter(Instant.now())) {

            tokens.remove(token);
            return null;
        }

        return info.correo();
    }

    // Revocar token
    public void revocar(String token) {
        tokens.remove(token);
    }
}
