package app.invrz.accounts.utils;

import app.invrz.accounts.enums.ChallengePurpose;
import app.invrz.accounts.model.UserAuthModel;
import app.invrz.accounts.model.UserLoginChallengeModel;
import app.invrz.accounts.repository.UserLoginChallengeRepository;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

@Service
public class OtpService {

    private final EmailSender magicLinkSender;
    private final UserLoginChallengeRepository challengeRepository;
    private static final int MAX_ATTEMPTS = 5;

    public OtpService(UserLoginChallengeRepository challengeRepository, EmailSender magicLinkSender) {
        this.challengeRepository = challengeRepository;
        this.magicLinkSender = magicLinkSender;
    }

    // Generate OTP and store as hash in challenge
    public String sendOtp(UserAuthModel user, UserLoginChallengeModel challenge, ChallengePurpose purpose) {

        String otp = generateRandomOtp();

        String hashedOtp = hash(otp);

        challenge.setOtpHash(hashedOtp);
        challenge.setOtpAttempts(0);
        challenge.setExpiresAt(LocalDateTime.now().plusMinutes(5));

        challengeRepository.save(challenge);

        // Send OTP via email or SMS
        if (user.getEmail() != null) {
            magicLinkSender.sendToEmail(user.getEmail(), null, otp, purpose.name().toLowerCase());
        } else if (user.getPhone() != null) {
            magicLinkSender.sendToPhone(user.getPhone(), null, otp, purpose.name().toLowerCase());
        }

        return otp;
    }

    // Verify OTP
    public void verifyOtp(UserLoginChallengeModel challenge, String otp) {

        if (challenge.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("OTP expired");
        }

        if (challenge.getOtpAttempts() >= MAX_ATTEMPTS) {
            throw new RuntimeException("Maximum OTP attempts exceeded");
        }

        String hashedOtp = hash(otp);

        if (!hashedOtp.equals(challenge.getOtpHash())) {
            challenge.setOtpAttempts(challenge.getOtpAttempts() + 1);
            challengeRepository.save(challenge);
            throw new RuntimeException("Invalid OTP");
        }

        // mark as verified
        challenge.setVerified(true);
        challengeRepository.save(challenge);
    }

    // Generate numeric OTP
    private String generateRandomOtp() {
        SecureRandom random = new SecureRandom();
        int number = 100000 + random.nextInt(900000);
        return String.valueOf(number);
    }

    // Hash helper (SHA-256 + Base64)
    private String hash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encoded = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encoded);
        } catch (Exception e) {
            throw new RuntimeException("OTP hashing failed", e);
        }
    }
}
