package app.invrz.accounts.signup;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import app.invrz.accounts.model.UserAuthModel;
import app.invrz.accounts.model.UserProfileModel;
import app.invrz.accounts.repository.UserAuthRepository;
import app.invrz.accounts.repository.UserAuthSettingsRepository;
import app.invrz.accounts.signup.contracts.SignupRequest;
import app.invrz.accounts.signup.contracts.SignupResponse;

@Service
public class SignupService {

    private final UserAuthRepository userAuthRepository;
    private final UserAuthSettingsRepository authSettingsRepository;
    private final PasswordEncoder passwordEncoder;

    public SignupService(
        UserAuthRepository userAuthRepository,
        UserAuthSettingsRepository authSettingsRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.userAuthRepository = userAuthRepository;
        this.authSettingsRepository = authSettingsRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public SignupResponse signup(SignupRequest request) {

        // 1️⃣ Check if email already exists
        if (userAuthRepository.findByEmail(request.getEmail()).isPresent()) {
            return new SignupResponse(false, "Email already registered");
        }

        // 2️⃣ Create user auth
        UserAuthModel user = new UserAuthModel();
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));

        // 3️⃣ Create minimal profile
        UserProfileModel profile = new UserProfileModel();
        profile.setName(request.getName());
        user.setProfile(profile);

        // 4️⃣ Save user
        userAuthRepository.save(user);

        // 5️⃣ Initialize auth settings
        var settings = new app.invrz.accounts.model.UserAuthSettingsModel();
        settings.setUserId(user.getId());
        settings.setEnabledMethods(java.util.Set.of(app.invrz.accounts.enums.AuthMethod.PASSWORD));
        settings.setPreferredMethod(app.invrz.accounts.enums.AuthMethod.PASSWORD);
        authSettingsRepository.save(settings);

        return new SignupResponse(true, "Signup successful");
    }
}