package app.invrz.accounts.twofa;

import app.invrz.accounts.twofa.contracts.TwoFaRequest;
import app.invrz.accounts.twofa.contracts.TwoFaResponse;
import app.invrz.accounts.twofa.model.TwoFaResult;
import app.invrz.accounts.utils.Tokenizer.TokenVerificationResult;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/twofa")
public class TwoFaController {
    
    private final TwoFaService twofaService;

    public TwoFaController(TwoFaService twofaService) {
        this.twofaService = twofaService;
    }

    private ResponseEntity<TwoFaResponse> unauthorizedResponse(int statusCode, String message) {
        TwoFaResult result = new TwoFaResult(false, null, null, null, null, 0);
        return ResponseEntity.status(statusCode).body(new TwoFaResponse(result, message));
    }

    @PostMapping("/send-magic-link")
    public ResponseEntity<TwoFaResponse> sendMagicLink(@RequestBody TwoFaRequest request) {
        TwoFaResponse response = twofaService.sendMagicLink(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/verify-magic-link")
    public ResponseEntity<TwoFaResponse> verifyMagicLink(@RequestParam("token") String token) {
        TwoFaResponse response = twofaService.verifyMagicLink(token);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/verify-otp")
    public ResponseEntity<TwoFaResponse> verifyOtp(@RequestBody TwoFaRequest request) {
        TwoFaResponse response = twofaService.verifyOtp(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/logout-all")
    public ResponseEntity<TwoFaResponse> logoutall(
            @AuthenticationPrincipal TokenVerificationResult tokenUser) {
                
        if (tokenUser == null) {
            return unauthorizedResponse(401, "You are not authorized to perform this action. Please login to continue.");
        }

        System.out.println(tokenUser.getToken());

        return ResponseEntity.ok(twofaService.logoutall(tokenUser.getUsername()));
    }

}