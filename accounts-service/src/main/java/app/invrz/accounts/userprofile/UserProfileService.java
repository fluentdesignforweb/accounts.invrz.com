package app.invrz.accounts.userprofile;

import app.invrz.accounts.model.UserModel;
import app.invrz.accounts.repository.UserRepository;
import app.invrz.accounts.userprofile.contracts.UserProfileRequest;
import app.invrz.accounts.userprofile.contracts.UserProfileResponse;
import app.invrz.accounts.userprofile.model.UserProfileResult;

import java.util.Optional;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserProfileService {

    @Autowired

    private final UserRepository userRepository;

    private static final Pattern EMAIL_REGEX = Pattern.compile("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$");
    private static final Pattern PHONE_REGEX = Pattern.compile("^\\d{10,}$");

    public UserProfileService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserProfileResponse getUserProfile(String username) {
        try {
            if (username == null || username.trim().isEmpty()) {
                return new UserProfileResponse(
                        new UserProfileResult(false, null, null, 0, null, null, null, false, false, null, null, false),
                        "Username is required.");
            }

            Optional<UserModel> userOpt;

            if (isValidEmail(username)) {
                userOpt = userRepository.findByEmail(username);
            } else if (isValidPhone(username)) {
                userOpt = userRepository.findByPhone(username);
            } else {
                return new UserProfileResponse(
                        new UserProfileResult(false, username, null, 0, null, null, null, false, false, null, null,
                                false),
                        "Invalid username.");
            }

            if (userOpt.isEmpty()) {
                return new UserProfileResponse(
                        new UserProfileResult(false, username, null, 0, null, null, null, false, false, null, null,
                                false),
                        "User not found.");
            }

            UserModel user = userOpt.get();

            System.out.println("User data inside getUserProfile - " + user.toString());
            UserProfileResult result = new UserProfileResult(
                    true,
                    user.getEmail(), // use email as username
                    user.getName(),
                    user.getAge(),
                    user.getProfilePictureUrl(),
                    user.getPhone(),
                    user.getEmail(),
                    user.isVerified(),
                    user.isPhoneVerified(),
                    user.getCreatedAt().toString(),
                    user.getLastLoginAt().toString(),
                    user.isPasswordless());
            System.out.println("User data inside getUserProfile - " + result);

            return new UserProfileResponse(result, "User profile fetched successfully.");

        } catch (Exception ex) {
            System.out.println("Inside getUserProfile exception - " + ex.getMessage() + ex.getStackTrace());
            return new UserProfileResponse(
                    new UserProfileResult(false, username, null, 0, null, null, null, false, false, null, null, false),
                    "Unexpected error while fetching user profile.");
        }
    }

    public UserProfileResponse getVisitorProfile(String username) {
        try {
            if (username == null || username.trim().isEmpty()) {
                return new UserProfileResponse(
                        new UserProfileResult(false, null, null, 0, null, null, null, false, false, null, null, false),
                        "Username is required.");
            }

            Optional<UserModel> userOpt;

            if (isValidEmail(username)) {
                userOpt = userRepository.findByEmail(username);
            } else if (isValidPhone(username)) {
                userOpt = userRepository.findByPhone(username);
            } else {
                return new UserProfileResponse(
                        new UserProfileResult(false, username, null, 0, null, null, null, false, false, null, null,
                                false),
                        "Invalid username.");
            }

            if (userOpt.isEmpty()) {
                return new UserProfileResponse(
                        new UserProfileResult(false, username, null, 0, null, null, null, false, false, null, null,
                                false),
                        "User not found.");
            }

            UserModel user = userOpt.get();

            UserProfileResult result = new UserProfileResult(
                    true,
                    username, // use email as username
                    user.getName(),
                    user.getAge(),
                    user.getProfilePictureUrl(),
                    user.getPhone(),
                    user.getEmail(),
                    user.isVerified(),
                    user.isPhoneVerified(),
                    null,
                    null,
                    false);

            return new UserProfileResponse(result, "User profile fetched successfully.");

        } catch (Exception ex) {
            return new UserProfileResponse(
                    new UserProfileResult(false, username, null, 0, null, null, null, false, false, null, null, false),
                    "Unexpected error while fetching user profile.");
        }
    }

    public UserProfileResponse getLimitedProfile(String username) {
        try {
            Optional<UserModel> userOpt = userRepository.findByEmail(username);

            if (userOpt.isEmpty()) {
                return new UserProfileResponse(
                        new UserProfileResult(false, username, null, 0, null, null, null, false, false, null, null,
                                false),
                        "User not found.");
            }

            UserModel user = userOpt.get();

            // Return only limited info for unauthorized users
            UserProfileResult result = new UserProfileResult(
                    true,
                    user.getEmail(), // You can display the email, but hide sensitive details
                    user.getName(), // Name is okay to show
                    0, // Don't show age
                    user.getProfilePictureUrl(), // Show profile picture if available
                    null, // No phone number
                    null, // No full email (or hidden)
                    false, // Don't show verification status
                    false, // Don't show phone verification
                    null, // Don't show createdAt or lastLoginAt
                    null, // Don't show full details
                    false // Don't show passwordless info
            );

            return new UserProfileResponse(result, "Limited profile view. Sign up to see full profile.");
        } catch (Exception ex) {
            return new UserProfileResponse(
                    new UserProfileResult(false, username, null, 0, null, null, null, false, false, null, null, false),
                    "Unexpected error while fetching user profile.");
        }
    }

    @Transactional
    public UserProfileResponse updateUserProfile(UserProfileRequest request) {
        String username = request.getUsername();

        if (username == null || username.trim().isEmpty()) {
            return new UserProfileResponse(
                    new UserProfileResult(false, username, null, 0, null, null, null, false, false, null, null, false),
                    "Username is required for profile update.");
        }

        Optional<UserModel> userOpt;
        if (isValidEmail(username)) {
            userOpt = userRepository.findByEmail(username);
        } else if (isValidPhone(username)) {
            userOpt = userRepository.findByPhone(username);
        } else {
            return new UserProfileResponse(
                    new UserProfileResult(false, username, null, 0, null, null, null, false, false, null, null, false),
                    "Invalid username format. Must be a valid email or phone number.");
        }

        if (userOpt.isEmpty()) {
            return new UserProfileResponse(
                    new UserProfileResult(false, username, null, 0, null, null, null, false, false, null, null, false),
                    "User not found.");
        }

        UserModel user = userOpt.get();
        boolean updated = false;

        if (request.getName() != null && !request.getName().equals(user.getName())) {
            user.setName(request.getName());
            updated = true;
        }

        if (request.getAge() != user.getAge()) {
            user.setAge(request.getAge());
            updated = true;
        }

        if (request.getProfilePictureUrl() != null &&
                !request.getProfilePictureUrl().equals(user.getProfilePictureUrl())) {
            user.setProfilePictureUrl(request.getProfilePictureUrl());
            updated = true;
        }

        if (request.isPasswordless() != user.isPasswordless()) {
            user.setPasswordless(request.isPasswordless());
            updated = true;
        }

        if (request.getPhoneNumber() != null &&
                !request.getPhoneNumber().equals(user.getPhone())) {
            user.setPhone(request.getPhoneNumber());
            user.setPhoneVerified(false); // require re-verification
            updated = true;
        }

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            String hashed = BCrypt.hashpw(request.getPassword(), BCrypt.gensalt());
            user.setPassword(hashed);
            updated = true;
        }

        if (updated) {
            userRepository.save(user);
        }

        // Rebuild full user profile view (owner’s view)
        return getUserProfile(username);
    }

    private boolean isValidEmail(String input) {
        return EMAIL_REGEX.matcher(input).matches();
    }

    private boolean isValidPhone(String input) {
        return PHONE_REGEX.matcher(input).matches();
    }
}
