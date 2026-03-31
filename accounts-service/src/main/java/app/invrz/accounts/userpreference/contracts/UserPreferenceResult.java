package app.invrz.accounts.userpreference.contracts;

public class UserPreferenceResult {
    private String username;
    private String fullName;
    private Integer age;
    private String profilePictureUrl;
    private String phoneNumber;
    private String email;
    private Boolean verified;
    private Boolean phoneVerified;

    public UserPreferenceResult(String username, String fullName, Integer age, String profilePictureUrl,
                             String phoneNumber, String email, Boolean verified, Boolean phoneVerified) {
        this.username = username;
        this.fullName = fullName;
        this.age = age;
        this.profilePictureUrl = profilePictureUrl;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.verified = verified;
        this.phoneVerified = phoneVerified;
    }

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

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Boolean getVerified() {
        return verified;
    }

    public void setVerified(Boolean verified) {
        this.verified = verified;
    }

    public Boolean getPhoneVerified() {
        return phoneVerified;
    }

    public void setPhoneVerified(Boolean phoneVerified) {
        this.phoneVerified = phoneVerified;
    }
}
