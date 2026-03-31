package app.invrz.accounts.userpreference.contracts;

import java.util.UUID;

public class ResetPasswordRequest {
    private UUID userId;
    private String newPassword;

    // Getters and setters
    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
}