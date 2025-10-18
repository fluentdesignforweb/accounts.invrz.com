package app.invrz.accounts.utils.Tokenizer;

public class TokenVerificationResult {
    private boolean success;
    private String username;
    private String type;      // tokentype
    private String token;     // the outgoing token (new or same)
    private int expiresIn;    // seconds until expiry
    private String message;

    public TokenVerificationResult(boolean success, String username, String type, String token, int expiresIn, String message) {
        this.success = success;
        this.username = username;
        this.type = type;
        this.token = token;
        this.expiresIn = expiresIn;
        this.message = message;
    }

    public boolean isSuccess() { return success; }
    public String getUsername() { return username; }
    public String getType() { return type; }
    public String getToken() { return token; }
    public int getExpiresIn() { return expiresIn; }
    public String getMessage() { return message; }
}
