package app.invrz.accounts.userprofile.model;

public class UserProfileResult {
    private boolean success;
    private String username;
    private String name;
    private int age;
    private String profilePictureUrl;
    private String phoneNumber;
    private String email;
    private boolean verified;
    private boolean phoneVerified;
    private String createdAt;
    private String lastLoginAt;
    private boolean passwordless;

    // Constructor
    public UserProfileResult( boolean success, String username, String name, int age, String profilePictureUrl, String phoneNumber, String email, boolean verified, boolean phoneVerified, String createdAt, String lastLoginAt, boolean passwordless) {
        this.success = success;
        this.username = username;
        this.name = name;
        this.age = age;
        this.profilePictureUrl = profilePictureUrl;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.verified = verified;
        this.phoneVerified = phoneVerified;
        this.createdAt = createdAt;
        this.lastLoginAt = lastLoginAt;
        this.passwordless = passwordless;
    }

    // Getters only (assuming immutable after construction)

    public boolean isSuccess() {
        return success;
    }

    public String getUsername() {
        return username;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public boolean isVerified() {
        return verified;
    }

    public boolean isPhoneVerified() {
        return phoneVerified;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getLastLoginAt() {
        return lastLoginAt;
    }

    public boolean isPasswordless() {
        return passwordless;
    }
}
