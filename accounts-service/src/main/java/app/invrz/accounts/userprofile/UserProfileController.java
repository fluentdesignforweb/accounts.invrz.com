package app.invrz.accounts.userprofile;

import app.invrz.accounts.userprofile.contracts.UserProfileRequest;
import app.invrz.accounts.userprofile.contracts.UserProfileResponse;
import app.invrz.accounts.userprofile.contracts.UserProfileResult;
import app.invrz.accounts.utils.TokenService;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.auth0.jwt.interfaces.DecodedJWT;

@RestController
@RequestMapping("/api/userprofile")
public class UserProfileController {

    private final UserProfileService userprofileService;
    private final TokenService tokenService;

    public UserProfileController(UserProfileService userprofileService, TokenService tokenService) {
        this.userprofileService = userprofileService;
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

    private ResponseEntity<UserProfileResponse> unauthorized(int status, String message) {
        UserProfileResult result = new UserProfileResult(null, null, 0, null, null, null, false, false);
        return ResponseEntity.status(status).body(new UserProfileResponse(false, message, result));
    }

    /* ----------------------------------------------------------------
     * 👤 View Profile
     * ---------------------------------------------------------------- */
    @GetMapping("/profile")
    public ResponseEntity<UserProfileResponse> getProfile(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam String username) {

        AuthContext auth = extractAuth(authHeader);

        // Not logged in → limited view
        if (auth == null) {
            return ResponseEntity.ok(userprofileService.getLimitedProfile(username));
        }

        // Logged in but viewing someone else
        if (!auth.username.equals(username)) {
            return ResponseEntity.ok(userprofileService.getVisitorProfile(username));
        }

        // Own profile
        return ResponseEntity.ok(userprofileService.getUserProfile(auth.username));
    }

    /* ----------------------------------------------------------------
     * 📱 Verify Phone Number
     * ---------------------------------------------------------------- */
    @PostMapping("/verify-phone-number")
    public ResponseEntity<UserProfileResponse> verifyPhoneNumber(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody UserProfileRequest request) {

        AuthContext auth = extractAuth(authHeader);

        if (auth == null) {
            return unauthorized(401, "Unauthorized");
        }

        if (!auth.username.equals(request.getUsername())) {
            return unauthorized(403, "You can only update your own profile.");
        }

        request.setUserId(auth.userId);

        return ResponseEntity.ok(userprofileService.verifyPhoneNumber(request));
    }

    /* ----------------------------------------------------------------
     * ✏️ Update Profile
     * ---------------------------------------------------------------- */
    @PutMapping("/update-profile")
    public ResponseEntity<UserProfileResponse> updateProfile(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody UserProfileRequest request) {

        AuthContext auth = extractAuth(authHeader);

        if (auth == null) {
            return unauthorized(401, "Unauthorized");
        }

        if (!auth.username.equals(request.getUsername())) {
            return unauthorized(403, "You can only update your own profile.");
        }

        request.setUserId(auth.userId);

        UserProfileResponse response = userprofileService.updateUserProfile(request);

        if (!response.isSuccess()) {
            return unauthorized(400, response.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /* ----------------------------------------------------------------
     * 🔑 Set New Password
     * ---------------------------------------------------------------- */
    @PutMapping("/set-new-password")
    public ResponseEntity<UserProfileResponse> setNewPassword(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody UserProfileRequest request) {

        AuthContext auth = extractAuth(authHeader);

        if (auth == null) {
            return unauthorized(401, "Unauthorized");
        }

        if (!auth.username.equals(request.getUsername())) {
            return unauthorized(403, "You can only update your own password.");
        }

        request.setUserId(auth.userId);

        UserProfileResponse response = userprofileService.setNewPassword(request);

        if (!response.isSuccess()) {
            return unauthorized(400, response.getMessage());
        }

        return ResponseEntity.ok(response);
    }
}