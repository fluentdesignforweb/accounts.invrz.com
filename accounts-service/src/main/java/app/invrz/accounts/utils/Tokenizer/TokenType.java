package app.invrz.accounts.utils.Tokenizer;

/**
 * Enum representing different types of tokens used in the authentication system.
 * Provides type-safe token type management and prevents string literal usage.
 */
public enum TokenType {
    AUTH_SHORT,    // Short-lived authentication token (access token)
    AUTH_LONG,     // Long-lived authentication token (remember-me)
    SIGNUP,        // Short-lived signup verification token (email confirmation)
    LOGIN,         // Short-lived token used during multi-step login flows
    MAGIC_LINK,    // Short-lived passwordless magic-link token (email)
    ULTRA_SHORT,   // Extremely short-lived token (e.g., one-time OTP)
    SHORT,         // General short-lived token
    LONG,          // General long-lived token
    ULTRA_LONG,    // Very long-lived token (rarely expires)
    REFRESH,       // Refresh token used to obtain new access tokens (long-lived)
    PASSWORDLESS,  // Alias for magic-link / passwordless authentication
    VERIFY_PHONE,  // Token for phone verification
    VERIFY_OTP,    // Token for OTP verification
    RESET_PASSWORD;// Token for password reset

    @Override
    public String toString() {
        return name().toLowerCase();
    }
}