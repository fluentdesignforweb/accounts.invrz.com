package app.invrz.accounts.userprofile.contracts;

import app.invrz.accounts.userprofile.model.UserProfileResult;

public class UserProfileResponse {
    private boolean success;
    private String username;
    private String message;
    private String type;
    private String token;
    private int expiresIn;

    public UserProfileResponse(UserProfileResult result, String message) {
        this.success = result.isSuccess();
        this.username = result.getUsername();
        this.message = message;
        this.type = result.getType();
        this.token = result.getToken();
        this.expiresIn = result.getExpiresIn();
    }

    public boolean isSuccess() { return success; }
    public String getUsername() { return username; }
    public String getMessage() { return message; }
    public String getType() { return type; }
    public String getToken() { return token; }
    public int getExpiresIn() { return expiresIn; }
}