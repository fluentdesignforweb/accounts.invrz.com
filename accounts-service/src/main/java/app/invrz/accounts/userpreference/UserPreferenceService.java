package app.invrz.accounts.userpreference;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import app.invrz.accounts.model.UserAuthModel;
import app.invrz.accounts.model.UserAuthSettingsModel;
import app.invrz.accounts.model.UserProfileModel;
import app.invrz.accounts.repository.UserAuthRepository;
import app.invrz.accounts.userpreference.contracts.ChangeEmailRequest;
import app.invrz.accounts.userpreference.contracts.ChangePhoneRequest;
import app.invrz.accounts.userpreference.contracts.ChangeUsernameRequest;
import app.invrz.accounts.userpreference.contracts.EnableDisable2FARequest;
import app.invrz.accounts.userpreference.contracts.EnableDisableAuthMethodRequest;
import app.invrz.accounts.userpreference.contracts.ReactivateDeactivateAccountRequest;
import app.invrz.accounts.userpreference.contracts.ResetPasswordRequest;
import app.invrz.accounts.userpreference.contracts.SetPreferredLoginRequest;
import app.invrz.accounts.userpreference.contracts.UpdateBasicInfoRequest;
import app.invrz.accounts.userpreference.contracts.UserPreferenceResponse;
import jakarta.transaction.Transactional;
import app.invrz.accounts.audit.Logger;
import app.invrz.accounts.enums.AuthMethod;

@Service
public class UserPreferenceService {

    private final UserAuthRepository userAuthRepository;
    private final PasswordEncoder passwordEncoder;

    public UserPreferenceService(UserAuthRepository userAuthRepository, PasswordEncoder passwordEncoder) {
        this.userAuthRepository = userAuthRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /* ------------------------------
       🧩 Helper: fetch user by user id
       ------------------------------ */
    private Optional<UserAuthModel> findUser(UUID userId) {
        if (userId == null) return Optional.empty();
        return userAuthRepository.findById(userId);
    }

    /* ------------------------------
       🧩 Helper: fetch user by user name
       ------------------------------ */
    private Optional<UserAuthModel> findUserByUserame(String username) {
        if (username == null) return Optional.empty();
        return userAuthRepository.findByUsernameOrEmailOrPhone(username, username, username);
    }
    
    //@Callback
    @Transactional
    public UserPreferenceResponse deactivateReactivateAccount(ReactivateDeactivateAccountRequest request) {
        UserAuthModel user = findUser(request.getUserId()).orElse(null);
        if (user == null) {
            return new UserPreferenceResponse(false, "User not found", 404);
        }

        user.setActive(!user.isActive());

        try {
            userAuthRepository.save(user);
            String status = user.isActive() ? "reactivated" : "deactivated";
            return new UserPreferenceResponse(true, "Account " + status + " successfully", 200);
        } catch (Exception e) {
            Logger.error("Error updating account status for userId: {} with error: {}", request.getUserId(), e.getMessage());
            return new UserPreferenceResponse(false, "An error occurred while updating the account status", 500);
        }
    }
    
    //@Callback
    @Transactional
    public UserPreferenceResponse resetPassword(ResetPasswordRequest request) {
        UserAuthModel user = findUser(request.getUserId()).orElse(null);
        if (user == null) {
            return new UserPreferenceResponse(false, "User not found", 404);
        }

        if (request.getNewPassword() == null || request.getNewPassword().isEmpty()) {
            return new UserPreferenceResponse(false, "New password is required", 400);
        }
        
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));

