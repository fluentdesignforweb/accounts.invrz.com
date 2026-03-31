package app.invrz.accounts.userpreference;

import app.invrz.accounts.userpreference.contracts.UserPreferenceRequest;
import app.invrz.accounts.userpreference.contracts.UserPreferenceResponse;
import app.invrz.accounts.userpreference.contracts.UserPreferenceResult;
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

        System.err.println("Extracting auth from header: " + authHeader);

        try {
            String token = authHeader.substring(7);
            DecodedJWT decoded = tokenService.verifyAccessToken(token);

            return new AuthContext(
                UUID.fromString(decoded.getSubject()),
                decoded.getClaim("username").asString()
            );
        } catch (Exception e) {
            return null;
        }
    }

    private ResponseEntity<UserPreferenceResponse> unauthorized(int status, String message) {
        UserPreferenceResult result = new UserPreferenceResult(null, null, 0, null, null, null, false, false);
        return ResponseEntity.status(status).body(new UserPreferenceResponse(false, message, result));
    }

    /* ----------------------------------------------------------------
     * 📱 Verify Phone Number
     * ---------------------------------------------------------------- */
    @PostMapping("/verify-phone-number")
    public ResponseEntity<UserPreferenceResponse> verifyPhoneNumber(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody UserPreferenceRequest request) {

        AuthContext auth = extractAuth(authHeader);

        if (auth == null) {
            return unauthorized(401, "Unauthorized");
        }

        if (!auth.username.equals(request.getUsername())) {
            return unauthorized(403, "You can only update your own profile.");
        }

        request.setUserId(auth.userId);

        return ResponseEntity.ok(UserPreferenceService.verifyPhoneNumber(request));
    }

    /* ----------------------------------------------------------------
     * ✏️ Update Profile
     * ---------------------------------------------------------------- */
    @PutMapping("/update-profile")
    public ResponseEntity<UserPreferenceResponse> updateProfile(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody UserPreferenceRequest request) {

        AuthContext auth = extractAuth(authHeader);

        if (auth == null) {
            return unauthorized(401, "Unauthorized");
        }

        if (!auth.username.equals(request.getUsername())) {
            return unauthorized(403, "You can only update your own profile.");
        }

        request.setUserId(auth.userId);

        UserPreferenceResponse response = UserPreferenceService.updateUserPreference(request);

        if (!response.isSuccess()) {
            return unauthorized(400, response.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /* ----------------------------------------------------------------
     * 🔑 Set New Password
     * ---------------------------------------------------------------- */
    @PutMapping("/set-new-password")
    public ResponseEntity<UserPreferenceResponse> setNewPassword(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody UserPreferenceRequest request) {

        AuthContext auth = extractAuth(authHeader);

        if (auth == null) {
            return unauthorized(401, "Unauthorized");
        }

        if (!auth.username.equals(request.getUsername())) {
            return unauthorized(403, "You can only update your own password.");
        }

        request.setUserId(auth.userId);

        UserPreferenceResponse response = UserPreferenceService.setNewPassword(request);

        if (!response.isSuccess()) {
            return unauthorized(400, response.getMessage());
        }

        return ResponseEntity.ok(response);
    }
}