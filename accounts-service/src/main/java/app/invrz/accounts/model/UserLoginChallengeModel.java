package app.invrz.accounts.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

import app.invrz.accounts.enums.AuthMethod;

@Entity
@Table(name = "user_login_challenge")
public class UserLoginChallengeModel {

    @Id
    @GeneratedValue
    private UUID challengeId;

    private UUID userId;

    @Enumerated(EnumType.STRING)
    private AuthMethod method;

    private String otpHash;          // hashed OTP
    private String magicTokenHash;   // hashed token

    private boolean verified;

    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;

    private int otpAttempts;
    
    // Getters and Setters

    public UUID getChallengeId() {
        return challengeId;
    }

    public void setChallengeId(UUID challengeId) {
        this.challengeId = challengeId;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public AuthMethod getMethod() {
        return method;
    }

    public void setMethod(AuthMethod method) {
        this.method = method;
    }

    public String getOtpHash() {
        return otpHash;
    }

    public void setOtpHash(String otpHash) {
        this.otpHash = otpHash;
    }

    public String getMagicTokenHash() {
        return magicTokenHash;
    }

    public void setMagicTokenHash(String magicTokenHash) {
        this.magicTokenHash = magicTokenHash;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public int getOtpAttempts() {
        return otpAttempts;
    }

    public void setOtpAttempts(int otpAttempts) {
        this.otpAttempts = otpAttempts + 1;
    }
    
}
