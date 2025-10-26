package app.invrz.accounts.login.contracts;

public class LoginRequest {
    private String username;
    private String password;
    private String referer;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getReferer() { return referer; }
    public void setReferer(String referer) { this.referer = referer; }
}