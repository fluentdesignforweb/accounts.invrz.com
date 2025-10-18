package app.invrz.accounts.utils.Otpfier;

public class OtpfierObj {
    private final String username;
    private final String usertype;
    private final String otp;

    public OtpfierObj(String username, String usertype, String otp) {
        this.username = username;
        this.usertype = usertype;
        this.otp = otp;
    }

    public String getUsername() { return username; }
    public String getUsertype() { return usertype; }
    public String getOtp() { return otp; }
}
