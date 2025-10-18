package app.invrz.accounts.utils;

import org.springframework.stereotype.Component;

@Component
public class MagicLinkSender {

    public void sendToEmail(String email, String token, String otp, String purpose) {
        String link = "https://yourdomain.com/verify-magic-link?token=" + token;
        System.out.println("Sending magic link for purpose '" + purpose + "' to email: " + email);
        System.out.println("Link: " + link);

        // Later: call real email service
    }

    public void sendToPhone(String phone, String token, String otp, String purpose) {
        String link = "https://yourdomain.com/verify-magic-link?token=" + token;
        System.out.println("Sending magic link for purpose '" + purpose + "' to phone: " + phone);
        System.out.println("Link: " + link);

        // Later: call real SMS service
    }
    
}
