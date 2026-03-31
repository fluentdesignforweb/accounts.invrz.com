package app.invrz.accounts.utils;

import app.invrz.accounts.model.UserAuthModel;
import app.invrz.accounts.model.UserSessionModel;
import app.invrz.accounts.repository.UserSessionRepository;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

@Service
public class TokenService {

    private final String jwtSecret;
    private final UserSessionRepository sessionRepository;

    public TokenService(@Value("${app.jwt.secret}") String jwtSecret, UserSessionRepository sessionRepository) {
        this.jwtSecret = jwtSecret;
        this.sessionRepository = sessionRepository;
    }

    // -----------------------
    // Access Token (short-lived)
    // -----------------------
    public String generateAccessToken(UserAuthModel user) {
        Instant now = Instant.now();
        Instant expiry = now.plus(15, ChronoUnit.MINUTES);

        String token = JWT.create()
                .withIssuer("invrz")
                .withSubject(user.getUserId().toString())
                .withClaim("username", user.getUsername())
                .withClaim("auth_method", user.getAuthSettings().getPreferredMethod().name())
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(expiry))
                .sign(Algorithm.HMAC256(jwtSecret));

        // Log the generated token
        System.out.println("Generated Access Token: " + token);

        return token;
    }

    // -----------------------
    // Refresh Token (long-lived)
    // -----------------------
    public String generateRefreshToken(UserAuthModel user) {
        String token = UUID.randomUUID().toString(); // secure random UUID

        // store refresh token in DB with TTL and version
        UserSessionModel session = new UserSessionModel();
        session.setUserId(user.getUserId());
        session.setRefreshToken(token);
        session.setCreatedAt(Instant.now());
        session.setExpiresAt(Instant.now().plus(30, ChronoUnit.DAYS));
        session.setRevoked(false);

        sessionRepository.save(session);

        return token;
    }

    // -----------------------
    // ID Token (for OpenID Connect)
    // -----------------------
    public String generateIdToken(UserAuthModel user) {
        Instant now = Instant.now();
        Instant expiry = now.plus(15, ChronoUnit.MINUTES);

        return JWT.create()
                .withIssuer("invrz")
                .withSubject(user.getUserId().toString())
                .withClaim("username", user.getUsername())
                .withClaim("name", user.getProfile().getName())
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(expiry))
                .sign(Algorithm.HMAC256(jwtSecret));
    }

    // -----------------------
    // Verify Access Token
    // -----------------------
    public DecodedJWT verifyAccessToken(String token) {
        
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        JWTVerifier verifier = JWT.require(Algorithm.HMAC256(jwtSecret))
                .withIssuer("invrz")
                .build();
        return verifier.verify(token);
    }

    // -----------------------
    // Verify Refresh Token
    // -----------------------
    public Optional<UserSessionModel> verifyRefreshToken(String token) {
        Optional<UserSessionModel> sessionOpt = sessionRepository.findByRefreshToken(token);

        if (sessionOpt.isEmpty()) return Optional.empty();

        UserSessionModel session = sessionOpt.get();

        if (session.isRevoked() || session.getExpiresAt().isBefore(Instant.now())) {
            return Optional.empty();
        }

        return Optional.of(session);
    }

    // -----------------------
    // Revoke refresh token
    // -----------------------
    public void revokeRefreshToken(String token) {
        sessionRepository.findByRefreshToken(token).ifPresent(session -> {
            session.setRevoked(true);
            sessionRepository.save(session);
        });
    }
}