        try {
            userAuthRepository.save(user);
            return new UserPreferenceResponse(true, "Password reset successfully", 200);
        } catch (Exception e) {
            Logger.error("Error resetting password for userId: {} with error: {}", request.getUserId(), e.getMessage());
            return new UserPreferenceResponse(false, "An error occurred while resetting the password", 500);
        }
    }

    //@Callback
    @Transactional
    public UserPreferenceResponse changeEmail(ChangeEmailRequest request) {
        UserAuthModel user = findUser(request.getUserId()).orElse(null);
        if (user == null) {
            return new UserPreferenceResponse(false, "User not found", 404);
        }

        if (request.getNewEmail() == null || request.getNewEmail().isEmpty()) {
            return new UserPreferenceResponse(false, "New email is required", 400);
        }

        Optional<UserAuthModel> existingUser = findUserByUserame(request.getNewEmail());
        if (existingUser.isPresent() && !existingUser.get().getUserId().equals(request.getUserId())) {
            return new UserPreferenceResponse(false, "Email is already taken", 400);
        }

        user.setEmail(request.getNewEmail());

        try {
            userAuthRepository.save(user);
            return new UserPreferenceResponse(true, "Email updated successfully", 200);
        } catch (Exception e) {
            Logger.error("Error updating email for userId: {} with error: {}", request.getUserId(), e.getMessage());
            return new UserPreferenceResponse(false, "An error occurred while updating the email", 500);
        }
    }

    //@Callback
    @Transactional
    public UserPreferenceResponse changePhone(ChangePhoneRequest request) {
        UserAuthModel user = findUser(request.getUserId()).orElse(null);
        if (user == null) {
            return new UserPreferenceResponse(false, "User not found", 404);
        }

        if (request.getNewPhone() == null || request.getNewPhone().isEmpty()) {
            return new UserPreferenceResponse(false, "New phone number is required", 400);
        }

        Optional<UserAuthModel> existingUser = findUserByUserame(request.getNewPhone());
        if (existingUser.isPresent() && !existingUser.get().getUserId().equals(request.getUserId())) {
            return new UserPreferenceResponse(false, "Phone number is already taken", 400);
        }

        user.setPhone(request.getNewPhone());

        try {
            userAuthRepository.save(user);
            return new UserPreferenceResponse(true, "Phone number updated successfully", 200);
        } catch (Exception e) {
            Logger.error("Error updating phone number for userId: {} with error: {}", request.getUserId(), e.getMessage());
            return new UserPreferenceResponse(false, "An error occurred while updating the phone number", 500);
        }
    }

    //@Callback
    @Transactional
    public UserPreferenceResponse changeUsername(ChangeUsernameRequest request) {
        UserAuthModel user = findUser(request.getUserId()).orElse(null);
        if (user == null) {
            return new UserPreferenceResponse(false, "User not found", 404);
        }

        if (request.getNewUsername() == null || request.getNewUsername().isEmpty()) {
            return new UserPreferenceResponse(false, "New username is required", 400);
        }

        Optional<UserAuthModel> existingUser = findUserByUserame(request.getNewUsername());
        if (existingUser.isPresent() && !existingUser.get().getUserId().equals(request.getUserId())) {
            return new UserPreferenceResponse(false, "Username is already taken", 400);
        }

        user.setUsername(request.getNewUsername());

        try {
            userAuthRepository.save(user);
            return new UserPreferenceResponse(true, "Username updated successfully", 200);
        } catch (Exception e) {
            Logger.error("Error updating username for userId: {} with error: {}", request.getUserId(), e.getMessage());
            return new UserPreferenceResponse(false, "An error occurred while updating the username", 500);
        }
    }

    @Transactional
    public UserPreferenceResponse enableDisableAuthMethod(EnableDisableAuthMethodRequest request) {
        UserAuthModel user = findUser(request.getUserId()).orElse(null);
        if (user == null) {
            return new UserPreferenceResponse(false, "User not found", 404);
        }

        if(request.getAuthMethod() == null || Set.of(AuthMethod.values()).contains(request.getAuthMethod()) == false) {
            return new UserPreferenceResponse(false, "Authentication method is not valid", 400);
        }

        UserAuthSettingsModel settings = user.getAuthSettings();
        if (settings == null) {
            settings = new UserAuthSettingsModel();
            settings.setUser(user);
        }

        if (settings.getEnabledMethods().contains(request.getAuthMethod())) {
            settings.getEnabledMethods().remove(request.getAuthMethod());
        }

        settings.getEnabledMethods().add(request.getAuthMethod());

        try {
            userAuthRepository.save(user);
            return new UserPreferenceResponse(true, "Authentication method updated successfully", 200);
        } catch (Exception e) {
            Logger.error("Error updating authentication method for userId: {} with error: {}", request.getUserId(), e.getMessage());
            return new UserPreferenceResponse(false, "An error occurred while updating the authentication method", 500);
        }
    }

    @Transactional
    public UserPreferenceResponse enableDisable2FA(EnableDisable2FARequest request) {
        UserAuthModel user = findUser(request.getUserId()).orElse(null);
        if (user == null) {
            return new UserPreferenceResponse(false, "User not found", 404);
        }

        UserAuthSettingsModel settings = user.getAuthSettings();
        if (settings == null) {
            settings = new UserAuthSettingsModel();
            settings.setUser(user);
        }

        settings.setTwoFactorEnabled(request.isEnable2FA());

        try {
            userAuthRepository.save(user);
            return new UserPreferenceResponse(true, "2FA status updated successfully", 200);
        } catch (Exception e) {
            Logger.error("Error updating 2FA status for userId: {} with error: {}", request.getUserId(), e.getMessage());
            return new UserPreferenceResponse(false, "An error occurred while updating the 2FA status", 500);
        }
    }

    @Transactional
    public UserPreferenceResponse setPreferredLogin(SetPreferredLoginRequest request) {
        UserAuthModel user = findUser(request.getUserId()).orElse(null);
        if (user == null) {
            return new UserPreferenceResponse(false, "User not found", 404);
        }

        if(request.getPreferredLoginType() == null || Set.of(AuthMethod.values()).contains(request.getPreferredLoginType()) == false) {
            return new UserPreferenceResponse(false, "Authentication method is not valid", 400);
        }

        UserAuthSettingsModel settings = user.getAuthSettings();
        if (settings == null) {
            settings = new UserAuthSettingsModel();
            settings.setUser(user);
        }

        if (!settings.getEnabledMethods().contains(request.getPreferredLoginType())) {
            return new UserPreferenceResponse(false, "Preferred authentication method is not enabled", 400);
        }

        settings.setPreferredMethod(request.getPreferredLoginType());

        try {
            userAuthRepository.save(user);
            return new UserPreferenceResponse(true, "Preferred login method updated successfully", 200);
        } catch (Exception e) {
            Logger.error("Error updating preferred login method for userId: {} with error: {}", request.getUserId(), e.getMessage());
            return new UserPreferenceResponse(false, "An error occurred while updating the preferred login method", 500);
        }
    }

    @Transactional
    public UserPreferenceResponse updateBasicInfo(UpdateBasicInfoRequest request) {
        UserAuthModel user = findUser(request.getUserId()).orElse(null);
        if (user == null) {
            return new UserPreferenceResponse(false, "User not found", 404);
        }

        UserProfileModel profile = user.getProfile();
        if (profile == null) {
            profile = new UserProfileModel();
            profile.setUser(user);
        }

        if (request.getName() != null && !request.getName().isEmpty()) {
            profile.setName(request.getName());
        }
        if (request.getAge() > 13 && request.getAge() < 120) {
            profile.setAge(request.getAge());
        }
        if (request.getPhoto() != null && !request.getPhoto().isEmpty()) {
            profile.setProfilePictureUrl(request.getPhoto());
        }

        try {
            userAuthRepository.save(user);
            return new UserPreferenceResponse(true, "Basic information updated successfully", 200);
        } catch (Exception e) {
            Logger.error("Error updating user profile for userId: {} with error: {}", request.getUserId(), e.getMessage());
            return new UserPreferenceResponse(false, "An error occurred while updating the profile", 500);
        }
    }
}
