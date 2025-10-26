package app.invrz.accounts.twofa;

import app.invrz.accounts.model.UserModel;
import app.invrz.accounts.repository.UserRepository;
import app.invrz.accounts.twofa.contracts.TwoFaRequest;
import app.invrz.accounts.twofa.contracts.TwoFaResponse;
import app.invrz.accounts.twofa.model.TwoFaResult;
import app.invrz.accounts.utils.MagicLinkSender;
import app.invrz.accounts.utils.Otpfier.OtpVerificationResult;
import app.invrz.accounts.utils.Otpfier.Otpfier;
import app.invrz.accounts.utils.Otpfier.OtpfierObj;
import app.invrz.accounts.utils.Tokenizer.TokenVerificationResult;
import app.invrz.accounts.utils.Tokenizer.Tokenizer;
import app.invrz.accounts.utils.Tokenizer.TokenizerObj;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.auth0.jwt.exceptions.JWTVerificationException;

import java.security.SecureRandom;
import java.util.Optional;
import java.util.Random;
import java.util.regex.Pattern;

@Service
public class TwoFaService {
    
    private static final Random RANDOM = new SecureRandom();

    @Autowired
    private Otpfier otpfier;

    private final UserRepository userRepository;
    private final MagicLinkSender magicLinkSender;
    private final Tokenizer tokenizer;

    private static final Pattern EMAIL_REGEX = Pattern.compile("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$");
    private static final Pattern PHONE_REGEX = Pattern.compile("^\\d{10,}$");

    public TwoFaService(UserRepository userRepository, MagicLinkSender magicLinkSender, Tokenizer tokenizer) {
        this.userRepository = userRepository;
        this.magicLinkSender = magicLinkSender;
        this.tokenizer = tokenizer;
    }

    public TwoFaResponse sendMagicLink(TwoFaRequest request) {
        String username = request.getUsername();
        String usertype = request.getUsertype(); // optional
        String tokentype = "magic";

        // Determine type and validate user
        String medium;
        Optional<UserModel> userOpt;

        if (username == null || username.trim().isEmpty()) {
            return buildResponse(false, username, "Username (email or phone) is required.");
        }

        if (isValidEmail(username)) {
            userOpt = userRepository.findByEmail(username);
            medium = "email";
        } else if (isValidPhone(username)) {
            userOpt = userRepository.findByPhone(username);
            medium = "phone";
        } else {
            return buildResponse(false, username, "Invalid username format. Must be a valid email or phone number.");
        }

        if (userOpt.isEmpty()) {
            return buildResponse(false, username, "User not registered with provided " + medium + ".");
        }

        TokenizerObj tokenData = new TokenizerObj(username, usertype, tokentype, System.currentTimeMillis(), userOpt.get().getVersion());
        String magicToken = tokenizer.generateToken(tokenData);
        int expires = tokenizer.verifyMagicToken(magicToken).getExpiresIn();

        OtpfierObj otpData = new OtpfierObj(
                username,
                "verify_otp",
                String.format("%06d", RANDOM.nextInt(1_000_000)),
                ""
        );

        String otpString = otpfier.generateOtp(otpData);

        try {
            if ("email".equals(medium)) {
                magicLinkSender.sendToEmail(username, magicToken, otpString, "2fa");
            } else {
                magicLinkSender.sendToPhone(username, magicToken, otpString, "2fa");
            }
        } catch (Exception e) {
            return buildResponse(false, username, "Failed to send magic link to your " + medium + ".");
        }

        String msg = "Magic link sent to your " + medium + ".";
        TwoFaResult result = new TwoFaResult(true, username, msg, tokentype, magicToken, expires);
        return new TwoFaResponse(result, msg);
    }

