package app.invrz.accounts.utils.Tokenizer;

/**
 * Enum representing different types of tokens used in the authentication system.
 * Provides type-safe token type management and prevents string literal usage.
 */
public enum TokenType {
    AUTH_SHORT,      // Short-lived authentication token
    AUTH_LONG,       // Long-lived (remember me) authentication token
    PASSWORDLESS,    // Passwordless authentication token
    MAGIC_LINK;      // Email magic link token

    @Override
    public String toString() {
        return name().toLowerCase();
    }
}