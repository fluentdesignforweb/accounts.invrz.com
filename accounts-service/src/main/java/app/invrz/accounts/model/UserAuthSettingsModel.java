package app.invrz.accounts.model;

import jakarta.persistence.*;
import java.util.Set;
import java.util.UUID;

import app.invrz.accounts.enums.AuthMethod;

@Entity
@Table(name = "user_auth_setting")
public class UserAuthSettingsModel {

    @Id
    private UUID userId;

    @OneToOne
    @MapsId
    @JoinColumn(name = "user_id")
    private UserAuthModel user;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_enabled_auth_methods")
    @Enumerated(EnumType.STRING)
    private Set<AuthMethod> enabledMethods;

    @Enumerated(EnumType.STRING)
    private AuthMethod preferredMethod;

    private boolean twoFactorEnabled;
    
    // Getters and Setters

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public UserAuthModel getUser() {
        return user;
    }

    public void setUser(UserAuthModel user) {
        this.user = user;
    }

    public Set<AuthMethod> getEnabledMethods() {
        return enabledMethods;
    }

    public void setEnabledMethods(Set<AuthMethod> enabledMethods) {
        this.enabledMethods = enabledMethods;
    }

    public AuthMethod getPreferredMethod() {
        return preferredMethod;
    }

    public void setPreferredMethod(AuthMethod preferredMethod) {
        this.preferredMethod = preferredMethod;
    }

    public boolean isTwoFactorEnabled() {
        return twoFactorEnabled;
    }

    public void setTwoFactorEnabled(boolean twoFactorEnabled) {
        this.twoFactorEnabled = twoFactorEnabled;
    }

}
