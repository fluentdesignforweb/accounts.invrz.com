package app.invrz.accounts.userprofile.contracts;

import app.invrz.accounts.userprofile.model.UserProfileResult;

public class UserProfileResponse {
    private boolean success;
    private String username;

    // Publicly viewable fields
    private String name;
    private int age;
    private String profilePictureUrl;
    private String phoneNumber;
    private String email;
    private boolean verified;
    private boolean phoneVerified;

    // Owner-only fields
    private String createdAt;
    private String lastLoginAt;
    private boolean passwordless;

    // Status message
    private String message;

    public UserProfileResponse(UserProfileResult result, String message) {
        this.success = result.isSuccess();
        this.username = result.getUsername();
        this.name = result.getName();
        this.age = result.getAge();
        this.profilePictureUrl = result.getProfilePictureUrl();
        this.phoneNumber = result.getPhoneNumber();
        this.email = result.getEmail();
        this.verified = result.isVerified();
        this.phoneVerified = result.isPhoneVerified();
        this.createdAt = result.getCreatedAt();
        this.lastLoginAt = result.getLastLoginAt();
        this.passwordless = result.isPasswordless();
        this.message = message;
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

    public String getMessage() {
        return message;
    }
}
