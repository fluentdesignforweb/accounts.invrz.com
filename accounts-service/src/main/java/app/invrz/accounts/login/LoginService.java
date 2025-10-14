package app.invrz.accounts.login;

import app.invrz.accounts.login.contracts.LoginRequest;
import app.invrz.accounts.login.contracts.LoginResponse;
import app.invrz.accounts.login.model.LoginResult;
import app.invrz.accounts.model.UserModel;
import app.invrz.accounts.repository.UserRepository;
import app.invrz.accounts.utils.MagicLinkSender;
import app.invrz.accounts.utils.Tokenizer;
import app.invrz.accounts.utils.TokenizerObj;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class LoginService {

    private final UserRepository userRepository;
    private final Tokenizer tokenizer;
    private final MagicLinkSender magicLinkSender;
    private final PasswordEncoder passwordEncoder;

    private static final Pattern PHONE_PATTERN = Pattern.compile("\\d{10,}");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$");

    public LoginService(UserRepository userRepository, Tokenizer tokenizer, MagicLinkSender magicLinkSender, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.tokenizer = tokenizer;
        this.magicLinkSender = magicLinkSender;
        this.passwordEncoder = passwordEncoder;
    }

    public LoginResponse login(LoginRequest request) {
        String username = request.getUsername();
        String password = request.getPassword();

        boolean isPhone = isPhone(username);
        boolean isEmail = isEmail(username);

        if (!isPhone && !isEmail) {
            throw new LoginException("Invalid username format. Use a valid email or phone number.");
        }

        Optional<UserModel> userOpt = isPhone
                ? userRepository.findByPhone(username)
                : userRepository.findByEmail(username);

        if (userOpt.isEmpty()) {
            throw new LoginException("User not found with provided credentials.");
        }

        UserModel user = userOpt.get();

        if (!user.isVerified()) {
            throw new LoginException("Account not verified. Please check your email for verification.");
        }

        if (user.getPassword() == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new LoginException("Invalid password.");
        }

        // Build and send magic link for 2FA
        TokenizerObj tokenData = new TokenizerObj(
                username,
                isPhone ? "phone" : "email",
                "login",
                System.currentTimeMillis()
        );

        String token = tokenizer.generateToken(tokenData);
        String link = "https://yourdomain.com/verify-magic-link?token=" + token;

        if (isPhone) {
            magicLinkSender.sendToPhone(username, link, "login");
        } else {
            magicLinkSender.sendToEmail(username, link, "login");
        }

        LoginResult result = new LoginResult(true, true, username, "login", 900); // 15 min
        return new LoginResponse(result, "Magic link sent for login verification.");
    }

    private boolean isPhone(String input) {
        return PHONE_PATTERN.matcher(input).matches();
    }

    private boolean isEmail(String input) {
        return EMAIL_PATTERN.matcher(input).matches();
    }
}
