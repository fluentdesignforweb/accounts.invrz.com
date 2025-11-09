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
        TTL_MAP.put(TokenType.AUTH_SHORT, Duration.ofMinutes(15));
        TTL_MAP.put(TokenType.AUTH_LONG, Duration.ofDays(28));
        TTL_MAP.put(TokenType.PASSWORDLESS, Duration.ofMinutes(10));
        TTL_MAP.put(TokenType.MAGIC_LINK, Duration.ofMinutes(5));
    }

    /**
     * Returns the TTL duration for a given token type.
     * @param type The type of token
     * @return The configured TTL duration, defaults to 5 minutes if type is not found
     */
    public static Duration getTtl(TokenType type) {
        return TTL_MAP.getOrDefault(type, Duration.ofMinutes(5));
    }
}