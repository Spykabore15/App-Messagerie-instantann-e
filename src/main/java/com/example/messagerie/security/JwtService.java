package com.example.messagerie.security;

import com.example.messagerie.entity.Utilisateur;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.function.Function;
import io.jsonwebtoken.JwtException;
@Service
public class JwtService {

    private final SecretKey cleSignature;
    private final long expirationMs;

    public JwtService(
            @Value("${app.jwt.secret}") String secretBase64,
            @Value("${app.jwt.expiration-ms}") long expirationMs
    ) {
        this.cleSignature = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(secretBase64)
        );
        this.expirationMs = expirationMs;
    }

    public String genererToken(Utilisateur utilisateur) {
        Date maintenant = new Date();
        Date expiration = new Date(
                maintenant.getTime() + expirationMs
        );

        return Jwts.builder()
                .subject(utilisateur.getUsername())
                .claim("utilisateurId", utilisateur.getId())
                .issuedAt(maintenant)
                .expiration(expiration)
                .signWith(cleSignature)
                .compact();
    }

    public String extraireUsername(String token) {
        return extraireClaim(token, Claims::getSubject);
    }

    public Long extraireUtilisateurId(String token) {
        Number utilisateurId = extraireTousLesClaims(token)
                .get("utilisateurId", Number.class);

        if (utilisateurId == null) {
            throw new JwtException(
                    "Le JWT ne contient pas d'identifiant utilisateur"
            );
        }

        return utilisateurId.longValue();
    }
    public boolean estTokenValide(
            String token,
            String usernameAttendu
    ) {
        String usernameToken = extraireUsername(token);

        return usernameToken.equalsIgnoreCase(usernameAttendu)
                && !estExpire(token);
    }

    public long getExpirationMs() {
        return expirationMs;
    }

    private boolean estExpire(String token) {
        return extraireExpiration(token).before(new Date());
    }

    private Date extraireExpiration(String token) {
        return extraireClaim(token, Claims::getExpiration);
    }

    private <T> T extraireClaim(
            String token,
            Function<Claims, T> extracteur
    ) {
        Claims claims = extraireTousLesClaims(token);
        return extracteur.apply(claims);
    }

    private Claims extraireTousLesClaims(String token) {
        return Jwts.parser()
                .verifyWith(cleSignature)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
    public boolean estTokenValide(String token) {
        try {
            extraireTousLesClaims(token);
            return !estExpire(token);
        } catch (JwtException | IllegalArgumentException exception) {
            return false;
        }
    }
}