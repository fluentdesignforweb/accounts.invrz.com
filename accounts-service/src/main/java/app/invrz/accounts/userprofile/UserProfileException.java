package app.invrz.accounts.userprofile;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNAUTHORIZED)
public class UserProfileException extends RuntimeException {
    public UserProfileException(String message) {
        super(message);
    }
}