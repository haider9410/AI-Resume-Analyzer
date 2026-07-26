package com.ai.Resume.analyser.mail;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
public class mailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private TemplateEngine templateEngine;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public void sentVerifyOtp(String username, String email, String otp) throws MessagingException {
        String toEmail = email.substring(0, 1) + "*********" + email.substring(email.indexOf("@"));
        Context context = new Context();
        context.setVariable("username", username);
        context.setVariable("email", toEmail);
        context.setVariable("otp", otp);

        String msg = templateEngine.process("verify-otp", context);

        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
        helper.setFrom(fromEmail);
        helper.setTo(email);
        helper.setSubject("Email verification OTP");
        helper.setText(msg, true);

        try {
            mailSender.send(mimeMessage);
            System.out.println("Email successfully sent to: " + email);
        } catch (Exception e) {
            System.out.println("Failed to send email. Error: " + e.getMessage());
        }
    }

    public void sentResetOtp(String username, String email, String otp) throws MessagingException {
        String toEmail = email.substring(0, 1) + "*********" + email.substring(email.indexOf("@"));
        Context context = new Context();
        context.setVariable("username", username);
        context.setVariable("email", toEmail);
        context.setVariable("otp", otp);

        String msg = templateEngine.process("reset-otp", context);

        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
        helper.setFrom(fromEmail);
        helper.setTo(email);
        helper.setSubject("Reset password OTP");
        helper.setText(msg, true);

        try {
            mailSender.send(mimeMessage);
            System.out.println("Email successfully sent to: " + email);
        } catch (Exception e) {
            System.out.println("Failed to send email. Error: " + e.getMessage());
        }
    }
}
