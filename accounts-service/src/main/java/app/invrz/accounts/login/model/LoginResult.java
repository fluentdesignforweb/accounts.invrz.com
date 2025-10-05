package app.invrz.accounts.login.model;

public class LoginResult {
    private boolean success;
    private boolean twofa;
    private String email;
    private String purpose;
    private int expiresIn;

    public LoginResult(boolean success, boolean twofa, String email, String purpose, int expiresIn) {
        this.success = success;
        this.twofa = twofa;
        this.email = email;
        this.purpose = purpose;
        this.expiresIn = expiresIn;
    }

    public boolean isSuccess() { return success; }
    public boolean isTwofa() { return twofa; }
    public String getEmail() { return email; }
    public String getPurpose() { return purpose; }
    public int getExpiresIn() { return expiresIn; }
}