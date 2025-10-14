package app.invrz.accounts.signup.contracts;

import java.time.LocalDateTime;
import java.util.List;

public class SignupRequest {

    private String userid;
    private String password;
    private String email;
    private String phone;
    private String name;

    private int age;
    private String profilePictureUrl;
    private boolean isPasswordless;

    private int usertype; // 0 - normal, 1 - admin, 2 - superadmin
    private boolean verified;
    private boolean activated;
    private String referralCode;

    private List<String> connectedAppIds;
    private LocalDateTime createdAt;
    private LocalDateTime lastLoginAt;

    public String getUserid() {
        return userid;
    }

    public void setUserid(String userid) {
        this.userid = userid;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public void setProfilePictureUrl(String profilePictureUrl) {
        this.profilePictureUrl = profilePictureUrl;
    }

    public boolean isPasswordless() {
        return isPasswordless;
    }

    public void setPasswordless(boolean passwordless) {
        isPasswordless = passwordless;
    }

    public int getUsertype() {
        return usertype;
    }

    public void setUsertype(int usertype) {
        this.usertype = usertype;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    public boolean isActivated() {
        return activated;
    }

    public void setActivated(boolean activated) {
        this.activated = activated;
    }

    public String getReferralCode() {
        return referralCode;
    }

    public void setReferralCode(String referralCode) {
        this.referralCode = referralCode;
    }

    public List<String> getConnectedAppIds() {
        return connectedAppIds;
    }

    public void setConnectedAppIds(List<String> connectedAppIds) {
        this.connectedAppIds = connectedAppIds;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getLastLoginAt() {
        return lastLoginAt;
    }

    public void setLastLoginAt(LocalDateTime lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
    }
}
