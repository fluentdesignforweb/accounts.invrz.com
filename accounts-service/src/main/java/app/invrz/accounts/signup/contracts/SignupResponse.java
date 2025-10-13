package app.invrz.accounts.signup.contracts;

import app.invrz.accounts.signup.model.SignupResult;

public class SignupResponse {
    private boolean success;
    private boolean twofa;
    private String email;
    private String purpose;
    private int expiresIn;
    private String message;

    public SignupResponse(SignupResult result, String message) {
        this.success = result.isSuccess();
        this.twofa = result.isTwofa();
        this.email = result.getEmail();
        this.purpose = result.getPurpose();
        this.expiresIn = result.getExpiresIn();
        this.message = message;
    }

    public boolean isSuccess() { return success; }
    public boolean isTwofa() { return twofa; }
    public String getEmail() { return email; }
    public String getPurpose() { return purpose; }
    public int getExpiresIn() { return expiresIn; }
    public String getMessage() { return message; }
}