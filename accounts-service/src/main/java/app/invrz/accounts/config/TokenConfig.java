package app.invrz.accounts.config;

import java.time.Duration;
import java.util.EnumMap;

import org.springframework.stereotype.Component;

import app.invrz.accounts.utils.Tokenizer.TokenType;

/**
 * Centralized configuration for token-related settings.
 * Manages TTL (Time-To-Live) durations for different token types.
 */
@Component
public final class TokenConfig {
    private TokenConfig() {}

    private static final EnumMap<TokenType, Duration> TTL_MAP = new EnumMap<>(TokenType.class);
    
    static {
        TTL_MAP.put(TokenType.AUTH_SHORT, Duration.ofMinutes(15));       // Short-lived access token
        TTL_MAP.put(TokenType.AUTH_LONG, Duration.ofDays(28));          // Long-lived remember-me token
        TTL_MAP.put(TokenType.SIGNUP, Duration.ofMinutes(30));          // Signup verification token
        TTL_MAP.put(TokenType.LOGIN, Duration.ofMinutes(10));           // Multi-step login token
        TTL_MAP.put(TokenType.MAGIC_LINK, Duration.ofMinutes(5));       // Passwordless magic-link token
        TTL_MAP.put(TokenType.ULTRA_SHORT, Duration.ofMinutes(1));      // Extremely short-lived token (e.g., OTP)
        TTL_MAP.put(TokenType.SHORT, Duration.ofMinutes(15));           // General short-lived token
        TTL_MAP.put(TokenType.LONG, Duration.ofDays(7));                // General long-lived token
        TTL_MAP.put(TokenType.ULTRA_LONG, Duration.ofDays(365));        // Very long-lived token
        TTL_MAP.put(TokenType.REFRESH, Duration.ofDays(30));            // Refresh token
        TTL_MAP.put(TokenType.PASSWORDLESS, Duration.ofMinutes(10));    // Passwordless authentication token
        TTL_MAP.put(TokenType.VERIFY_PHONE, Duration.ofMinutes(10));    // Phone verification token
        TTL_MAP.put(TokenType.VERIFY_OTP, Duration.ofMinutes(5));       // OTP verification token
        TTL_MAP.put(TokenType.RESET_PASSWORD, Duration.ofMinutes(15));  // Password reset token
    }

    /**
     * Returns the TTL duration for a given token type.
     * @param type The type of token
     * @return The configured TTL duration, defaults to 5 minutes if type is not found
     */
    public static Duration getTtl(TokenType type) {
        System.out.println("token type - " + type);
        return TTL_MAP.getOrDefault(type, Duration.ofMinutes(5));
    }
}