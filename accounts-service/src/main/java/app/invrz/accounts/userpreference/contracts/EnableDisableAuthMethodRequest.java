package app.invrz.accounts.userpreference.contracts;

import java.util.UUID;

import app.invrz.accounts.enums.AuthMethod;

public class EnableDisableAuthMethodRequest {
    private UUID userId;
    private AuthMethod authMethod;

    // Getters and setters
    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public AuthMethod getAuthMethod() {
        return authMethod;
    }

    public void setAuthMethod(AuthMethod authMethod) {
        this.authMethod = authMethod;
    }
}