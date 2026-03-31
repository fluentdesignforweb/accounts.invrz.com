package app.invrz.accounts.userpreference.contracts;

import java.util.UUID;

public class ReactivateDeactivateAccountRequest {
    private UUID userId;

    // Getters and setters
    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }
}