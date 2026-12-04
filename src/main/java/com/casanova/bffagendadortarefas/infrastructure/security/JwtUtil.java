package com.casanova.bffagendadortarefas.infrastructure.security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Component
public class JwtUtil {

    // ARGUMENTO DIDÁTICO: A chave secreta é externalizada via variável de ambiente (${JWT_SECRET})
    // para evitar exposição de credenciais no código-fonte (SAST / SonarQube).
    @Value("${jwt.secret}")
    private String secret;

    // ARGUMENTO DIDÁTICO: Converte a chave em bytes UTF-8 (mínimo 64 bytes / 512 bits)
    // atendendo à especificação RFC 7518 para assinatura criptográfica HMAC-SHA512 (HS512).
    private SecretKey getSigningKey() {
        byte[] keyBytes = this.secret.trim().getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public String extractUsername(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }
}
