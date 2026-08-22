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

    public int sendOTP(String email) {
        int otpValue = 0;

        if (email != null && !email.trim().isEmpty()) {
            // Generate 6-digit OTP
            Random rand = new Random();
            otpValue = 100000 + rand.nextInt(900000);

     
            // SMTP configuration
            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", "smtp.gmail.com");
            props.put("mail.smtp.port", "587");

            Session session = Session.getInstance(props, new jakarta.mail.Authenticator() {
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(mailUsername, mailPassword);
                }
            });

            try {
                MimeMessage message = new MimeMessage(session);
                message.setFrom(new InternetAddress(mailUsername, "showcart"));
                message.addRecipient(Message.RecipientType.TO, new InternetAddress(email));
                message.setSubject("Your OTP Code - ShowCart Signup");

                message.setContent(
                    "<html>" +
                        "<body>" +
                        "<h2>ShowCart Signup Verification</h2>" +
                        "<p>Hello,</p>" +
                        "<p>Your One-Time Password (OTP) is:</p>" +
                        "<h3 style='color:blue;'>" + otpValue + "</h3>" +
                        "<p>This OTP is valid for 10 minutes.</p>" +
                        "<p>If you didn't request this, please ignore this email.</p>" +
                        "<br><p>Thanks,<br>ShowCart Team</p>" +
                        "</body>" +
                    "</html>",
                    "text/html"
                );

                Transport.send(message);
                System.out.println("OTP email sent successfully.");
            } catch (MessagingException | UnsupportedEncodingException e) {
                e.printStackTrace();
                throw new RuntimeException("Failed to send OTP email", e);
            }
        }

        return otpValue;
    }
    
    
    
    
    
    
    public void sendDeliveryAgentConfirmation(String email, String agentName) {
        if (email != null && !email.trim().isEmpty()) {
            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", "smtp.gmail.com");
            props.put("mail.smtp.port", "587");

            Session session = Session.getInstance(props, new jakarta.mail.Authenticator() {
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(mailUsername, mailPassword);
                }
            });

            try {
                MimeMessage message = new MimeMessage(session);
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

                Transport.send(message);
                System.out.println("Delivery agent confirmation email sent successfully.");
            } catch (MessagingException | UnsupportedEncodingException e) {
                e.printStackTrace();
                throw new RuntimeException("Failed to send delivery agent confirmation email", e);
            }
        }
    }
    
    
    public int sendDeliveryotp(String email,String option) {
        int otpValue = 0;

        String sub = option.equals("DELIVER") ? "delivery" : "cancel";
        if (email != null && !email.trim().isEmpty()) {
            // Generate 6-digit OTP
            Random rand = new Random();
            otpValue = 100000 + rand.nextInt(900000);

     
            // SMTP configuration
            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", "smtp.gmail.com");
            props.put("mail.smtp.port", "587");

            Session session = Session.getInstance(props, new jakarta.mail.Authenticator() {
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(mailUsername, mailPassword);
                }
            });

            try {
                MimeMessage message = new MimeMessage(session);
                message.setFrom(new InternetAddress(mailUsername, "showcart"));
                message.addRecipient(Message.RecipientType.TO, new InternetAddress(email));
                message.setSubject("Your OTP Code - ShowCart Order");

                message.setContent(
                		"<html><body>" +
                                "<h2>ShowCart - " + sub +" Verification</h2>" +
                                "<p>Dear Customer,</p>" +
                                "<p>Please confirm your order " +sub +"  with the following OTP:</p>" +
                                "<h3 style='color:#2e63e7; font-size:24px;'>" + otpValue + "</h3>" +
                                "<p>This OTP is valid for 10 minutes.</p>" +
                                "<p>If you didn't request this "+sub+"  , please contact our support team.</p>" +
                                "<br><p>Thanks,<br>ShowCart Team</p>" +
                        "</body></html>",
                    "text/html"
                );

                Transport.send(message);
                System.out.println("OTP email sent successfully.");
            } catch (MessagingException | UnsupportedEncodingException e) {
                e.printStackTrace();
                throw new RuntimeException("Failed to send OTP email", e);
            }
        }

        return otpValue;
    }
    
    
    
    
}