package app.invrz.accounts.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.UUID;

import org.springframework.stereotype.Service;

import app.invrz.accounts.enums.ChallengePurpose;
import app.invrz.accounts.model.UserAuthModel;
import app.invrz.accounts.model.UserLoginChallengeModel;
import app.invrz.accounts.repository.UserLoginChallengeRepository;

@Service
public class MagicLinkService {

    private final UserLoginChallengeRepository challengeRepository;
    private final EmailSender magicLinkSender;

    public MagicLinkService(
        UserLoginChallengeRepository challengeRepository,
        EmailSender magicLinkSender
    ) {
        this.challengeRepository = challengeRepository;
        this.magicLinkSender = magicLinkSender;
    }

    public void sendLink(UserAuthModel user, UserLoginChallengeModel challenge, ChallengePurpose purpose) {

        String rawToken = UUID.randomUUID().toString();

        String hashedToken = hash(rawToken);

        challenge.setMagicTokenHash(hashedToken);
        challengeRepository.save(challenge);

        String link = buildLink(rawToken, challenge.getChallengeId());

        if (user.getEmail() != null) {
            magicLinkSender.sendToEmail(user.getEmail(), link, null, purpose.name().toLowerCase());
        } else if (user.getPhone() != null) {
            magicLinkSender.sendToPhone(user.getPhone(), link, null, purpose.name().toLowerCase());
        }
    }

    public void verify(String token, UserLoginChallengeModel challenge) {

        String hashed = hash(token);

        if (!hashed.equals(challenge.getMagicTokenHash())) {
            throw new RuntimeException("Invalid or expired magic link");
        }
    }

    private String hash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encoded = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encoded);
        } catch (Exception e) {
            throw new RuntimeException("Hashing failed");
        }
    }

    private String buildLink(String token, UUID challengeId) {
        return "http://localhost:8082/api/auth/verify?challengeId=" + challengeId +
            "&token=" + token;
    }
}