    public TwoFaResponse verifyMagicLink(String token) {
        if (token == null || token.isEmpty()) {
            return buildResponse(false, null, "Token is required.");
        }

        try {
            TokenVerificationResult tv = tokenizer.verifyMagicToken(token);
            if (!tv.isSuccess()) {
                return buildResponse(false, null, tv.getMessage());
            }

            String tokentype = tv.getType();       // e.g., "auth_long"
            String authToken = tv.getToken();      // issued auth token
            String usertype = tv.getUsertype();    // may include phone verification prefix
            int expiresIn = tv.getExpiresIn();

            String email;   // canonical identifier
            String msg;

            if (usertype != null && usertype.startsWith("verify_phone|")) {
                // ---- PHONE VERIFICATION ----
                email = usertype.substring("verify_phone|".length()); // extract email from usertype

                Optional<UserModel> userOpt = userRepository.findByEmail(email);
                if (userOpt.isEmpty()) {
                    return buildResponse(false, null, "User not found for phone verification.");
                }

                UserModel user = userOpt.get();
                if (!user.isPhoneVerified()) {
                    user.setPhoneVerified(true);
                    userRepository.save(user);
                }

                // Optional: decide whether to issue auth token for phone verification
                // If not needed, set authToken = null; expiresIn = 0;
                msg = "Phone number verified successfully.";

            } else {
                // ---- EMAIL / LOGIN VERIFICATION ----
                email = tv.getUsername(); // standard email as username

                Optional<UserModel> userOpt = userRepository.findByEmail(email);
                if (userOpt.isEmpty()) {
                    return buildResponse(false, null, "User not found for email verification.");
                }

                UserModel user = userOpt.get();
                if (!user.isVerified()) {
                    user.setVerified(true);
                    userRepository.save(user);
                }

                msg = "Magic link verified. Auth token issued.";
            }

            // Return consistent TwoFaResult using email as canonical identifier
            TwoFaResult result = new TwoFaResult(true, email, msg, tokentype, authToken, expiresIn);
            return new TwoFaResponse(result, msg);

        } catch (JWTVerificationException ex) {
            // Token is invalid or expired
            return buildResponse(false, null, "Invalid or expired magic token.");
        } catch (Exception ex) {
            // Catch-all for unexpected errors, with logging
            ex.printStackTrace();
            return buildResponse(false, null, "An unexpected error occurred while verifying the magic link.");
        }
    }


    public TwoFaResponse verifyOtp(TwoFaRequest request) {
        if (request.getUsername() == null || request.getOtp() == null) {
            return buildResponse(false, null, "Username and OTP are required.");
        }

        boolean isPhone = isValidPhone(request.getUsername());
        boolean isEmail = isValidEmail(request.getUsername());

        if (!isPhone && !isEmail) {
            return buildResponse(false, request.getUsername(), "Invalid username format.");
        }

        OtpfierObj otpObj = new OtpfierObj(
            request.getUsername(),
            "verify_otp", // dynamic type
            request.getOtp(),
            request.getUsertype() // using getUsertype instead of referer. please refactor and add a refactor if required
        );

        OtpVerificationResult result = otpfier.verifyOtp(otpObj);

        if (!result.isSuccess()) {
            return buildResponse(false, otpObj.getUsername(), result.getMessage());
        }

        // Mark user as verified
        Optional<UserModel> userOpt = isPhone
            ? userRepository.findByPhone(otpObj.getUsername())
            : userRepository.findByEmail(otpObj.getUsername());

        if (userOpt.isPresent()) {
            UserModel user = userOpt.get();
            if (isPhone && !user.isPhoneVerified()) {
                user.setPhoneVerified(true);
            } else if (!isPhone && !user.isVerified()) {
                user.setVerified(true);
            }
            userRepository.save(user);
        }

        String type = "";
        if(request.getUsertype().length() > 0 ){
            type = request.getUsertype();
        }

        TwoFaResult finalResult = new TwoFaResult(
            true,
            result.getUsername(),
            result.getMessage(),
            type.length() > 0 ? type : result.getType(),
            result.getToken(),
            result.getExpiresIn()
        );

        return new TwoFaResponse(finalResult, result.getMessage());
    }


    public TwoFaResponse logoutall(String username) {
        try{
            System.out.println("Logging out all for user: " + username);
            if (username == null || username.trim().isEmpty()) {
                return buildResponse(false, null, "Username is required for logout all.");
            }

            Optional<UserModel> userOpt;
            if (isValidEmail(username)) {
                userOpt = userRepository.findByEmail(username);
            } else if (isValidPhone(username)) {
                userOpt = userRepository.findByPhone(username);
            } else {
                return buildResponse(false, null, "Invalid username format. Must be a valid email or phone number.");
            }

            if (userOpt.isEmpty()) {
                return buildResponse(false, username, "User not found for logout all.");
            }

            UserModel user = userOpt.get();
            user.setVersion(user.getVersion() + 1); // Increment version to invalidate existing tokens
            userRepository.save(user);

            return buildResponse(true, username, "Logged out from all devices successfully.");
        }catch(Exception ex){
            return buildResponse(false, null, "Invalid or expired token.");
        }
    }

    private TwoFaResponse buildResponse(boolean success, String username, String message) {
        TwoFaResult result = new TwoFaResult(success, username, message, null, null, 0);
        return new TwoFaResponse(result, message);
    }

    private boolean isValidEmail(String input) {
        return EMAIL_REGEX.matcher(input).matches();
    }

    private boolean isValidPhone(String input) {
        return PHONE_REGEX.matcher(input).matches();
    }
}
