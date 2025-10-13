package app.invrz.accounts.twofa;

import app.invrz.accounts.twofa.contracts.TwoFaRequest;
import app.invrz.accounts.twofa.contracts.TwoFaResponse;
import app.invrz.accounts.twofa.model.TwoFaResult;
import app.invrz.accounts.utils.Tokenizer;
import app.invrz.accounts.utils.TokenVerificationResult;
import app.invrz.accounts.utils.TokenizerObj;
import org.springframework.stereotype.Service;

@Service
public class TwoFaService {

    // stub — replace with real user repository / DB
    private boolean usernameExists(String username) {
        // Query the DB to check if username exists
        return true;  // for demo
    }

    public int isValidUsername(String username) {
        if (username == null) return -1;
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        String phoneRegex = "^[0-9]{10}$";
        if(username.matches(emailRegex) && usernameExists(username)){
            return 1;
        }
        if(username.matches(phoneRegex) && usernameExists(username)){
            return 2;
        }
        return -1;
    }

    public TwoFaResponse sendMagicLink(TwoFaRequest request) {
        String username = request.getUsername();
        int valid = isValidUsername(username);

        if (valid < 0) {
            String message = "Invalid username (email or phone) or not registered.";
            TwoFaResult res = new TwoFaResult(false, username, message, null, null, 0);
            return new TwoFaResponse(res, message);
        }

        // Generate a magic link token
        // usertype and tokentype come from request or defaults
        String usertype = request.getUsertype();  // optional
        String tokentype = "magic";

        TokenizerObj obj = new TokenizerObj(username, usertype, tokentype, System.currentTimeMillis());
        String magicToken = Tokenizer.generateToken(obj);
        int expires =  Tokenizer.verifyMagicToken(magicToken).getExpiresIn();  // or directly get tokentypemap

        // Send the magic link to user via email/SMS
        if (valid == 1) {
            try{
                sendMagicLinkToEmail(username, magicToken);
            }catch(Exception e){
                String message = "Failed to send magic link to email.";
                TwoFaResult res = new TwoFaResult(false, username, message, null, null, 0);
                return new TwoFaResponse(res, message);
            }
        } else {
            try{
                sendMagicLinkToPhone(username, magicToken);
            }catch(Exception e){
                String message = "Failed to send magic link to email.";
                TwoFaResult res = new TwoFaResult(false, username, message, null, null, 0);
                return new TwoFaResponse(res, message);
            }
        }

        String medium = (valid == 1) ? "email" : "phone";
        String message = "Magic link sent to your " + medium;
        TwoFaResult res = new TwoFaResult(true, username, message, tokentype, magicToken, expires);
        return new TwoFaResponse(res, message);
    }

    public TwoFaResponse verifyMagicLink(String token) {

        if (token == null || token.isEmpty()) {
            String msg = "Token is required.";
            TwoFaResult res = new TwoFaResult(false, null, msg, null, null, 0);
            return new TwoFaResponse(res, msg);
        }

        TokenVerificationResult tv = Tokenizer.verifyMagicToken(token);
        if (!tv.isSuccess()) {
            TwoFaResult res = new TwoFaResult(false, null, tv.getMessage(), null, null, 0);
            return new TwoFaResponse(res, tv.getMessage());
        }

        // Magic link valid, tv contains new auth token
        String authToken = tv.getToken();
        String tokentype = tv.getType();  // e.g. "auth_long"
        String username = tv.getUsername();
        int expiresIn = tv.getExpiresIn();
        String msg = "Magic link verified. Auth token issued.";

        TwoFaResult res = new TwoFaResult(true, username, msg, tokentype, authToken, expiresIn);
        return new TwoFaResponse(res, msg);
    }

    // stubs for sending
    private void sendMagicLinkToEmail(String email, String token) {
        String link = "https://yourdomain.com/verify-magic-link?token=" + token;
        // send email containing that link
    }
    private void sendMagicLinkToPhone(String phone, String token) {
        String link = "https://yourdomain.com/verify-magic-link?token=" + token;
        // send SMS containing that link
    }
}
