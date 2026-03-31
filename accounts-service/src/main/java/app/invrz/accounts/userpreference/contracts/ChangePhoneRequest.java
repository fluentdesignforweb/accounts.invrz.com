package app.invrz.accounts.userpreference.contracts;

import java.util.UUID;

public class ChangePhoneRequest {
    private UUID userId;
    private String newPhone;

    // Getters and setters
    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getNewPhone() {
        return newPhone;
    }

    public void setNewPhone(String newPhone) {
        this.newPhone = newPhone;
    }
}