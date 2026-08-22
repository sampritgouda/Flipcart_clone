package com.sam.flipcart.services;

import java.io.UnsupportedEncodingException;
import java.util.Properties;
import java.util.Random;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Value("${spring.mail.username:samprit7019@gmail.com}")
    private String mailUsername;

    @Value("${spring.mail.password:iesadrgzwbbacgks}")
    private String mailPassword;

    @Value("${spring.mail.port:465}")
    private String mailPort;

    private Session createSmtpSession(String port) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");
        props.put("mail.smtp.connectiontimeout", "5000"); // 5 seconds timeout
        props.put("mail.smtp.timeout", "5000");
        props.put("mail.smtp.writetimeout", "5000");

        if ("465".equals(port)) {
            props.put("mail.smtp.ssl.enable", "true");
            props.put("mail.smtp.port", "465");
            props.put("mail.smtp.socketFactory.port", "465");
            props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
        } else {
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.starttls.required", "true");
            props.put("mail.smtp.ssl.protocols", "TLSv1.2");
            props.put("mail.smtp.port", "587");
        }

        return Session.getInstance(props, new jakarta.mail.Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(mailUsername, mailPassword);
            }
        });
    }

    private void sendMessageWithFallback(MimeMessagePreparer preparer) throws MessagingException, UnsupportedEncodingException {
        // Try configured port first (default 465), fallback to 587 if timeout occurs
        String primaryPort = mailPort != null && !mailPort.isEmpty() ? mailPort : "465";
        String fallbackPort = "465".equals(primaryPort) ? "587" : "465";

        try {
            Session session = createSmtpSession(primaryPort);
            MimeMessage message = new MimeMessage(session);
            preparer.prepare(message);
            Transport.send(message);
            System.out.println("Email sent successfully using port " + primaryPort + ".");
        } catch (MessagingException e) {
            System.err.println("Failed on port " + primaryPort + ": " + e.getMessage() + ". Retrying on port " + fallbackPort + "...");
            try {
                Session fallbackSession = createSmtpSession(fallbackPort);
                MimeMessage fallbackMessage = new MimeMessage(fallbackSession);
                preparer.prepare(fallbackMessage);
                Transport.send(fallbackMessage);
                System.out.println("Email sent successfully using fallback port " + fallbackPort + ".");
            } catch (MessagingException fallbackEx) {
                throw fallbackEx;
            }
        }
    }

    @FunctionalInterface
    private interface MimeMessagePreparer {
        void prepare(MimeMessage message) throws MessagingException, UnsupportedEncodingException;
    }

    public int sendOTP(String email) {
        int otpValue = 0;

        if (email != null && !email.trim().isEmpty()) {
            Random rand = new Random();
            otpValue = 100000 + rand.nextInt(900000);
            final int currentOtp = otpValue;

            try {
                sendMessageWithFallback((message) -> {
                    message.setFrom(new InternetAddress(mailUsername, "showcart"));
                    message.addRecipient(Message.RecipientType.TO, new InternetAddress(email));
                    message.setSubject("Your OTP Code - ShowCart Signup");
                    message.setContent(
                        "<html>" +
                            "<body>" +
                            "<h2>ShowCart Signup Verification</h2>" +
                            "<p>Hello,</p>" +
                            "<p>Your One-Time Password (OTP) is:</p>" +
                            "<h3 style='color:blue;'>" + currentOtp + "</h3>" +
                            "<p>This OTP is valid for 10 minutes.</p>" +
                            "<p>If you didn't request this, please ignore this email.</p>" +
                            "<br><p>Thanks,<br>ShowCart Team</p>" +
                            "</body>" +
                        "</html>",
                        "text/html"
                    );
                });
            } catch (MessagingException | UnsupportedEncodingException e) {
                e.printStackTrace();
                throw new RuntimeException("Failed to send OTP email: " + e.getMessage(), e);
            }
        }

        return otpValue;
    }

    public void sendDeliveryAgentConfirmation(String email, String agentName) {
        if (email != null && !email.trim().isEmpty()) {
            try {
                sendMessageWithFallback((message) -> {
                    message.setFrom(new InternetAddress(mailUsername, "Flipcart Team"));
                    message.addRecipient(Message.RecipientType.TO, new InternetAddress(email));
                    message.setSubject("Welcome to Flipcart - Delivery Agent Confirmation");

                    String htmlContent = "<html><body>" +
                            "<h3 style='color:green;'>Congratulations " + agentName + "!</h3>" +
                            "<p>We are excited to inform you that you have been successfully added as a <strong>Delivery Agent</strong> at <b>Flipcart</b>.</p>" +
                            "<ul>" +
                            "<li>You are now part of one of the fastest growing e-commerce platforms.</li>" +
                            "<li>Your job is to deliver happiness to our customers, one order at a time.</li>" +
                            "<li>Use your login credentials to access your dashboard and start accepting orders.</li>" +
                            "</ul>" +
                            "<p>We wish you all the best for your new journey with Flipcart.</p>" +
                            "<br><p>Warm regards,<br>Flipcart Team</p>" +
                            "</body></html>";

                    message.setContent(htmlContent, "text/html");
                });
            } catch (MessagingException | UnsupportedEncodingException e) {
                e.printStackTrace();
                throw new RuntimeException("Failed to send delivery agent confirmation email: " + e.getMessage(), e);
            }
        }
    }

    public int sendDeliveryotp(String email, String option) {
        int otpValue = 0;

        String sub = "DELIVER".equals(option) ? "delivery" : "cancel";
        if (email != null && !email.trim().isEmpty()) {
            Random rand = new Random();
            otpValue = 100000 + rand.nextInt(900000);
            final int currentOtp = otpValue;

            try {
                sendMessageWithFallback((message) -> {
                    message.setFrom(new InternetAddress(mailUsername, "showcart"));
                    message.addRecipient(Message.RecipientType.TO, new InternetAddress(email));
                    message.setSubject("Your OTP Code - ShowCart Order");

                    message.setContent(
                        "<html><body>" +
                                "<h2>ShowCart - " + sub +" Verification</h2>" +
                                "<p>Dear Customer,</p>" +
                                "<p>Please confirm your order " + sub +" with the following OTP:</p>" +
                                "<h3 style='color:#2e63e7; font-size:24px;'>" + currentOtp + "</h3>" +
                                "<p>This OTP is valid for 10 minutes.</p>" +
                                "<p>If you didn't request this "+ sub +", please contact our support team.</p>" +
                                "<br><p>Thanks,<br>ShowCart Team</p>" +
                        "</body></html>",
                        "text/html"
                    );
                });
            } catch (MessagingException | UnsupportedEncodingException e) {
                e.printStackTrace();
                throw new RuntimeException("Failed to send OTP email: " + e.getMessage(), e);
            }
        }

        return otpValue;
    }
    
    
    
    
}