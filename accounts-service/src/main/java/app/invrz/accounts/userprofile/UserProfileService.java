package app.invrz.accounts.userprofile;

import java.util.Optional;

import org.springframework.stereotype.Service;

import app.invrz.accounts.model.UserAuthModel;
import app.invrz.accounts.model.UserProfileModel;
import app.invrz.accounts.repository.UserAuthRepository;
import app.invrz.accounts.userprofile.contracts.UserProfileResponse;
import app.invrz.accounts.userprofile.contracts.UserProfileResult;

@Service
public class UserProfileService {

    private final UserAuthRepository userAuthRepository;

    public UserProfileService(UserAuthRepository userAuthRepository) {
        this.userAuthRepository = userAuthRepository;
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
    public UserProfileResponse getUserProfile(String username) {
            return findUserByUserame(username)
                .map(user -> buildProfileResponse(user, 2))
                .orElse(new UserProfileResponse(false, "User not found", null, -1));
    }

    /* ------------------------------
       👀 Fetch limited visitor profile
       ------------------------------ */
    public UserProfileResponse getVisitorProfile(String username) {
            return findUserByUserame(username)
                .map(user -> buildProfileResponse(user, 1))
                .orElse(new UserProfileResponse(false, "User not found", null, -1));
    }

    /* ------------------------------
       👀 Fetch minimal user profile for unauthenticated users
       ------------------------------ */
    public UserProfileResponse getLimitedProfile(String username) {
            return findUserByUserame(username)
                .map(user -> buildProfileResponse(user, 0))
                .orElse(new UserProfileResponse(false, "User not found", null, -1));
    }

    private UserProfileResponse buildProfileResponse(UserAuthModel user, int viewLevel) {
        UserProfileModel profile = user.getProfile();
        UserProfileResult result = null;
        switch (viewLevel) {
            case 0: // minimal (public)
                result = new UserProfileResult(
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
                result = new UserProfileResult(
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
                 result = new UserProfileResult(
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

        return new UserProfileResponse(true, "Profile retrieved", result, viewLevel);
    }
}
