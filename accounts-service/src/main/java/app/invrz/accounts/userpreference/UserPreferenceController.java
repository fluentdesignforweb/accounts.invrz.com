package app.invrz.accounts.userpreference;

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
import app.invrz.accounts.utils.TokenService;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.auth0.jwt.interfaces.DecodedJWT;

@RestController
@RequestMapping("/api/userpreference")
public class UserPreferenceController {

    private final UserPreferenceService UserPreferenceService;
    private final TokenService tokenService;

    public UserPreferenceController(UserPreferenceService UserPreferenceService, TokenService tokenService) {
        this.UserPreferenceService = UserPreferenceService;
        this.tokenService = tokenService;
    }

    /* ----------------------------------------------------------------
     * 🔐 Auth Context
     * ---------------------------------------------------------------- */
    private static class AuthContext {
        UUID userId;
        String username;

        AuthContext(UUID userId, String username) {
            this.userId = userId;
            this.username = username;
        }
    }

    private AuthContext extractAuth(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }

        try {
            DecodedJWT decoded = tokenService.verifyAccessToken(authHeader);

            return new AuthContext(
                UUID.fromString(decoded.getSubject()),
                decoded.getClaim("username").asString()
            );
        } catch (Exception e) {
            return null;
        }
    }

    private ResponseEntity<UserPreferenceResponse> unauthorized(int status, String message) {
        UserPreferenceResponse result = new UserPreferenceResponse(false, message, status);
        return ResponseEntity.status(status).body(result);
    }

    /* ----------------------------------------------------------------
     * 📝 Update Basic Information
     * Target Model: UserProfileModel
     * Not 2FA
     * ---------------------------------------------------------------- */
    @PostMapping("/update-basic-info")
    public ResponseEntity<UserPreferenceResponse> updateBasicInfo(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody UpdateBasicInfoRequest request) {

        AuthContext auth = extractAuth(authHeader);

        if (auth.userId.equals(request.getUserId())) {
            UserPreferenceResponse response = UserPreferenceService.updateBasicInfo(request);
            return ResponseEntity.ok(response);
        }
    
        return unauthorized(403, "You can only update your own information.");
    }

    /* ----------------------------------------------------------------
     * 🔄 Set Preferred Login Type
     * Target Model: UserAuthSettingsModel
     * Not 2FA
     * ---------------------------------------------------------------- */
    @PostMapping("/set-preferred-login")
    public ResponseEntity<UserPreferenceResponse> setPreferredLogin(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody SetPreferredLoginRequest request) {

        AuthContext auth = extractAuth(authHeader);

        if (auth.userId.equals(request.getUserId())) {
            UserPreferenceResponse response = UserPreferenceService.setPreferredLogin(request);
            return ResponseEntity.ok(response);
        }

        return unauthorized(403, "You can only update your own information.");
    }

    /* ----------------------------------------------------------------
     * 🔒 Enable/Disable 2FA
     * Target Model: UserAuthSettingsModel
     * Not 2FA
     * ---------------------------------------------------------------- */
    @PostMapping("/enable-2fa")
    public ResponseEntity<UserPreferenceResponse> enable2FA(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody EnableDisable2FARequest request) {

        AuthContext auth = extractAuth(authHeader);

        if (auth.userId.equals(request.getUserId())) {
            UserPreferenceResponse response = UserPreferenceService.enableDisable2FA(request);
            return ResponseEntity.ok(response);
        }

        return unauthorized(403, "You can only update your own information.");
    }

    @PostMapping("/disable-2fa")
    public ResponseEntity<UserPreferenceResponse> disable2FA(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody EnableDisable2FARequest request) {

        AuthContext auth = extractAuth(authHeader);

        if (auth.userId.equals(request.getUserId())) {
            UserPreferenceResponse response = UserPreferenceService.enableDisable2FA(request);
            return ResponseEntity.ok(response);
        }

        return unauthorized(403, "You can only update your own information.");
    }

    /* ----------------------------------------------------------------
     * 🔑 Enable/Disable Auth Methods
     * Target Model: UserAuthSettingsModel
     * Not 2FA
     * ---------------------------------------------------------------- */
    @PostMapping("/enable-auth-method")
    public ResponseEntity<UserPreferenceResponse> enableAuthMethod(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody EnableDisableAuthMethodRequest request) {

        AuthContext auth = extractAuth(authHeader);

        if (auth.userId.equals(request.getUserId())) {
            UserPreferenceResponse response = UserPreferenceService.enableDisableAuthMethod(request);
            return ResponseEntity.ok(response);
        }

        return unauthorized(403, "You can only update your own information.");
    }

    @PostMapping("/disable-auth-method")
    public ResponseEntity<UserPreferenceResponse> disableAuthMethod(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody EnableDisableAuthMethodRequest request) {

        AuthContext auth = extractAuth(authHeader);

        if (auth.userId.equals(request.getUserId())) {
            UserPreferenceResponse response = UserPreferenceService.enableDisableAuthMethod(request);
            return ResponseEntity.ok(response);
        }

        return unauthorized(403, "You can only update your own information.");
    }

    /* ----------------------------------------------------------------
     * ✏️ Change Username
     * Target Model: UserAuthodel
     * Not 2FA
     * ---------------------------------------------------------------- */
    @PostMapping("/change-username")
    public ResponseEntity<UserPreferenceResponse> changeUsername(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody ChangeUsernameRequest request) {

        AuthContext auth = extractAuth(authHeader);

        if (auth.userId.equals(request.getUserId())) {
            UserPreferenceResponse response = UserPreferenceService.changeUsername(request);
            return ResponseEntity.ok(response);
        }

        return unauthorized(403, "You can only update your own information.");
    }

    /* ----------------------------------------------------------------
     * 📞 Change Phone Number
     * Target Model: UserAuthModel
     * Requires Phone Number Validation
     * ---------------------------------------------------------------- */
    @PutMapping("/change-phone")
    public ResponseEntity<UserPreferenceResponse> changePhone(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody ChangePhoneRequest request) {

        AuthContext auth = extractAuth(authHeader);

        if (auth.userId.equals(request.getUserId())) {
            UserPreferenceResponse response = UserPreferenceService.changePhone(request);
            return ResponseEntity.ok(response);
        }

        return unauthorized(403, "You can only update your own information.");
    }

    /* ----------------------------------------------------------------
     * 📧 Change Email
     * Target Model: UserAuthModel
     * Requires Email Validation
     * ---------------------------------------------------------------- */
    @PutMapping("/change-email")
    public ResponseEntity<UserPreferenceResponse> changeEmail(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody ChangeEmailRequest request) {

        AuthContext auth = extractAuth(authHeader);

        if (auth.userId.equals(request.getUserId())) {
            UserPreferenceResponse response = UserPreferenceService.changeEmail(request);
            return ResponseEntity.ok(response);
        }

        return unauthorized(403, "You can only update your own information.");
    }

    /* ----------------------------------------------------------------
     * 🔑 Reset Password
     * Target Model: UserAuthModel
     * Requires Current Password Validation
     * ---------------------------------------------------------------- */
    @PutMapping("/reset-password")
    public ResponseEntity<UserPreferenceResponse> resetPassword(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody ResetPasswordRequest request) {

        AuthContext auth = extractAuth(authHeader);

        if (auth.userId.equals(request.getUserId())) {
            UserPreferenceResponse response = UserPreferenceService.resetPassword(request);
            return ResponseEntity.ok(response);
        }

        return unauthorized(403, "You can only update your own information.");
    }

    /* ----------------------------------------------------------------
     * ❌ Deactivate Account
     * Target Model: UserAuthModel
     * Requires Password Validation
     * ---------------------------------------------------------------- */
    @PutMapping("/deactivate-account")
    public ResponseEntity<UserPreferenceResponse> deactivateAccount(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody ReactivateDeactivateAccountRequest request) {

        AuthContext auth = extractAuth(authHeader);

        if (auth.userId.equals(request.getUserId())) {
            UserPreferenceResponse response = UserPreferenceService.deactivateReactivateAccount(request);
            return ResponseEntity.ok(response);
        }

        return unauthorized(403, "You can only update your own information.");
    }

    /* ----------------------------------------------------------------
     * 🔄 Reactivate Account
     * Target Model: UserAuthModel
     * Not 2FA - to avoid friction
     * ---------------------------------------------------------------- */
    @PostMapping("/reactivate-account")
    public ResponseEntity<UserPreferenceResponse> reactivateAccount(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody ReactivateDeactivateAccountRequest request) {

        AuthContext auth = extractAuth(authHeader);

        if (auth.userId.equals(request.getUserId())) {
            UserPreferenceResponse response = UserPreferenceService.deactivateReactivateAccount(request);
            return ResponseEntity.ok(response);
        }

        return unauthorized(403, "You can only update your own information.");
    }
}