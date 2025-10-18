package app.invrz.accounts.signup;

import app.invrz.accounts.model.UserModel;
import app.invrz.accounts.repository.UserRepository;
import app.invrz.accounts.signup.contracts.SignupRequest;
import app.invrz.accounts.signup.contracts.SignupResponse;
import app.invrz.accounts.signup.model.SignupResult;
import app.invrz.accounts.utils.MagicLinkSender;
import app.invrz.accounts.utils.Otpfier.Otpfier;
import app.invrz.accounts.utils.Otpfier.OtpfierObj;
import app.invrz.accounts.utils.Tokenizer.Tokenizer;
import app.invrz.accounts.utils.Tokenizer.TokenizerObj;
import jakarta.transaction.Transactional;

import java.security.SecureRandom;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class SignupService {
    
    private static final Random RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final MagicLinkSender magicLinkSender;
    private final Tokenizer tokenizer;
    private final Otpfier otpfier;
    private final PasswordEncoder passwordEncoder;

    public SignupService(UserRepository userRepository, MagicLinkSender magicLinkSender, Tokenizer tokenizer, Otpfier otpfier, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.magicLinkSender = magicLinkSender;
        this.tokenizer = tokenizer;
        this.otpfier = otpfier;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public SignupResponse signup(SignupRequest request) {
        String email = request.getEmail();

        UserStatus userStatus = getUserStatusByEmail(email);

        switch (userStatus) {
            case VERIFIED:
                // User already exists and is verified
                return buildMagicLinkResponse(false, email, "signup", "Email id is already registered. Please login or reset your password.");
            case UNVERIFIED:
                // Proceed to send new magic link
                return buildMagicLinkResponse(true, email, "signup", "Resent magic link. Please verify your email.");
            case NOT_FOUND:
                // Create user in DB
                createNewUser(request);
                return buildMagicLinkResponse(true, email, "signup", "Magic link sent. Please verify your email.");
            default:
                throw new SignupException("Unexpected user status.");
        }
    }

    private SignupResponse buildMagicLinkResponse(boolean isSuccess, String email, String purpose, String message) {
        SignupResult result = new SignupResult(isSuccess, true, email, purpose, 900); // 15 min

        if(isSuccess){
            TokenizerObj tokenData = new TokenizerObj(email, "email", purpose, System.currentTimeMillis());
            String token = tokenizer.generateToken(tokenData);
            String link = "https://yourdomain.com/verify-magic-link?token=" + token;

            // Build and send OTP for 2FA
            OtpfierObj otpData = new OtpfierObj(
                    email,
                    "verify_otp",
                    String.format("%06d", RANDOM.nextInt(1_000_000))
            );
            String otpString = otpfier.generateOtp(otpData);

            magicLinkSender.sendToEmail(email, link, otpString, purpose);
        }

        return new SignupResponse(result, message);
    }

    private UserStatus getUserStatusByEmail(String email) {
        Optional<UserModel> existingUser = userRepository.findByEmail(email);

        if (existingUser.isPresent()) {
            return existingUser.get().isVerified() ? UserStatus.VERIFIED : UserStatus.UNVERIFIED;
        } else {
            return UserStatus.NOT_FOUND;
        }
    }

    private void createNewUser(SignupRequest request) {
        UserModel newUser = new UserModel();
        newUser.setUserId(UUID.randomUUID());
        newUser.setEmail(request.getEmail());
        newUser.setPhone(request.getPhone());
        newUser.setName(request.getName());
        newUser.setUsertype(request.getUsertype());
        newUser.setPasswordless(true); // assuming always passwordless for now
        newUser.setVerified(false);
        newUser.setActivated(false);
        newUser.setReferralCode(request.getReferralCode());
        newUser.setCreatedAt(java.time.LocalDateTime.now());
        newUser.setPassword(passwordEncoder.encode(request.getPassword()));


        userRepository.save(newUser);
    }

    // Enum for user lookup result
    private enum UserStatus {
        VERIFIED,
        UNVERIFIED,
        NOT_FOUND
    }
}
