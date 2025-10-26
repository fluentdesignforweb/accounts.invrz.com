package app.invrz.accounts.utils.Otpfier;

public class OtpfierObj {
    private final String username;
    private final String usertype;
    private final String otp;
    private final String referer;

    public OtpfierObj(String username, String usertype, String otp, String referer) {
        this.username = username;
        this.usertype = usertype;
        this.otp = otp;
        this.referer = referer;
    }

    public String getUsername() { return username; }
    public String getUsertype() { return usertype; }
    public String getOtp() { return otp; }
    public String getReferer() { return referer; }
}
