package app.invrz.accounts.userpreference.contracts;

import java.util.UUID;

public class UserPreferenceRequest {
    private String username;      // username or email or phone as identifier
    private String fullName;
    private Integer age;
    private String profilePictureUrl;
    private Boolean passwordless;
    private String phoneNumber;
    private String password;
    private UUID userId; // from token, not client input

    // Getters and Setters
    
    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }
    public String getFullName() {
        return fullName;
    }
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    public Integer getAge() {
        return age;
    }
    public void setAge(Integer age) {
        this.age = age;
    }
    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }
    public void setProfilePictureUrl(String profilePictureUrl) {
        this.profilePictureUrl = profilePictureUrl;
    }
    public Boolean getPasswordless() {
        return passwordless;
    }
    public void setPasswordless(Boolean passwordless) {
        this.passwordless = passwordless;
    }
    public String getPhoneNumber() {
        return phoneNumber;
    }
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }
    public UUID getUserId() {
        return userId;
    }
    public void setUserId(UUID userId) {
        this.userId = userId;
    }
}