package app.invrz.accounts.userprofile.contracts;

public class UserProfileRequest {
    private String username;
    private String name;
    private int age;
    private boolean passwordless;
    private String profilePictureUrl;
    private String password;
    private String phoneNumber;

    // Getters and Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public boolean isPasswordless() { return passwordless; }
    public void setPasswordless(boolean passwordless) { this.passwordless = passwordless; }

    public String getProfilePictureUrl() { return profilePictureUrl; }
    public void setProfilePictureUrl(String profilePictureUrl) { this.profilePictureUrl = profilePictureUrl; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
}
