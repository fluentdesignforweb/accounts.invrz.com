package app.invrz.accounts.utils.Tokenizer;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;

import app.invrz.accounts.model.UserModel;
import app.invrz.accounts.repository.UserRepository;
import app.invrz.accounts.utils.ValidationUtil;

import com.auth0.jwt.exceptions.JWTVerificationException;

import java.util.Date;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class Tokenizer {

    private final String secretKey;
    private final UserRepository userRepository;
    private final ValidationUtil validationUtil;

    public Tokenizer(@Value("${app.jwt.secret}") String secretKey, UserRepository userRepository, ValidationUtil validationUtil) {
        this.secretKey = secretKey;
        this.userRepository = userRepository;
        this.validationUtil = validationUtil;
    }

    // token types defined with enum keys
    private final Map<TokenType, Integer> tokenTypeMap;
    {
        Map<TokenType, Integer> tmp = new java.util.HashMap<>();
        tmp.put(TokenType.AUTH_SHORT, 300);        // 5 minutes (password reset, magic link)
        tmp.put(TokenType.AUTH_LONG, 2419200);    // 28 days (remember-me token)
        tmp.put(TokenType.SIGNUP, 1800);          // 30 minutes (signup verification)
        tmp.put(TokenType.LOGIN, 600);            // 10 minutes (multi-step login)
        tmp.put(TokenType.MAGIC_LINK, 300);       // 5 minutes (passwordless magic link)
        tmp.put(TokenType.ULTRA_SHORT, 60);       // 1 minute (OTP)
        tmp.put(TokenType.SHORT, 900);            // 15 minutes (general short-lived token)
        tmp.put(TokenType.LONG, 604800);          // 7 days (general long-lived token)
        tmp.put(TokenType.ULTRA_LONG, 31536000);  // 365 days (very long-lived token)
        tmp.put(TokenType.REFRESH, 2592000);      // 30 days (refresh token)
        tmp.put(TokenType.PASSWORDLESS, 600);     // 10 minutes (passwordless authentication)
        tmp.put(TokenType.VERIFY_PHONE, 600);     // 10 minutes (phone verification)
        tmp.put(TokenType.VERIFY_OTP, 300);       // 5 minutes (OTP verification)
        tmp.put(TokenType.RESET_PASSWORD, 900);   // 15 minutes (password reset)
        tokenTypeMap = java.util.Collections.unmodifiableMap(tmp);
    }

    // keep a String-keyed view for existing code that expects string keys like "ultra_short"
    private final Map<String, Integer> tokentypemap;
    {
        Map<String, Integer> tmp = new java.util.HashMap<>();
        tokenTypeMap.forEach((k, v) -> tmp.put(k.name().toLowerCase(), v));
        tokentypemap = java.util.Collections.unmodifiableMap(tmp);
    }

    // generate a JWT
    public String generateToken(TokenizerObj data) {
        String tokentype = data.getTokentype();
        int expiryInSeconds = tokentypemap.getOrDefault(tokentype, tokentypemap.get("ULTRA_SHORT"));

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

    // Helper method to parse dynamic token types
    private TokenType parseTokenType(String tokentype) {
        if (tokentype.contains("|")) {
            String baseType = tokentype.split("\\|")[0];
            try {
                return TokenType.valueOf(baseType.toUpperCase());
            } catch (IllegalArgumentException e) {
                return null; // Invalid token type
            }
        }
        try {
            return TokenType.valueOf(tokentype.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null; // Invalid token type
        }
    }

    // Updated verifyMagicToken to use TokenType enum
    public TokenVerificationResult verifyMagicToken(String token) {
        try {
            DecodedJWT jwt = verify(token);
            String tokentype = jwt.getClaim("tokentype").asString();
            TokenType tokenTypeEnum = parseTokenType(tokentype);

            if (tokenTypeEnum != TokenType.MAGIC_LINK && tokenTypeEnum != TokenType.PASSWORDLESS) {
                return new TokenVerificationResult(false, null, null, null, 0, "Token is not a magic or passwordless token", null);
            }

            String username = jwt.getClaim("username").asString();
            String usertype = jwt.getClaim("usertype").asString();
            int version = jwt.getClaim("version").asInt();

            boolean isPhone = validationUtil.isValidPhone(username);
            boolean isEmail = validationUtil.isValidEmail(username);

            if (!isPhone && !isEmail) {
                return new TokenVerificationResult(false, null, null, null, 0, "Not a valid token", null);
            }

            Optional<UserModel> userOpt = isPhone
                ? userRepository.findByPhone(username)
                : userRepository.findByEmail(username);

            if (userOpt.isEmpty()) {
                return new TokenVerificationResult(false, null, null, null, 0, "User not found for token", null);
            }

            if (userOpt.get().getVersion() != version) {
                return new TokenVerificationResult(false, null, null, null, 0, "Not a valid token", null);
            }

            Date exp = jwt.getExpiresAt();
            long nowMillis = System.currentTimeMillis();
            long timeLeftMillis = exp.getTime() - nowMillis;
            if (timeLeftMillis <= 0) {
                return new TokenVerificationResult(false, username, null, null, 0, "Token expired", null);
            }

            TokenizerObj authObj = new TokenizerObj(username, usertype, TokenType.ULTRA_LONG.toString(), System.currentTimeMillis(), version);
            String newAuthToken = this.generateToken(authObj);
            int expiresIn = tokentypemap.get(TokenType.ULTRA_LONG.toString());
            return new TokenVerificationResult(true, username, TokenType.ULTRA_LONG.toString(), newAuthToken, expiresIn,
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

            boolean isPhone = validationUtil.isValidPhone(username);
            boolean isEmail = validationUtil.isValidEmail(username);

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
}
