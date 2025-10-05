package app.invrz.accounts.login.contracts;

import app.invrz.accounts.login.model.LoginResult;

public class LoginResponse {
    private boolean success;
    private boolean twofa;
    private String email;
    private String purpose;
    private int expiresIn;
    private String message;

    public LoginResponse(LoginResult result, String message) {
        this.success = result.isSuccess();
        this.twofa = result.isTwofa();
        this.email = result.getEmail();
        this.purpose = result.getPurpose();
        this.expiresIn = result.getExpiresIn();
        this.message = message;
    }

    // Getters only
}