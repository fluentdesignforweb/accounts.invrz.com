package app.invrz.accounts.userprofile;

import app.invrz.accounts.userprofile.contracts.UserProfileRequest;
import app.invrz.accounts.userprofile.contracts.UserProfileResponse;
import app.invrz.accounts.userprofile.model.UserProfileResult;
import app.invrz.accounts.utils.Tokenizer.TokenVerificationResult;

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
        UserProfileResult result = new UserProfileResult(false, null, null, 0, null, null, null, false, false, null,
                null, false);
        return ResponseEntity.status(statusCode).body(new UserProfileResponse(result, message));
    }

    @GetMapping("/profile")
    public ResponseEntity<UserProfileResponse> getProfile(
            @AuthenticationPrincipal TokenVerificationResult tokenUser,
            @RequestParam("username") String username) {

        if (tokenUser == null) {
            // return unauthorizedResponse(401, "You are not authorized to perform this
            // action. Please login to continue.");
            return ResponseEntity.ok(userprofileService.getLimitedProfile(username));
        }

        // If viewing someone else's profile → show visitor view
        if (!tokenUser.getUsername().equals(username)) {
            return ResponseEntity.ok(userprofileService.getVisitorProfile(username));
        }

        // If viewing own profile → show full user view
        return ResponseEntity.ok(userprofileService.getUserProfile(tokenUser.getUsername()));
    }

    @PostMapping("/verify-phone-number")
    public ResponseEntity<UserProfileResponse> verifyPhoneNumber(
            @AuthenticationPrincipal TokenVerificationResult tokenUser,
            @RequestBody UserProfileRequest request) {

        if (tokenUser == null) {
            return unauthorizedResponse(401,
                    "You are not authorized to perform this action. Please login to continue.");
        }

        if (!tokenUser.getUsername().equals(request.getUsername())) {
            return unauthorizedResponse(403, "You can only update your own profile information.");
        }

        request.setUsername(tokenUser.getUsername());

        UserProfileResponse verifyPhoneNumberServiceCall = userprofileService.verifyPhoneNumber(request);

        if(verifyPhoneNumberServiceCall.isSuccess()){
            return ResponseEntity.ok(verifyPhoneNumberServiceCall);
        }
        
        return unauthorizedResponse(501, verifyPhoneNumberServiceCall.getMessage());
    }

    @PutMapping("/update-profile")
    public ResponseEntity<UserProfileResponse> updateProfile(
            @AuthenticationPrincipal TokenVerificationResult tokenUser,
            @RequestBody UserProfileRequest request) {

        if (tokenUser == null) {
            return unauthorizedResponse(401,
                    "You are not authorized to perform this action. Please login to continue.");
        }

        if (!tokenUser.getUsername().equals(request.getUsername())) {
            return unauthorizedResponse(403, "You can only update your own profile information.");
        }

        // Ensure the username in the token matches the username in the request
        request.setUsername(tokenUser.getUsername());

        UserProfileResponse updateUserProfileServiceCall = userprofileService.updateUserProfile(request);

        if(updateUserProfileServiceCall.isSuccess()){
            return ResponseEntity.ok(updateUserProfileServiceCall);
        }
        
        return unauthorizedResponse(501, updateUserProfileServiceCall.getMessage());
    }

    @PutMapping("/set-new-password")
    public ResponseEntity<UserProfileResponse> setNewPassword(
            @AuthenticationPrincipal TokenVerificationResult tokenUser,
            @RequestBody UserProfileRequest request) {

        if (tokenUser == null) {
            return unauthorizedResponse(401, "You are not authorized to perform this action. Please login to continue.");
        }

        if (!tokenUser.getUsername().equals(request.getUsername())) {
            return unauthorizedResponse(403, "You can only update your own password.");
        }

        request.setUsername(tokenUser.getUsername());

        UserProfileResponse response = userprofileService.setNewPassword(request);

        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        }

        return unauthorizedResponse(501, response.getMessage());
    }

}
