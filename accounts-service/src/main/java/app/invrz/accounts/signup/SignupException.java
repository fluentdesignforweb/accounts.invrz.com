package app.invrz.accounts.signup;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNAUTHORIZED)
public class SignupException extends RuntimeException {
    public SignupException(String message) {
        super(message);
    }
}