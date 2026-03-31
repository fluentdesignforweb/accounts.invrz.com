package app.invrz.accounts.userpreference;

import java.util.Optional;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import app.invrz.accounts.model.UserAuthModel;
import app.invrz.accounts.repository.UserAuthRepository;
import app.invrz.accounts.userpreference.contracts.ChangeEmailRequest;
import app.invrz.accounts.userpreference.contracts.ChangePhoneRequest;
import app.invrz.accounts.userpreference.contracts.ChangeUsernameRequest;
import app.invrz.accounts.userpreference.contracts.EnableDisable2FARequest;
import app.invrz.accounts.userpreference.contracts.EnableDisableAuthMethodRequest;
import app.invrz.accounts.userpreference.contracts.ReactivateDeactivateAccountRequest;
import app.invrz.accounts.userpreference.contracts.ResetPasswordRequest;
import app.invrz.accounts.userpreference.contracts.SetPreferredLoginRequest;
import app.invrz.accounts.userpreference.contracts.UpdateBasicInfoRequest;
import app.invrz.accounts.userpreference.contracts.UserPreferenceResponse;

@Service
public class UserPreferenceService {

    private final UserAuthRepository userAuthRepository;
    private final PasswordEncoder passwordEncoder;

    public UserPreferenceService(UserAuthRepository userAuthRepository, PasswordEncoder passwordEncoder) {
        this.userAuthRepository = userAuthRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /* ------------------------------
       🧩 Helper: fetch user by user id
       ------------------------------ */
    private Optional<UserAuthModel> findUser(UUID userId) {
        if (userId == null) return Optional.empty();
        return userAuthRepository.findById(userId);
    }

    /* ------------------------------
       🧩 Helper: fetch user by user name
       ------------------------------ */
    private Optional<UserAuthModel> findUserByUserame(String username) {
        if (username == null) return Optional.empty();
        return userAuthRepository.findByUsernameOrEmailOrPhone(username, username, username);
    }

    public UserPreferenceResponse deactivateReactivateAccount(ReactivateDeactivateAccountRequest request) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'deactivateReactivateAccount'");
    }

    public UserPreferenceResponse resetPassword(ResetPasswordRequest request) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'resetPassword'");
    }

    public UserPreferenceResponse changeEmail(ChangeEmailRequest request) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'changeEmail'");
    }

    public UserPreferenceResponse changePhone(ChangePhoneRequest request) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'changePhone'");
    }

    public UserPreferenceResponse changeUsername(ChangeUsernameRequest request) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'changeUsername'");
    }

    public UserPreferenceResponse enableDisableAuthMethod(EnableDisableAuthMethodRequest request) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'enableDisableAuthMethod'");
    }

    public UserPreferenceResponse enableDisable2FA(EnableDisable2FARequest request) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'enableDisable2FA'");
    }

    public UserPreferenceResponse setPreferredLogin(SetPreferredLoginRequest request) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'setPreferredLogin'");
    }

    public UserPreferenceResponse updateBasicInfo(UpdateBasicInfoRequest request) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'updateBasicInfo'");
    }
}