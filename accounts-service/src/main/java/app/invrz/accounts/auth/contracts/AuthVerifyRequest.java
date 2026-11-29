package app.invrz.accounts.auth.contracts;

public class AuthVerifyRequest {

    private String challengeId;

    private String password;
    private String otp;
    private String magicToken;

    // Getters and Setters

    public String getChallengeId() { return challengeId; }
    public void setChallengeId(String challengeId) { this.challengeId = challengeId; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getOtp() { return otp; }
    public void setOtp(String otp) { this.otp = otp; }

    public String getMagicToken() { return magicToken; }
    public void setMagicToken(String magicToken) { this.magicToken = magicToken; }
}
