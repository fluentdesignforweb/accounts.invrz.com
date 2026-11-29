package app.invrz.accounts.userpreference.contracts;

import java.util.UUID;

import app.invrz.accounts.enums.AuthMethod;

public class SetPreferredLoginRequest {
    private UUID userId;
    private String username;
    private AuthMethod preferredLoginType;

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

    public AuthMethod getPreferredLoginType() {
        return preferredLoginType;
    }

    public void setPreferredLoginType(AuthMethod preferredLoginType) {
        this.preferredLoginType = preferredLoginType;
    }
}