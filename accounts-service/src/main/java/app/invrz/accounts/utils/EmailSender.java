package app.invrz.accounts.utils;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import app.invrz.accounts.enums.ChallengePurpose;

@Service
public class EmailSender {

    private final JavaMailSender mailSender;

    public EmailSender(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendToEmail(String email, String link, String otp, String purpose) {        
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(email);
            helper.setSubject("Your Invrz Login Link & OTP");
            if (ChallengePurpose.SIGNUP.name().equals(purpose)) {
                helper.setSubject("Welcome to Invrz! Confirm Your Email");
            }
            helper.setText(buildEmailContent(link, otp, purpose), true);
            
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send email to " + email, e);
        }
    }

    public void sendToPhone(String phone, String link, String otp, String purpose) {
        // TODO: Replace with real SMS provider (Twilio, Nexmo, etc.)
        System.out.println("Sending magic link for purpose '" + purpose + "' to phone: " + phone);
        System.out.println("Link: " + link);
        System.out.println("OTP: " + otp);
    }

    private String buildEmailContent(String magicLink, String otp, String purpose) {
        if (magicLink != null && !magicLink.isEmpty()) {
            return """
                <div style="font-family: Arial, sans-serif; font-size: 14px;">
                    <p>Hi,</p>
                    <p>You requested a %s. Click the button below to continue:</p>
                    <p style="text-align: center;">
                        <a href="%s" style="background-color: #0078D4; color: white; padding: 10px 20px; text-decoration: none; border-radius: 5px;">
                            Continue to Invrz
                        </a>
                    </p>
                    <p>This link will expire in 5 minutes.</p>
                    <p>If you didn't request this, please ignore this email.</p>
                    <br>
                    <p>— Invrz Team</p>
                </div>
                """.formatted(purpose, magicLink, otp);
        } else if (otp != null && !otp.isEmpty()) {
            return """
                <div style="font-family: Arial, sans-serif; font-size: 14px;">
                    <p>Hi,</p>
                    <p>Your OTP for %s is:</p>
                    <h2 style="text-align: center; background-color: #f0f0f0; padding: 10px;">%s</h2>
                    <p>This OTP will expire in 5 minutes.</p>
                    <p>If you didn't request this, please ignore this email.</p>
                    <br>
                    <p>— Invrz Team</p>
                </div>
                """.formatted(purpose, otp);
        } else {
            return """
                <div style="font-family: Arial, sans-serif; font-size: 14px;">
                    <p>Hi,</p>
                    <p>You have a new notification regarding your Invrz account for the purpose of %s.</p>
                    <p>Please log in to your account to view the details.</p>
                    <br>
                    <p>— Invrz Team</p>
                </div>
                """.formatted(purpose);
        }
    }
}
