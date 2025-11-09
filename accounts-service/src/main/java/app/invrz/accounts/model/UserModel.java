package app.invrz.accounts.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "users", uniqueConstraints = @UniqueConstraint(columnNames = { "email" }))
public class UserModel {

    @Id
    @GeneratedValue
    private UUID userId;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(unique = true)
    private String phone;

    private String password;
    private String name;
    private Integer age;

    @Column(name = "profile_picture_url", columnDefinition = "TEXT")
    private String profilePictureUrl;
    private boolean isPasswordless;
    private int usertype;

    @Version
    private int version;

    private boolean verified;
    private boolean activated;
    private boolean phoneVerified;

    private String referralCode;

    @ElementCollection
    private Set<String> connectedAppIds;

    private LocalDateTime createdAt;
    private LocalDateTime lastLoginAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        lastLoginAt = LocalDateTime.now();
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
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

    public boolean isPhoneVerified() {
        return phoneVerified;
    }

    public void setPhoneVerified(boolean phoneVerified) {
        this.phoneVerified = phoneVerified;
    }

    public String getReferralCode() {
        return referralCode;
    }

    public void setReferralCode(String referralCode) {
        this.referralCode = referralCode;
    }

    public Set<String> getConnectedAppIds() {
        return connectedAppIds;
    }

    public void setConnectedAppIds(Set<String> connectedAppIds) {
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

    @Override
    public String toString() {
        return new StringBuilder("UserModel{")
                .append("userId=").append(userId)
                .append(", email='").append(email).append('\'')
                .append(", phone='").append(phone).append('\'')
                .append(", name='").append(name).append('\'')
                .append(", age=").append(age)
                .append(", profilePictureUrl='").append(profilePictureUrl).append('\'')
                .append(", isPasswordless=").append(isPasswordless)
                .append(", usertype=").append(usertype)
                .append(", version=").append(version)
                .append(", verified=").append(verified)
                .append(", activated=").append(activated)
                .append(", phoneVerified=").append(phoneVerified)
                .append(", referralCode='").append(referralCode).append('\'')
                .append(", connectedAppIds=").append(connectedAppIds)
                .append(", createdAt=").append(createdAt)
                .append(", lastLoginAt=").append(lastLoginAt)
                .append('}')
                .toString();
    }

}
