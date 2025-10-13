package app.invrz.accounts.signup;

import app.invrz.accounts.signup.contracts.SignupRequest;
import app.invrz.accounts.signup.contracts.SignupResponse;
import app.invrz.accounts.signup.model.SignupResult;
import org.springframework.stereotype.Service;

@Service
public class SignupService {

    public SignupResponse signup(SignupRequest request) {
        String username = request.getUsername();
        String password = request.getPassword();

        boolean isValid = (
            ("shivendrasaurav@gmail.com".equals(username) || "7717726255".equals(username)) &&
            "password".equals(password)
        );

        if (!isValid) {
            throw new SignupException("Invalid credentials");
        }

        SignupResult result = new SignupResult(true, true, username, "signup", 900);
        return new SignupResponse(result, "Magic link sent for signup verification.");
    }
}