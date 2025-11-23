package app.invrz.accounts.utils;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

@Component
public class MagicLinkSender {

    private final JavaMailSender mailSender;

    public MagicLinkSender(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendToEmail(String email, String token, String otp, String purpose) {
        String purposereferer = "";

        if (purpose != null && purpose.startsWith("passwordlesslogin")) {
            // remove the prefix "passwordlesslogin" safely
            purposereferer = purpose.substring("passwordlesslogin".length());
        }

        String link;
        if ("setpassword".equals(purposereferer)) {
            link = "http://localhost:5173/verifytwofa/" + token + "/setpassword";
        } else if("reset-password".equals(purposereferer)) {
            link = "http://localhost:5173/verifytwofa/" + token + "/reset-password";
        } else {
            link = "http://localhost:5173/verifytwofa/" + token;
        }
                
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(email);
            helper.setSubject("Your Invrz Login Link & OTP");
            helper.setText(buildEmailContent(link, otp, purpose), true);

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send email to " + email, e);
        }
    }

    public void sendToPhone(String phone, String token, String otp, String purpose) {
        String purposereferer = "";

        if (purpose != null && purpose.startsWith("passwordlesslogin")) {
            // remove the prefix "passwordlesslogin" safely
            purposereferer = purpose.substring("passwordlesslogin".length());
        }

        String link;
        if ("reset-password".equals(purposereferer)) {
            link = "http://localhost:5173/verifytwofa/" + token + "/reset-password";
        } else {
            link = "http://localhost:5173/verifytwofa/" + token;
        }

        // Stub: In the future, plug in Twilio, Nexmo, etc.
        System.out.println("Sending magic link for purpose '" + purpose + "' to phone: " + phone);
        System.out.println("Link: " + link);
        System.out.println("OTP: " + otp);
    }

    private String buildEmailContent(String magicLink, String otp, String purpose) {
        return """
            <div style="font-family: Arial, sans-serif; font-size: 14px;">
                <p>Hi,</p>
                <p>You requested a %s. Click the button below to continue:</p>
                <p style="text-align: center;">
                    <a href="%s" style="background-color: #0078D4; color: white; padding: 10px 20px; text-decoration: none; border-radius: 5px;">
                        Continue to Invrz
                    </a>
                </p>
                <p>Or use this One-Time Password (OTP):</p>
                <p style="font-size: 18px; font-weight: bold; text-align: center;">%s</p>
                <p>This link and OTP will expire in 5 minutes.</p>
                <p>If you didn’t request this, please ignore this email.</p>
                <br>
                <p>— Invrz Team</p>
            </div>
            """.formatted(purpose, magicLink, otp);
    }
}
