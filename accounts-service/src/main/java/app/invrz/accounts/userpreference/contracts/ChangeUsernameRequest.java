package app.invrz.accounts.userpreference.contracts;

import java.util.UUID;

public class ChangeUsernameRequest {
    private UUID userId;
    private String newUsername;

    // Getters and setters
    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getNewUsername() {
        return newUsername;
    }

    public void setNewUsername(String newUsername) {
        this.newUsername = newUsername;
    }
}