package app.invrz.accounts.twofa;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNAUTHORIZED)
public class TwoFaException extends RuntimeException {
    public TwoFaException(String message) {
        super(message);
    }
}