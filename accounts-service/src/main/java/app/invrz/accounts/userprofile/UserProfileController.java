package app.invrz.accounts.userprofile;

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
            DecodedJWT decoded = tokenService.verifyAccessToken(authHeader);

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
        return ResponseEntity.status(status).body(new UserProfileResponse(false, message, result, -1));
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

        if (auth.username.equals(username)) {
            return ResponseEntity.ok(userprofileService.getUserProfile(auth.username));
        }

        return unauthorized(401, "unauthorized access");
    }
}