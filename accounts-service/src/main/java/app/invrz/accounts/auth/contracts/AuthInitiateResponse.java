package app.invrz.accounts.auth.contracts;

import java.util.Set;

import app.invrz.accounts.enums.AuthMethod;

public class AuthInitiateResponse {

    private boolean success;

    private String challengeId;

    private Set<AuthMethod> availableMethods;

    private AuthMethod selectedMethod;

    private int expiresIn;

    private String message;

    public AuthInitiateResponse(
        boolean success,
        String challengeId,
        Set<AuthMethod> availableMethods,
        AuthMethod selectedMethod,
        int expiresIn,
        String message
    ) {
        this.success = success;
        this.challengeId = challengeId;
        this.availableMethods = availableMethods;
        this.selectedMethod = selectedMethod;
        this.expiresIn = expiresIn;
        this.message = message;
    }

    // Getters and Setters

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getChallengeId() {
        return challengeId;
    }

    public void setChallengeId(String challengeId) {
        this.challengeId = challengeId;
    }

    public Set<AuthMethod> getAvailableMethods() {
        return availableMethods;
    }

    public void setAvailableMethods(Set<AuthMethod> availableMethods) {
        this.availableMethods = availableMethods;
    }

    public AuthMethod getSelectedMethod() {
        return selectedMethod;
    }

    public void setSelectedMethod(AuthMethod selectedMethod) {
        this.selectedMethod = selectedMethod;
    }

    public int getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(int expiresIn) {
        this.expiresIn = expiresIn;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

}
