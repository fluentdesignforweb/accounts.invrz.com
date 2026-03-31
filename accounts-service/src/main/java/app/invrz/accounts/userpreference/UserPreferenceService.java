package app.invrz.accounts.userpreference;

import java.util.Optional;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.invrz.accounts.model.UserAuthModel;
import app.invrz.accounts.model.UserProfileModel;
import app.invrz.accounts.repository.UserAuthRepository;
import app.invrz.accounts.userpreference.contracts.UserPreferenceRequest;
import app.invrz.accounts.userpreference.contracts.UserPreferenceResponse;
import app.invrz.accounts.userpreference.contracts.UserPreferenceResult;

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

    /* ------------------------------
       👤 Fetch full profile for owner
       ------------------------------ */
    public UserPreferenceResponse getUserPreference(String username) {
            return findUserByUserame(username)
                .map(user -> buildProfileResponse(user, 2))
                .orElse(new UserPreferenceResponse(false, "User not found", null));
    }

    /* ------------------------------
       👀 Fetch limited visitor profile
       ------------------------------ */
    public UserPreferenceResponse getVisitorProfile(String username) {
            return findUserByUserame(username)
                .map(user -> buildProfileResponse(user, 1))
                .orElse(new UserPreferenceResponse(false, "User not found", null));
    }

    /* ------------------------------
       👀 Fetch minimal user profile for unauthenticated users
       ------------------------------ */
    public UserPreferenceResponse getLimitedProfile(String username) {
            return findUserByUserame(username)
                .map(user -> buildProfileResponse(user, 0))
                .orElse(new UserPreferenceResponse(false, "User not found", null));
    }

    private UserPreferenceResponse buildProfileResponse(UserAuthModel user, int viewLevel) {
        UserProfileModel profile = user.getProfile();
        UserPreferenceResult result = null;
        switch (viewLevel) {
            case 0: // minimal (public)
                result = new UserPreferenceResult(
                    user.getEmail(),
                    profile != null ? profile.getName() : null,
                    0,
                    profile != null ? profile.getProfilePictureUrl() : null,
                    null,
                    null,
                    user.isEmailVerified(),
                    false
                );
                break;
            case 1: // visitor
                result = new UserPreferenceResult(
                    user.getEmail(),
                    profile != null ? profile.getName() : null,
                    profile != null ? profile.getAge() : null,
                    profile != null ? profile.getProfilePictureUrl() : null,
                    null,
                    null,
                    user.isEmailVerified(),
                    user.isPhoneVerified()
                );
                break;
            case 2: // owner
                 result = new UserPreferenceResult(
                    user.getEmail(),
                    profile != null ? profile.getName() : null,
                    profile != null ? profile.getAge() : null,
                    profile != null ? profile.getProfilePictureUrl() : null,
                    user.getPhone(),
                    user.getEmail(),
                    user.isEmailVerified(),
                    user.isPhoneVerified()
                );
                break;
            default:
                break;
        }

        return new UserPreferenceResponse(true, "Profile retrieved", result);
    }

    /* ------------------------------
       ✏️ Update profile
       ------------------------------ */
    @Transactional
    public UserPreferenceResponse updateUserPreference(UserPreferenceRequest request) {
        return findUser(request.getUserId())
                .map(user -> {
                    UserProfileModel profile = user.getProfile();
                    if (profile == null) {
                        profile = new UserProfileModel();
                        user.setProfile(profile);
                    }

                    boolean updated = false;

                    if (request.getFullName() != null && !request.getFullName().equals(profile.getName())) {
                        profile.setName(request.getFullName());
                        updated = true;
                    }
                    if (request.getAge() != null && !request.getAge().equals(profile.getAge())) {
                        profile.setAge(request.getAge());
                        updated = true;
                    }
                    if (request.getProfilePictureUrl() != null &&
                            !request.getProfilePictureUrl().equals(profile.getProfilePictureUrl())) {
                        profile.setProfilePictureUrl(request.getProfilePictureUrl());
                        updated = true;
                    }
                    if (request.getPhoneNumber() != null &&
                            !request.getPhoneNumber().equals(user.getPhone())) {
                        user.setPhone(request.getPhoneNumber());
                        user.setPhoneVerified(false); // require re-verification
                        updated = true;
                    }
                    if (request.getPassword() != null && !request.getPassword().isBlank()) {
                        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
                        user.setTokenVersion(user.getTokenVersion() + 1);
                        updated = true;
                    }

                    if (updated) userAuthRepository.save(user);

                    return buildProfileResponse(user, 2);
                })
                .orElse(new UserPreferenceResponse(false, "User not found", null));
    }

    /* ------------------------------
       🔑 Update password only
       ------------------------------ */
    @Transactional
    public UserPreferenceResponse setNewPassword(UserPreferenceRequest request) {
        return findUser(request.getUserId())
                .map(user -> {
                    if (request.getPassword() == null || request.getPassword().length() < 8) {
                        return new UserPreferenceResponse(false, "Password must be at least 8 characters", null);
                    }
                    user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
                    user.setTokenVersion(user.getTokenVersion() + 1);
                    userAuthRepository.save(user);
                    return buildProfileResponse(user, 2);
                })
                .orElse(new UserPreferenceResponse(false, "User not found", null));
    }

    /* ------------------------------
       📱 Verify phone (minimal SSO compatible)
       ------------------------------ */
    @Transactional
    public UserPreferenceResponse verifyPhoneNumber(UserPreferenceRequest request) {
        return findUser(request.getUserId())
                .map(user -> {
                    if (request.getPhoneNumber() == null) {
                        return new UserPreferenceResponse(false, "Phone number required", null);
                    }
                    // Mark phone for verification
                    user.setPhone(request.getPhoneNumber());
                    user.setPhoneVerified(false);
                    userAuthRepository.save(user);

                    // In SSO, OTP/magic-link verification is now handled by AuthService
                    return buildProfileResponse(user, 2);
                })
                .orElse(new UserPreferenceResponse(false, "User not found", null));
    }
}