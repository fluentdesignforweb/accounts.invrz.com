package app.invrz.accounts.login;

import app.invrz.accounts.login.contracts.LoginRequest;
import app.invrz.accounts.login.contracts.LoginResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class LoginController {

    @Autowired
    private final LoginService loginService;

    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        LoginResponse response = loginService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login-passwordless")
    public ResponseEntity<LoginResponse> passwordlesslogin(@RequestBody LoginRequest request) {
        LoginResponse response = loginService.passwordlesslogin(request);
        return ResponseEntity.ok(response);
    }
}