package app.invrz.accounts.auth;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.invrz.accounts.auth.contracts.AuthInitiateRequest;
import app.invrz.accounts.auth.contracts.AuthInitiateResponse;
import app.invrz.accounts.auth.contracts.AuthVerifyRequest;
import app.invrz.accounts.auth.contracts.AuthVerifyResponse;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Initiate authentication (password, OTP, magic link)
     */
    @PostMapping("/initiate")
    public ResponseEntity<AuthInitiateResponse> initiate(@RequestBody AuthInitiateRequest request) {
        AuthInitiateResponse response = authService.initiate(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Verify authentication using password, OTP
     */
    @PostMapping("/verify")
    public ResponseEntity<AuthVerifyResponse> verify(@RequestBody AuthVerifyRequest request) {
        AuthVerifyResponse response = authService.verify(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Verify authentication using magic link (email click)
     */
    @GetMapping("/verify")
    public ResponseEntity<AuthVerifyResponse> verifyMagicLink(
            @RequestParam String challengeId,
            @RequestParam String token) {

        AuthVerifyRequest request = new AuthVerifyRequest();
        request.setChallengeId(challengeId);
        request.setMagicToken(token);


        AuthVerifyResponse response = authService.verify(request);
        return ResponseEntity.ok(response);
    }
}
