package app.invrz.accounts.userprofile.model;

public class UserProfileResult {
    private boolean success;
    private String username;
    private String message;
    private String type;
    private String token;
    private int expiresIn;

    public UserProfileResult(boolean success, String username, String message, String type, String token, int expiresIn) {
        this.success = success;
        this.username = username;
        this.message = message;
        this.type = type;
        this.token = token;
        this.expiresIn = expiresIn;
    }

    public boolean isSuccess() { return success; }
    public String getUsername() { return username; }
    public String getMessage() { return message; }
    public String getType() { return type; }
    public String getToken() { return token; }
    public int getExpiresIn() { return expiresIn; }
}