package app.invrz.accounts.utils.Tokenizer;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;

import app.invrz.accounts.model.UserModel;
import app.invrz.accounts.repository.UserRepository;

import com.auth0.jwt.exceptions.JWTVerificationException;

import java.util.Date;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class Tokenizer {

    private final String secretKey;
    private final UserRepository userRepository;

    public Tokenizer(@Value("${app.jwt.secret}") String secretKey, UserRepository userRepository) {
        this.secretKey = secretKey;
        this.userRepository = userRepository;
    }

    private static final Pattern PHONE_PATTERN = Pattern.compile("\\d{10,}");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$");

    // token types and their lifetimes (seconds)
    private final Map<String, Integer> tokentypemap = Map.of(
        "ultra_short", 300,        // 5 minutes (password reset, magic link)
        "signup", 300,
        "magic", 600,              // 10 minutes (magic link)
        "short", 3600,             // 1 hour (secure operations)
        "long", 86400,             // 1 day (login token, SSO token)
        "ultra_long", 2592000,     // 30 days (remember device)
        "refresh", 7776000         // 90 days (refresh token)
    );

    // generate a JWT
    public String generateToken(TokenizerObj data) {
        String tokentype = data.getTokentype();
        int expiryInSeconds = tokentypemap.getOrDefault(tokentype, tokentypemap.get("ultra_short"));

        Algorithm algorithm = Algorithm.HMAC256(secretKey);
        Date now = new Date();
        Date expiresAt = new Date(now.getTime() + expiryInSeconds * 1000L);

        return JWT.create()
            .withIssuer("invrz")
            .withIssuedAt(now)
            .withExpiresAt(expiresAt)
            .withClaim("username", data.getUsername())
            .withClaim("usertype", data.getUsertype())
            .withClaim("tokentype", data.getTokentype())
            .withClaim("timestamp", data.getTimestamp())
            .withClaim("version", data.getVersion())
            .sign(algorithm);
    }

    // verify a token generically (magic or auth)
    public DecodedJWT verify(String token) throws JWTVerificationException {
        Algorithm algorithm = Algorithm.HMAC256(secretKey);
        JWTVerifier verifier = JWT.require(algorithm)
            .withIssuer("invrz")
            .build();
        return verifier.verify(token);
    }

    // helper to verify magic link specifically, returning a result or throwing
    public TokenVerificationResult verifyMagicToken(String token) {
        try {
            DecodedJWT jwt = verify(token);
            String tokentype = jwt.getClaim("tokentype").asString();
            if (!"magic".equals(tokentype)) {
                return new TokenVerificationResult(false, null, null, null, 0, "Token is not a magic token", null);
            }
            String username = jwt.getClaim("username").asString();
            String usertype = jwt.getClaim("usertype").asString();
            int version = jwt.getClaim("version").asInt();


            boolean isPhone = isPhone(username);
            boolean isEmail = isEmail(username);

            if (!isPhone && !isEmail) {
                return new TokenVerificationResult(false, null, null, null, 0, "Not a valid token", null);
            }

            Optional<UserModel> userOpt = isPhone
                ? userRepository.findByPhone(username)
                : userRepository.findByEmail(username);

            if (userOpt.isEmpty()) {
                // no user found for this token
                return new TokenVerificationResult(false, null, null, null, 0, "User not found for token", null);
            }

            if (userOpt.get().getVersion() != version) {
                // version mismatch due to user initiating log out from all devices, token invalid
                return new TokenVerificationResult(false, null, null, null, 0, "Not a valid token", null);
            }

            Date exp = jwt.getExpiresAt();
            long nowMillis = System.currentTimeMillis();
            long timeLeftMillis = exp.getTime() - nowMillis;
            if (timeLeftMillis <= 0) {
                return new TokenVerificationResult(false, username, null, null, 0, "Token expired", null);
            }
            
            // token valid, we can issue a new auth token if desired
            TokenizerObj authObj = new TokenizerObj(username, usertype, "ultra_long", System.currentTimeMillis(), version);
            String newAuthToken = this.generateToken(authObj);
            int expiresIn = tokentypemap.get("ultra_long");
            return new TokenVerificationResult(true, username, "ultra_long", newAuthToken, expiresIn,
                    "Magic link verified, auth token generated", usertype);
        } catch (JWTVerificationException ex) {
            return new TokenVerificationResult(false, null, null, null, 0, "Invalid or expired magic token", null);
        }
    }

    // helper to verify auth token used in API requests
    public TokenVerificationResult verifyAuthToken(String token) {
        try {
            // Remove 'Bearer ' prefix if present
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            DecodedJWT jwt = verify(token);
            String tokentype = jwt.getClaim("tokentype").asString();
            if (!tokentypemap.containsKey(tokentype) || tokentype.equals("magic")) {
                // invalid token type for auth
                return new TokenVerificationResult(false, null, null, null, 0, "Token is not valid for auth", null);
            }
            String username = jwt.getClaim("username").asString();
            String usertype = jwt.getClaim("usertype").asString();
            int version = jwt.getClaim("version").asInt();


            boolean isPhone = isPhone(username);
            boolean isEmail = isEmail(username);

            if (!isPhone && !isEmail) {
                return new TokenVerificationResult(false, null, null, null, 0, "Not a valid token", null);
            }

            Optional<UserModel> userOpt = isPhone
                ? userRepository.findByPhone(username)
                : userRepository.findByEmail(username);

            if (userOpt.isEmpty()) {
                // no user found for this token
                return new TokenVerificationResult(false, null, null, null, 0, "User not found for token", null);
            }

            if (userOpt.get().getVersion() != version) {
                // version mismatch due to user initiating log out from all devices, token invalid
                return new TokenVerificationResult(false, null, null, null, 0, "Not a valid token", null);
            }

            // Optionally: refresh token if near expiry
            Date exp = jwt.getExpiresAt();
            long nowMillis = System.currentTimeMillis();
            long timeLeft = exp.getTime() - nowMillis;

            int expirySeconds = tokentypemap.get(tokentype);

            String outgoingToken = token;
            int outgoingExpire = expirySeconds;

            // If token is close to expiry, refresh it
            if (timeLeft < (expirySeconds * 1000L) / 2) {
                // e.g. refresh if less than half of time left
                TokenizerObj newObj = new TokenizerObj(username, usertype, tokentype, System.currentTimeMillis(), version);
                outgoingToken = this.generateToken(newObj);
                outgoingExpire = tokentypemap.get(tokentype);
            }
            
            return new TokenVerificationResult(true, username, tokentype, outgoingToken, outgoingExpire,
                    "Auth token valid", usertype);
        } catch (JWTVerificationException ex) {
            return new TokenVerificationResult(false, null, null, null, 0, "Invalid or expired auth token", null);
        }
    }

    private boolean isPhone(String input) {
        return PHONE_PATTERN.matcher(input).matches();
    }

    private boolean isEmail(String input) {
        return EMAIL_PATTERN.matcher(input).matches();
    }
}
