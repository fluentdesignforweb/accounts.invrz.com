package app.invrz.accounts.userpreference;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNAUTHORIZED)
public class UserPreferenceException extends RuntimeException {
    public UserPreferenceException(String message) {
        super(message);
    }
}