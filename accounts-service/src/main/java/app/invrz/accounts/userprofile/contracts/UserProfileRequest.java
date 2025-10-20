package app.invrz.accounts.userprofile.contracts;

public class UserProfileRequest {
    private String username;
    private String usertype;
    private String token;
    private String tokentype;
    private String otp;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }    

    public String getUsertype() { return usertype; }
    public void setUsertype(String usertype) { this.usertype = usertype; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getTokentype() { return tokentype; }
    public void setTokentype(String tokentype) { this.tokentype = tokentype; }

    public String getOtp() { return otp; }
    public void setOtp(String otp) { this.otp = otp; }
}