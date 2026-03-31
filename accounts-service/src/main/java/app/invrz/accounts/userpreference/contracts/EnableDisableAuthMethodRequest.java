package app.invrz.accounts.userpreference.contracts;

import java.util.UUID;

public class EnableDisableAuthMethodRequest {
    private UUID userId;
    private String authMethod;

    // Getters and setters
    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getAuthMethod() {
        return authMethod;
    }

    public void setAuthMethod(String authMethod) {
        this.authMethod = authMethod;
    }
}