package app.invrz.accounts.login;

import app.invrz.accounts.login.contracts.LoginRequest;
import app.invrz.accounts.login.contracts.LoginResponse;
import app.invrz.accounts.login.model.LoginResult;
import app.invrz.accounts.model.UserModel;
import app.invrz.accounts.repository.UserRepository;
import app.invrz.accounts.utils.MagicLinkSender;
import app.invrz.accounts.utils.ValidationUtil;
import app.invrz.accounts.utils.Otpfier.Otpfier;
import app.invrz.accounts.utils.Otpfier.OtpfierObj;
import app.invrz.accounts.utils.Tokenizer.TokenType;
import app.invrz.accounts.utils.Tokenizer.Tokenizer;
import app.invrz.accounts.utils.Tokenizer.TokenizerObj;
import app.invrz.accounts.config.TokenConfig;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Optional;
import java.util.Random;

@Service
public class LoginService {
    
    private static final Random RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final Tokenizer tokenizer;
    private final Otpfier otpfier;
    private final MagicLinkSender magicLinkSender;
    private final PasswordEncoder passwordEncoder;
    private final ValidationUtil validationUtil;

    public LoginService(UserRepository userRepository, Tokenizer tokenizer, Otpfier otpfier, MagicLinkSender magicLinkSender, PasswordEncoder passwordEncoder, ValidationUtil validationUtil) {
        this.userRepository = userRepository;
        this.tokenizer = tokenizer;
        this.otpfier = otpfier;
        this.magicLinkSender = magicLinkSender;
        this.passwordEncoder = passwordEncoder;
        this.validationUtil = validationUtil;
    }

    public LoginResponse login(LoginRequest request) {
        String username = request.getUsername();
        String password = request.getPassword();

        boolean isPhone = validationUtil.isValidPhone(username);
        boolean isEmail = validationUtil.isValidEmail(username);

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

        // if (!user.isVerified()) {
        //     throw new LoginException("Account not verified. Please check your email for verification.");
        // }

        if (user.getPassword() == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new LoginException("Invalid password.");
        }

        // Build and send magic link for 2FA
        TokenizerObj tokenData = new TokenizerObj(
                username,
                isPhone ? "phone" : "email",
                TokenType.MAGIC_LINK.toString(),
                System.currentTimeMillis(),
                user.getVersion()
        );

        String token = tokenizer.generateToken(tokenData);

        // Build and send OTP for 2FA
        OtpfierObj otpData = new OtpfierObj(
                username,
                TokenType.VERIFY_OTP.toString(),
                String.format("%06d", RANDOM.nextInt(1_000_000)),
                ""
        );

        String otpString = otpfier.generateOtp(otpData);

        if (isPhone) {
            magicLinkSender.sendToPhone(username, token, otpString, "login");
        } else {
            magicLinkSender.sendToEmail(username, token, otpString, "login");
        }

        Duration ttl = TokenConfig.getTtl(TokenType.AUTH_SHORT);
        LoginResult result = new LoginResult(true, true, username, "login", (int)ttl.toSeconds());
        return new LoginResponse(result, "Magic link sent for login verification.");
    }

    
    public LoginResponse passwordlesslogin(LoginRequest request) {
        String username = request.getUsername();
        String referer = request.getReferer();


        boolean isPhone = validationUtil.isValidPhone(username);
        boolean isEmail = validationUtil.isValidEmail(username);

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

        String tokenreferer = "";
        if(referer != null){
            tokenreferer = referer;
        }

        // Build and send magic link for 2FA
        TokenizerObj tokenData = new TokenizerObj(
                username,
                isPhone ? "phone" : "email",
                TokenType.PASSWORDLESS.toString(),
                System.currentTimeMillis(),
                user.getVersion()
        );

        String token = tokenizer.generateToken(tokenData);

        // Build and send OTP for 2FA
        OtpfierObj otpData = new OtpfierObj(
                username,
                TokenType.VERIFY_OTP.toString(),
                String.format("%06d", RANDOM.nextInt(1_000_000)),
                tokenreferer
        );

        String otpString = otpfier.generateOtp(otpData);

        if (isPhone) {
            magicLinkSender.sendToPhone(username, token, otpString, "passwordlesslogin"+tokenreferer);
        } else {
            magicLinkSender.sendToEmail(username, token, otpString, "passwordlesslogin"+tokenreferer);
        }

        Duration ttl = TokenConfig.getTtl(TokenType.PASSWORDLESS);
        
        LoginResult result = new LoginResult(true, true, username, "login", (int)ttl.toSeconds());
        return new LoginResponse(result, "Magic link sent for login verification.");
    }
}
