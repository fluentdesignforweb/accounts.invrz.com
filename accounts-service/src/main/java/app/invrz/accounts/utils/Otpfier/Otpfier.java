package app.invrz.accounts.utils.Otpfier;

import app.invrz.accounts.utils.Tokenizer.Tokenizer;
import app.invrz.accounts.utils.Tokenizer.TokenizerObj;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.Duration;

@Component
public class Otpfier {

    private final Tokenizer tokenizer;
    private final StringRedisTemplate redisTemplate;

    private static final String OTP_KEY_PREFIX = "OTP:";
    private static final Duration OTP_TTL = Duration.ofMinutes(5);

    public Otpfier(Tokenizer tokenizer, StringRedisTemplate redisTemplate) {
        this.tokenizer = tokenizer;
        this.redisTemplate = redisTemplate;
    }

    // Generate and store OTP in Redis, return OtpfierObj with the OTP
    public String generateOtp(OtpfierObj otpRequest) {
        String otp = generateRandomOtp();
        String key = OTP_KEY_PREFIX + otpRequest.getUsername() + OTP_KEY_PREFIX;

        redisTemplate.opsForValue().set(key, otp, OTP_TTL);

        return otp;
    }

    // Verify OTP using OtpfierObj in Redis ttl cache
    public OtpVerificationResult verifyOtp(OtpfierObj otpRequest) {
        String key = OTP_KEY_PREFIX + otpRequest.getUsername() + OTP_KEY_PREFIX;
        String storedOtp = redisTemplate.opsForValue().get(key);

        if (storedOtp == null) {
            return new OtpVerificationResult(false, null, null, null, 0, "OTP expired or not found");
        }

        if (!storedOtp.equals(otpRequest.getOtp())) {
            return new OtpVerificationResult(false, null, null, null, 0, "Invalid OTP");
        }

        redisTemplate.delete(key); // Invalidate OTP

        TokenizerObj authObj = new TokenizerObj(
            otpRequest.getUsername(),
            otpRequest.getUsertype(),
            "auth_long",
            System.currentTimeMillis()
        );

        String authToken = tokenizer.generateToken(authObj);
        int expiresIn = 86400; // 1 day

        return new OtpVerificationResult(true, otpRequest.getUsername(), "auth_long", authToken, expiresIn, "OTP verified, auth token issued");
    }

    private String generateRandomOtp() {
        SecureRandom random = new SecureRandom();
        int otp = 100000 + random.nextInt(900000); // 6-digit
        return String.valueOf(otp);
    }
}
