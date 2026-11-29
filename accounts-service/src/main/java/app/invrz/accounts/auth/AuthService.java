package app.invrz.accounts.auth;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import app.invrz.accounts.auth.contracts.AuthInitiateRequest;
import app.invrz.accounts.auth.contracts.AuthInitiateResponse;
import app.invrz.accounts.auth.contracts.AuthVerifyRequest;
import app.invrz.accounts.auth.contracts.AuthVerifyResponse;
import app.invrz.accounts.enums.AuthMethod;
import app.invrz.accounts.model.UserAuthModel;
import app.invrz.accounts.model.UserAuthSettingsModel;
import app.invrz.accounts.model.UserLoginChallengeModel;
import app.invrz.accounts.repository.UserAuthRepository;
import app.invrz.accounts.repository.UserAuthSettingsRepository;
import app.invrz.accounts.repository.UserLoginChallengeRepository;
import app.invrz.accounts.utils.MagicLinkService;
import app.invrz.accounts.utils.OtpService;
import app.invrz.accounts.utils.TokenService;

@Service
public class AuthService {
    private static final long CHALLENGE_TTL = 5;

    private final UserAuthRepository userAuthRepository;
    private final UserAuthSettingsRepository authSettingsRepository;
    private final UserLoginChallengeRepository challengeRepository;

    private final PasswordEncoder passwordEncoder;

    private final OtpService otpService;
    private final MagicLinkService magicLinkService;
    private final TokenService tokenService;

    public AuthService(
        UserAuthRepository userAuthRepository,
        UserAuthSettingsRepository authSettingsRepository,
        UserLoginChallengeRepository challengeRepository,
        PasswordEncoder passwordEncoder,
        OtpService otpService,
        MagicLinkService magicLinkService,
        TokenService tokenService
    ) {
        this.userAuthRepository = userAuthRepository;
        this.authSettingsRepository = authSettingsRepository;
        this.challengeRepository = challengeRepository;
        this.passwordEncoder = passwordEncoder;
        this.otpService = otpService;
        this.magicLinkService = magicLinkService;
        this.tokenService = tokenService;
    }

    public AuthInitiateResponse initiate(AuthInitiateRequest request) {
        String identifier = request.getIdentifier();

        UserAuthModel user = userAuthRepository
            .findByUsernameOrEmailOrPhone(identifier, identifier, identifier)
            .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        UserAuthSettingsModel settings = authSettingsRepository
            .findById(user.getUserId())
            .orElseThrow(() -> new RuntimeException("Auth settings not found"));

        // Resolve method
        AuthMethod method = resolveAuthMethod(request, settings);

        // Create challenge
        UserLoginChallengeModel challenge = new UserLoginChallengeModel();
        challenge.setUserId(user.getUserId());
        challenge.setMethod(method);
        challenge.setVerified(false);
        challenge.setCreatedAt(LocalDateTime.now());
        challenge.setExpiresAt(LocalDateTime.now().plusMinutes(CHALLENGE_TTL));

        challengeRepository.save(challenge);

        // Send challenge
        switch (method) {
            case OTP:
                otpService.sendOtp(user, challenge, request.getChallengePurpose());
                break;

            case MAGIC_LINK:
                magicLinkService.sendLink(user, challenge, request.getChallengePurpose());
                break;

            case PASSWORD:
                // nothing to send
                break;
                
            default:
                break;
        }

        return new AuthInitiateResponse(
            true,
            challenge.getChallengeId().toString(),
            settings.getEnabledMethods(),
            method,
            300,
            "Authentication initiated"
        );
    }

    private AuthMethod resolveAuthMethod(
        AuthInitiateRequest request,
        UserAuthSettingsModel settings
    ) {
        if (request.getAuthMethod() != null &&
            settings.getEnabledMethods().contains(request.getAuthMethod())) {
            return request.getAuthMethod();
        }

        if (settings.getPreferredMethod() != null &&
            settings.getEnabledMethods().contains(settings.getPreferredMethod())) {
            return settings.getPreferredMethod();
        }

        // fallback to first available
        return settings.getEnabledMethods().iterator().next();
    }
    
    @Transactional
    public AuthVerifyResponse verify(AuthVerifyRequest request) {

        UserLoginChallengeModel challenge = challengeRepository
            .findById(UUID.fromString(request.getChallengeId()))
            .orElseThrow(() -> new RuntimeException("Invalid challenge"));

        if (challenge.isVerified()) {
            throw new RuntimeException("Challenge already used");
        }

        if (challenge.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Challenge expired");
        }

        UserAuthModel user = userAuthRepository
            .findById(challenge.getUserId())
            .orElseThrow(() -> new RuntimeException("User not found"));

        // Verify based on method
        switch (challenge.getMethod()) {

            case PASSWORD:
                if(request.getPassword() == null) {
                    throw new RuntimeException("Password required");
                }
                verifyPassword(request, user);
                break;

            case OTP:
                if (request.getOtp() == null) {
                    throw new RuntimeException("OTP required");
                }
                otpService.verifyOtp(challenge, request.getOtp());
                break;

            case MAGIC_LINK:
                if (request.getMagicToken() == null) {
                    throw new RuntimeException("Magic token required");
                }
                magicLinkService.verify(request.getMagicToken(), challenge);
                break;

            default:
                break;
        }

        // Mark challenge used
        challenge.setVerified(true);
        challengeRepository.save(challenge);

        // Issue tokens
        String accessToken = tokenService.generateAccessToken(user);
        String refreshToken = tokenService.generateRefreshToken(user);
        String idToken = tokenService.generateIdToken(user);

        // Verify tokens (debug)
        System.out.println("Verifying issued tokens...");
        try {
            System.out.println("Access Token: " + tokenService.verifyAccessToken(accessToken));
        } catch (Exception e) {
            System.err.println("Access Token verification failed: " + e.getMessage());
        }

        try {
            System.out.println("Refresh Token: " + tokenService.verifyRefreshToken(refreshToken));
        } catch (Exception e) {
            System.err.println("Refresh Token verification failed: " + e.getMessage());
        }

        try {
            System.out.println("ID Token: " + tokenService.verifyAccessToken(idToken));
        } catch (Exception e) {
            System.err.println("ID Token verification failed: " + e.getMessage());
        }

        return new AuthVerifyResponse(
            true,
            accessToken,
            refreshToken,
            idToken,
            900,
            "Authentication successful"
        );
    }

    private void verifyPassword(AuthVerifyRequest request, UserAuthModel user) {
        if (request.getPassword() == null ||
            !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Invalid credentials");
        }
    }

}

