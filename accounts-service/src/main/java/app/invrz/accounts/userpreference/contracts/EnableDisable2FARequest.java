package app.invrz.accounts.userpreference.contracts;

import java.util.UUID;

public class EnableDisable2FARequest {
    private UUID userId;
    private boolean enable2FA;

    // Getters and setters
    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public boolean isEnable2FA() {
        return enable2FA;
    }

    public void setEnable2FA(boolean enable2FA) {
        this.enable2FA = enable2FA;
    }
}