package com.example.messagerie.websocket;

import com.example.messagerie.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

@Component
public class JwtHandshakeInterceptor
        implements HandshakeInterceptor {

    public static final String UTILISATEUR_ID =
            "utilisateurId";

    public static final String USERNAME =
            "username";
    
    public static final String SESSION_ENREGISTREE_ID =
            "sessionEnregistreeId";

    private final JwtService jwtService;

    public JwtHandshakeInterceptor(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public boolean beforeHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Map<String, Object> attributes
    ) {
        String token = extraireToken(request);

        if (token == null || token.isBlank()) {
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return false;
        }

        if (!jwtService.estTokenValide(token)) {
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return false;
        }

        try {
            Long utilisateurId =
                    jwtService.extraireUtilisateurId(token);

            String username =
                    jwtService.extraireUsername(token);

            if (username == null || username.isBlank()) {
                response.setStatusCode(HttpStatus.UNAUTHORIZED);
                return false;
            }

            attributes.put(UTILISATEUR_ID, utilisateurId);
            attributes.put(USERNAME, username);

            return true;

        } catch (RuntimeException exception) {
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return false;
        }
    }

    @Override
    public void afterHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Exception exception
    ) {
        // Aucun traitement nécessaire après le handshake.
    }

    private String extraireToken(
            ServerHttpRequest request
    ) {
        MultiValueMap<String, String> parametres =
                UriComponentsBuilder
                        .fromUri(request.getURI())
                        .build()
                        .getQueryParams();

        return parametres.getFirst("token");
    }
}