package app.invrz.accounts.login;

import app.invrz.accounts.login.contracts.LoginRequest;
import app.invrz.accounts.login.contracts.LoginResponse;
import app.invrz.accounts.login.model.LoginResult;
import org.springframework.stereotype.Service;

@Service
public class LoginService {

    public LoginResponse login(LoginRequest request) {
        String username = request.getUsername();
        String password = request.getPassword();

        boolean isValid = (
            ("shivendrasaurav@gmail.com".equals(username) || "7717726255".equals(username)) &&
            "password".equals(password)
        );

        if (!isValid) {
            throw new LoginException("Invalid credentials");
        }

        LoginResult result = new LoginResult(true, true, username, "login", 900);
        return new LoginResponse(result, "Magic link sent for login verification.");
    }
}