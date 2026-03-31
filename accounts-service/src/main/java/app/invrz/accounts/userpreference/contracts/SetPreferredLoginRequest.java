package app.invrz.accounts.userpreference.contracts;

import java.util.UUID;

public class SetPreferredLoginRequest {
    private UUID userId;
    private String username;
    private String preferredLoginType;

    // Getters and setters
    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPreferredLoginType() {
        return preferredLoginType;
    }

    public void setPreferredLoginType(String preferredLoginType) {
        this.preferredLoginType = preferredLoginType;
    }
}