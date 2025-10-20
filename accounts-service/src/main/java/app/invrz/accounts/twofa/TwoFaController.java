package app.invrz.accounts.twofa;

import app.invrz.accounts.twofa.contracts.TwoFaRequest;
import app.invrz.accounts.twofa.contracts.TwoFaResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/twofa")
public class TwoFaController {
    
    private final TwoFaService twofaService;

    public TwoFaController(TwoFaService twofaService) {
        this.twofaService = twofaService;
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

}