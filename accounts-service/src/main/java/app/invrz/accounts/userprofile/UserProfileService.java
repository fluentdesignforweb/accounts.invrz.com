package app.invrz.accounts.userprofile;

import app.invrz.accounts.model.UserModel;
import app.invrz.accounts.repository.UserRepository;
import app.invrz.accounts.userprofile.contracts.UserProfileRequest;
import app.invrz.accounts.userprofile.contracts.UserProfileResponse;
import app.invrz.accounts.userprofile.model.UserProfileResult;
import app.invrz.accounts.utils.Tokenizer.Tokenizer;
import app.invrz.accounts.utils.Tokenizer.TokenizerObj;
import app.invrz.accounts.utils.MagicLinkSender;
import app.invrz.accounts.utils.ValidationUtil;
import app.invrz.accounts.utils.Otpfier.Otpfier;
import app.invrz.accounts.utils.Otpfier.OtpfierObj;
import app.invrz.accounts.utils.Tokenizer.TokenType;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserProfileService {


    @Autowired
    private final UserRepository userRepository;
    private final Tokenizer tokenizer;
    private final Otpfier otpfier;
    private final MagicLinkSender magicLinkSender;
    private final PasswordEncoder passwordEncoder;
    private final ValidationUtil validationUtil;

    public UserProfileService(UserRepository userRepository, Tokenizer tokenizer, Otpfier otpfier, MagicLinkSender magicLinkSender, PasswordEncoder passwordEncoder, ValidationUtil validationUtil) {
        this.userRepository = userRepository;
        this.tokenizer = tokenizer;
        this.otpfier = otpfier;
        this.magicLinkSender = magicLinkSender;
        this.passwordEncoder = passwordEncoder;
        this.validationUtil = validationUtil;
    }

    /* ----------------------------------------------------------------
     * 🧩 Centralized user lookup helper
     * ---------------------------------------------------------------- */
    private Optional<UserModel> findUserByUsername(String username, UserProfileResponseWrapper wrapper) {
        if (username == null || username.trim().isEmpty()) {
            wrapper.response = new UserProfileResponse(
                    new UserProfileResult(false, null, null, 0, null, null, null, false, false, null, null, false),
                    "Username is required.");
            return Optional.empty();
        }

        Optional<UserModel> userOpt;
        if (validationUtil.isValidEmail(username)) {
            userOpt = userRepository.findByEmail(username);
        } else if (validationUtil.isValidPhone(username)) {
            userOpt = userRepository.findByPhone(username);
        } else {
            wrapper.response = new UserProfileResponse(
                    new UserProfileResult(false, username, null, 0, null, null, null, false, false, null, null, false),
                    "Invalid username format.");
            return Optional.empty();
        }

        if (userOpt.isEmpty()) {
            wrapper.response = new UserProfileResponse(
                    new UserProfileResult(false, username, null, 0, null, null, null, false, false, null, null, false),
                    "User not found.");
        }

        return userOpt;
    }

    private static class UserProfileResponseWrapper {
        UserProfileResponse response;
    }

    public UserProfileResponse getUserProfile(String username) {
        try {
            UserProfileResponseWrapper wrapper = new UserProfileResponseWrapper();
            Optional<UserModel> userOpt = findUserByUsername(username, wrapper);
            if (userOpt.isEmpty()) return wrapper.response;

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
            UserProfileResponseWrapper wrapper = new UserProfileResponseWrapper();
            Optional<UserModel> userOpt = findUserByUsername(username, wrapper);
            if (userOpt.isEmpty()) return wrapper.response;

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
        try{
        String username = request.getUsername();

        UserProfileResponseWrapper wrapper = new UserProfileResponseWrapper();
            Optional<UserModel> userOpt = findUserByUsername(username, wrapper);
            if (userOpt.isEmpty()) return wrapper.response;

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
        }catch (Exception ex) {
            return new UserProfileResponse(
                    new UserProfileResult(false, request.getUsername(), null, 0, null, null, null, false, false, null, null, false),
                    "Unexpected error while updating user data.");
        }
    }

    @Transactional
    public UserProfileResponse verifyPhoneNumber(UserProfileRequest request) {
        try{
            
        String username = request.getUsername();
        String newPhone = request.getPhoneNumber();

        UserProfileResponseWrapper wrapper = new UserProfileResponseWrapper();
        Optional<UserModel> userOpt = findUserByUsername(username, wrapper);
        if (userOpt.isEmpty()) return wrapper.response;

        if (newPhone == null || !validationUtil.isValidPhone(newPhone)) {
            return new UserProfileResponse(
                    new UserProfileResult(false, username, null, 0, null, null, null, false, false, null, null, false),
                    "Invalid phone number format.");
        }

        // Ensure phone not already verified by another user
        Optional<UserModel> existingPhoneUser = userRepository.findByPhone(newPhone);
        if (existingPhoneUser.isPresent() && existingPhoneUser.get().isPhoneVerified()) {
            return new UserProfileResponse(
                    new UserProfileResult(false, username, null, 0, null, null, null, false, false, null, null, false),
                    "Phone number already registered and verified with another account.");
        }

        // Get current user
        UserModel user = userOpt.get();
        user.setPhone(newPhone);
        user.setPhoneVerified(false);
        userRepository.save(user);

        // Generate magic token and OTP
        TokenizerObj tokenObj = new TokenizerObj(
                newPhone,
                TokenType.VERIFY_PHONE.toString() + "|" + user.getEmail(),
                TokenType.ULTRA_SHORT.toString(), // expires quickly
                System.currentTimeMillis(),
                user.getVersion()
        );

        OtpfierObj otpObj = new OtpfierObj(newPhone, TokenType.VERIFY_PHONE.toString(), null, "");
        String otp = otpfier.generateOtp(otpObj);
        String magicToken = tokenizer.generateToken(tokenObj);

        // Send both via SMS
        try {
            String message = String.format("Your verification code is %s. Verify using this link: https://app.invrz.com/verify-phone?token=%s", otp, magicToken);
            magicLinkSender.sendToPhone(newPhone, magicToken, otp, message);
        } catch (Exception e) {
            return new UserProfileResponse(
                    new UserProfileResult(false, username, null, 0, null, null, null, false, false, null, null, false),
                    "Failed to send verification SMS.");
        }

        UserProfileResult result = new UserProfileResult(
                true,
                username,
                user.getName(),
                user.getAge(),
                user.getProfilePictureUrl(),
                user.getPhone(),
                user.getEmail(),
                user.isVerified(),
                user.isPhoneVerified(),
                null,
                null,
                user.isPasswordless()
        );

        return new UserProfileResponse(result, "Verification OTP and magic link sent to new phone number.");
        }catch (Exception ex) {
            return new UserProfileResponse(
                    new UserProfileResult(false, request.getUsername(), null, 0, null, null, null, false, false, null, null, false),
                    "Unexpected error while verifying phone number.");
        }
    }

    @Transactional
    public UserProfileResponse setNewPassword(UserProfileRequest request) {
        try {
            String username = request.getUsername();
            String newPassword = request.getPassword();

            UserProfileResponseWrapper wrapper = new UserProfileResponseWrapper();
            Optional<UserModel> userOpt = findUserByUsername(username, wrapper);
            if (userOpt.isEmpty()) return wrapper.response;

            if (newPassword == null || newPassword.trim().length() < 8) {
                return new UserProfileResponse(
                        new UserProfileResult(false, username, null, 0, null, null, null, false, false, null, null, false),
                        "Password must be at least 8 characters long.");
            }

            UserModel user = userOpt.get();

            // Hash the new password using BCrypt
            String hashed = passwordEncoder.encode(request.getPassword());
            user.setPassword(hashed);

            // Increment version -> logout all existing sessions
            user.setVersion(user.getVersion() + 1);

            userRepository.save(user);

            UserProfileResult result = new UserProfileResult(
                    true,
                    username,
                    user.getName(),
                    user.getAge(),
                    user.getProfilePictureUrl(),
                    user.getPhone(),
                    user.getEmail(),
                    user.isVerified(),
                    user.isPhoneVerified(),
                    null,
                    null,
                    user.isPasswordless()
            );

            return new UserProfileResponse(result, "Password updated successfully.");

        } catch (Exception ex) {
            return new UserProfileResponse(
                    new UserProfileResult(false, request.getUsername(), null, 0, null, null, null, false, false, null, null, false),
                    "Unexpected error while updating password.");
        }
    }
}
