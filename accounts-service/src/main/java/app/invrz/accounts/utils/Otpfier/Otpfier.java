package app.invrz.accounts.utils.Otpfier;

import app.invrz.accounts.model.UserModel;
import app.invrz.accounts.repository.UserRepository;
import app.invrz.accounts.utils.ValidationUtil;
import app.invrz.accounts.utils.Tokenizer.Tokenizer;
import app.invrz.accounts.utils.Tokenizer.TokenizerObj;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Collections;
import java.util.Optional;

@Component
public class Otpfier {

    private final Tokenizer tokenizer;
    private final StringRedisTemplate redisTemplate;
    private final UserRepository userRepository;
    private final ValidationUtil validationUtil;

    private static final String OTP_KEY_PREFIX = "OTP:";
    private static final String ATTEMPT_SUFFIX = ":attempts";
    private static final Duration OTP_TTL = Duration.ofMinutes(5);
    private static final int MAX_ATTEMPTS = 5;

    // Lua script for atomic OTP verification and deletion
    private final DefaultRedisScript<Long> verifyAndDeleteScript = new DefaultRedisScript<>(
        "if redis.call('get', KEYS[1]) == ARGV[1] then " +
        "redis.call('del', KEYS[1]); return 1; else return 0; end",
        Long.class
    );

    public Otpfier(Tokenizer tokenizer, StringRedisTemplate redisTemplate, UserRepository userRepository, ValidationUtil validationUtil) {
        this.tokenizer = tokenizer;
        this.redisTemplate = redisTemplate;
        this.userRepository = userRepository;
        this.validationUtil = validationUtil;
    }

    // Generate and store OTP in Redis, return OtpfierObj with the OTP
    public String generateOtp(OtpfierObj otpRequest) {
        String otp = generateRandomOtp();
        String key = OTP_KEY_PREFIX + otpRequest.getUsername() + OTP_KEY_PREFIX;

        // Reset attempts counter when generating new OTP
        String attemptsKey = key + ATTEMPT_SUFFIX;
        redisTemplate.delete(attemptsKey);
        
        // Store new OTP
        redisTemplate.opsForValue().set(key, otp, OTP_TTL);

        return otp;
    }

    // Verify OTP using OtpfierObj in Redis ttl cache
    public OtpVerificationResult verifyOtp(OtpfierObj otpRequest) {
        String key = OTP_KEY_PREFIX + otpRequest.getUsername() + OTP_KEY_PREFIX;

        // Check attempt limits first
        if (incrementAttempts(key)) {
            return new OtpVerificationResult(false, null, null, null, 0, "Maximum verification attempts exceeded");
        }

        // Atomic verify and delete operation
        Long result = redisTemplate.execute(
            verifyAndDeleteScript,
            Collections.singletonList(key),
            otpRequest.getOtp()
        );

        if (result == null || result == 0) {
            return new OtpVerificationResult(false, null, null, null, 0, "Invalid or expired OTP");
        }

        boolean isPhone = validationUtil.isValidPhone(otpRequest.getUsername());
        boolean isEmail = validationUtil.isValidEmail(otpRequest.getUsername());

        if (!isPhone && !isEmail) {
            return new OtpVerificationResult(false, null, null, null, 0, "Invalid username format");
        }

        Optional<UserModel> userOpt = isPhone
            ? userRepository.findByPhone(otpRequest.getUsername())
            : userRepository.findByEmail(otpRequest.getUsername());

        if (userOpt.isEmpty()) {
            return new OtpVerificationResult(false, null, null, null, 0, "User not found");
        }

        TokenizerObj authObj = new TokenizerObj(
            otpRequest.getUsername(),
            otpRequest.getUsertype(),
            "ultra_long",
            System.currentTimeMillis(),
            userOpt.get().getVersion()
        );

        String authToken = tokenizer.generateToken(authObj);
        int expiresIn = 86400; // 1 day

        return new OtpVerificationResult(true, otpRequest.getUsername(), "ultra_long", authToken, expiresIn, "OTP verified successfully");
    }

    /**
     * Increment attempt counter and check if maximum attempts exceeded
     * @param key The base OTP key
     * @return true if max attempts exceeded, false otherwise
     */
    private boolean incrementAttempts(String key) {
        String attemptsKey = key + ATTEMPT_SUFFIX;
        Long attempts = redisTemplate.opsForValue().increment(attemptsKey);
        if (attempts != null && attempts == 1) {
            // Set TTL only on first attempt
            redisTemplate.expire(attemptsKey, OTP_TTL);
        }
        return attempts != null && attempts > MAX_ATTEMPTS;
    }

    private String generateRandomOtp() {
        SecureRandom random = new SecureRandom();
        int otp = 100000 + random.nextInt(900000); // 6-digit
        return String.valueOf(otp);
    }
}
