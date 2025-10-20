package app.invrz.accounts.userprofile;

import app.invrz.accounts.model.UserModel;
import app.invrz.accounts.repository.UserRepository;
import app.invrz.accounts.userprofile.contracts.UserProfileRequest;
import app.invrz.accounts.userprofile.contracts.UserProfileResponse;
import app.invrz.accounts.userprofile.model.UserProfileResult;
import app.invrz.accounts.utils.MagicLinkSender;
import app.invrz.accounts.utils.Otpfier.OtpVerificationResult;
import app.invrz.accounts.utils.Otpfier.Otpfier;
import app.invrz.accounts.utils.Otpfier.OtpfierObj;
import app.invrz.accounts.utils.Tokenizer.TokenVerificationResult;
import app.invrz.accounts.utils.Tokenizer.Tokenizer;
import app.invrz.accounts.utils.Tokenizer.TokenizerObj;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Optional;
import java.util.Random;
import java.util.regex.Pattern;

@Service
public class UserProfileService {
    
    private static final Random RANDOM = new SecureRandom();

    @Autowired
    private Otpfier otpfier;

    private final UserRepository userRepository;
    private final MagicLinkSender magicLinkSender;
    private final Tokenizer tokenizer;

    private static final Pattern EMAIL_REGEX = Pattern.compile("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$");
    private static final Pattern PHONE_REGEX = Pattern.compile("^\\d{10,}$");

    public UserProfileService(UserRepository userRepository, MagicLinkSender magicLinkSender, Tokenizer tokenizer) {
        this.userRepository = userRepository;
        this.magicLinkSender = magicLinkSender;
        this.tokenizer = tokenizer;
    }

    public UserProfileResponse getUserProfile(String request) {
        //stub
        return null;
    }

    public UserProfileResponse getVisitorProfile(String request) {
        //stub
        return null;
    }

    public UserProfileResponse updateUserProfile(UserProfileRequest request) {
        //stub
        return null;
    }

    public UserProfileResponse updatePassword(UserProfileRequest request) {
        //stub
        return null;
    }

    public UserProfileResponse updateEmailAddress(UserProfileRequest request) {
        //stub
        return null;
    }

    public UserProfileResponse updatePhoneNumber(UserProfileRequest request) {
        //stub
        return null;
    }

    private boolean isValidEmail(String input) {
        return EMAIL_REGEX.matcher(input).matches();
    }

    private boolean isValidPhone(String input) {
        return PHONE_REGEX.matcher(input).matches();
    }
}
