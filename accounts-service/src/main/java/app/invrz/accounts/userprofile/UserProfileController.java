package app.invrz.accounts.userprofile;

import app.invrz.accounts.userprofile.contracts.UserProfileRequest;
import app.invrz.accounts.userprofile.contracts.UserProfileResponse;
import app.invrz.accounts.userprofile.model.UserProfileResult;
import app.invrz.accounts.utils.Tokenizer.TokenizerObj;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/userprofile")
public class UserProfileController {

    private final UserProfileService userprofileService;

    public UserProfileController(UserProfileService userprofileService) {
        this.userprofileService = userprofileService;
    }

    private ResponseEntity<UserProfileResponse> unauthorizedResponse(int statusCode, String message) {
        UserProfileResult result = new UserProfileResult(false, null, null, null, null, 0);
        return ResponseEntity.status(statusCode).body(new UserProfileResponse(result, message));
    }

    @GetMapping("/profile")
    public ResponseEntity<UserProfileResponse> getProfile(
            @AuthenticationPrincipal TokenizerObj tokenUser,
            @RequestParam("username") String username) {

        if (tokenUser == null) {
            return unauthorizedResponse(401, "You are not authorized to perform this action. Please login to continue.");
        }

        // If viewing someone else's profile → show visitor view
        if (!tokenUser.getUsername().equals(username)) {
            return ResponseEntity.ok(userprofileService.getVisitorProfile(username));
        }

        // If viewing own profile → show full user view
        return ResponseEntity.ok(userprofileService.getUserProfile(tokenUser.getUsername()));
    }

    @PutMapping("/update-profile")
    public ResponseEntity<UserProfileResponse> updateProfile(
            @AuthenticationPrincipal TokenizerObj tokenUser,
            @RequestBody UserProfileRequest request) {

        if (tokenUser == null) {
            return unauthorizedResponse(401, "You are not authorized to perform this action. Please login to continue.");
        }

        if (!tokenUser.getUsername().equals(request.getUsername())) {
            return unauthorizedResponse(403, "You can only update your own profile information.");
        }

        // Ensure the username in the token matches the username in the request
        request.setUsername(tokenUser.getUsername());

        return ResponseEntity.ok(userprofileService.updateUserProfile(request));
    }

    @PostMapping("/update-profile-sensitive")
    public ResponseEntity<UserProfileResponse> updatepassword(
            @AuthenticationPrincipal TokenizerObj tokenUser,
            @RequestBody UserProfileRequest request) {

        if (tokenUser == null) {
            return unauthorizedResponse(401, "You are not authorized to perform this action. Please login to continue.");
        }

        if (!tokenUser.getUsername().equals(request.getUsername())) {
            return unauthorizedResponse(403, "You can only update your own profile information.");
        }

        // Ensure the username in the token matches the username in the request
        request.setUsername(tokenUser.getUsername());

        return ResponseEntity.ok(userprofileService.updateUserProfile(request));
    }
}
