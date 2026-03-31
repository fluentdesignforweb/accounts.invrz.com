package app.invrz.accounts.userpreference.contracts;

import java.util.UUID;

public class ChangeEmailRequest {
    private UUID userId;
    private String newEmail;

    // Getters and setters
    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getNewEmail() {
        return newEmail;
    }

    public void setNewEmail(String newEmail) {
        this.newEmail = newEmail;
    }
}