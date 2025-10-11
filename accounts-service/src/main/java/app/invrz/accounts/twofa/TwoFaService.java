package app.invrz.accounts.twofa;

import app.invrz.accounts.twofa.contracts.TwoFaRequest;
import app.invrz.accounts.twofa.contracts.TwoFaResponse;
import app.invrz.accounts.twofa.model.TwoFaResult;
import org.springframework.stereotype.Service;

@Service
public class TwoFaService {

    public int isValidUsername(String username) {
        // do regex test for email and phone number
        if (username == null) return -1;
        // Email regex (simple version)
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        // Phone number regex (10 digits, can be adjusted for country codes)
        String phoneRegex = "^[0-9]{10}$";

        if(username.matches(emailRegex)){
            // add check to confirm username exists in database
            return 1;
        }
        if(username.matches(phoneRegex)){
            // add check to confirm username exists in database
            return 2;
        }
        return  -1;
    }

    public TwoFaResponse sendMagicLink(TwoFaRequest request){
        String username = request.getUsername();
        int isValidUsername = this.isValidUsername(username);

        if(isValidUsername == 1){
            String message = "Magic link sent to email";
            TwoFaResult result = new TwoFaResult(true, username, message, "email", null, 900);
            return new TwoFaResponse(result, message);
        }
        if(isValidUsername == 1){
            String message = "Magic link sent to phone number";
            TwoFaResult result = new TwoFaResult(true, username, message, "email", null, 900);
            return new TwoFaResponse(result, message);
        }

        String message = "Could not verify username. Recheck your email id or phone number";
        TwoFaResult result = new TwoFaResult(false, username, message, null, null, 900);
        return new TwoFaResponse(result, message);
    }    
    
    public TwoFaResponse verifyMagicLink(TwoFaRequest request){
        // write logic to verify magic link. setup a new helpers or utils class to handle token generation and verification
        // as same logic will be used in other places as well like authorizing api requests

        return null;
    }

}