package app.invrz.accounts.signup;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import app.invrz.accounts.model.UserAuthModel;
import app.invrz.accounts.model.UserProfileModel;
import app.invrz.accounts.model.UserAuthSettingsModel;
import app.invrz.accounts.repository.UserAuthRepository;
import app.invrz.accounts.signup.contracts.SignupRequest;
import app.invrz.accounts.signup.contracts.SignupResponse;
import app.invrz.accounts.auth.AuthService;
import app.invrz.accounts.auth.contracts.AuthInitiateRequest;
import app.invrz.accounts.auth.contracts.AuthInitiateResponse;
import app.invrz.accounts.enums.AuthMethod;
import app.invrz.accounts.enums.ChallengePurpose;

@Service
public class SignupService {

    private final UserAuthRepository userAuthRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthService authService;

    public SignupService(
        UserAuthRepository userAuthRepository,
        PasswordEncoder passwordEncoder,
        AuthService authService
    ) {
        this.userAuthRepository = userAuthRepository;
        this.passwordEncoder = passwordEncoder;
        this.authService = authService;
    }

    @Transactional
    public SignupResponse signup(SignupRequest request) {

        // 1️⃣ Check if email already exists
        if (userAuthRepository.findByEmail(request.getEmail()).isPresent()) {
            return new SignupResponse(false, "Email already registered");
        }

        // 2️⃣ Create UserAuthModel
        UserAuthModel user = new UserAuthModel();
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setUsername(request.getUsername() != null ? request.getUsername() : request.getEmail());
        if (request.getPhone() != null) user.setPhone(request.getPhone());

        user.setEmailVerified(false);
        user.setPhoneVerified(false);
        user.setActive(true);

        // 3️⃣ Create UserProfileModel and link via @MapsId
        UserProfileModel profile = new UserProfileModel();
        profile.setName(request.getName());
        profile.setUser(user);      // crucial: sets the user reference
        user.setProfile(profile);   // optional: keeps bidirectional link

        // 4️⃣ Create UserAuthSettingsModel and link to user
        UserAuthSettingsModel settings = new UserAuthSettingsModel();
        settings.setUser(user);     // link directly to user
        settings.setEnabledMethods(java.util.Set.of(AuthMethod.PASSWORD, AuthMethod.MAGIC_LINK));
        settings.setPreferredMethod(AuthMethod.PASSWORD);
        user.setAuthSettings(settings);  // optional: if you have mappedBy in UserAuthModel

        // 5️⃣ Save user (profile and settings will cascade automatically)
        userAuthRepository.save(user);

        // 6️⃣ Initiate auth using magic link to verify email
        AuthInitiateResponse authResponse = authService.initiate(new AuthInitiateRequest() {{
            setIdentifier(request.getEmail());
            setAuthMethod(AuthMethod.MAGIC_LINK);
            setClientId("oauth-signup"); // for tracking source of auth
            setRedirectUri(getRedirectUri());
            setPurpose(ChallengePurpose.SIGNUP); // specify the purpose
        }});

        if(authResponse == null || !authResponse.isSuccess()) {
            return new SignupResponse(false, "Signup successful but failed to send verification email");
        }

        return new SignupResponse(true, "Signup successful and verification email sent");
    }
}
