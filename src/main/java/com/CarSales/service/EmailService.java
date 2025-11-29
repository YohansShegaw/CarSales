package com.CarSales.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendPasswordResetEmail(String to, String token) {
        String resetUrl = "https://carsales.swingsignalpro.com/reset-password?token=" + token;
        String subject = "Reset Your Password for CarSales";
        String body = "You are receiving this email because a password reset request was initiated for your account.\n\n"
                + "Please click the link below to reset your password:\n"
                + resetUrl + "\n\n"
                + "If you did not request this, please ignore this email. This link will expire in 1 hour.";

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);

        mailSender.send(message);
    }
}
