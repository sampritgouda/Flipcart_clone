package com.sam.flipcart.services;

import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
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

    @Value("${email.api.key:}")
    private String emailApiKey;

    @Value("${email.api.provider:resend}")
    private String emailApiProvider;

    private boolean sendViaHttpApi(String toEmail, String subject, String htmlBody) {
        if (emailApiKey == null || emailApiKey.trim().isEmpty()) {
            return false;
        }

        try {
            HttpClient client = HttpClient.newHttpClient();
            String jsonPayload;
            HttpRequest request;

            String safeSubject = escapeJson(subject);
            String safeHtml = escapeJson(htmlBody);

            if ("brevo".equalsIgnoreCase(emailApiProvider)) {
                jsonPayload = String.format(
                    "{\"sender\":{\"name\":\"ShowCart\",\"email\":\"%s\"},\"to\":[{\"email\":\"%s\"}],\"subject\":\"%s\",\"htmlContent\":\"%s\"}",
                    mailUsername, toEmail, safeSubject, safeHtml
                );
                request = HttpRequest.newBuilder()
                        .uri(URI.create("https://api.brevo.com/v3/smtp/email"))
                        .header("api-key", emailApiKey)
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                        .build();
            } else {
                jsonPayload = String.format(
                    "{\"from\":\"ShowCart <onboarding@resend.dev>\",\"to\":[\"%s\"],\"subject\":\"%s\",\"html\":\"%s\"}",
                    toEmail, safeSubject, safeHtml
                );
                request = HttpRequest.newBuilder()
                        .uri(URI.create("https://api.resend.com/emails"))
                        .header("Authorization", "Bearer " + emailApiKey)
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                        .build();
            }

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                System.out.println("Email sent successfully via HTTP API (" + emailApiProvider + ").");
                return true;
            } else {
                System.err.println("HTTP Email API returned status " + response.statusCode() + ": " + response.body());
                return false;
            }
        } catch (Exception e) {
            System.err.println("Failed to send email via HTTP API: " + e.getMessage());
            return false;
        }
    }

    private String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\b", "\\b")
                   .replace("\f", "\\f")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }

    private Session createSmtpSession(String port) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");
        props.put("mail.smtp.connectiontimeout", "4000"); // 4 seconds timeout
        props.put("mail.smtp.timeout", "4000");
        props.put("mail.smtp.writetimeout", "4000");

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

    private boolean sendMessageWithFallback(MimeMessagePreparer preparer) {
        String primaryPort = mailPort != null && !mailPort.isEmpty() ? mailPort : "465";
        String fallbackPort = "465".equals(primaryPort) ? "587" : "465";

        try {
            Session session = createSmtpSession(primaryPort);
            MimeMessage message = new MimeMessage(session);
            preparer.prepare(message);
            Transport.send(message);
            System.out.println("Email sent successfully using SMTP port " + primaryPort + ".");
            return true;
        } catch (Exception e) {
            System.err.println("Failed on SMTP port " + primaryPort + ": " + e.getMessage() + ". Retrying port " + fallbackPort + "...");
            try {
                Session fallbackSession = createSmtpSession(fallbackPort);
                MimeMessage fallbackMessage = new MimeMessage(fallbackSession);
                preparer.prepare(fallbackMessage);
                Transport.send(fallbackMessage);
                System.out.println("Email sent successfully using SMTP fallback port " + fallbackPort + ".");
                return true;
            } catch (Exception fallbackEx) {
                System.err.println("SMTP blocked on ports " + primaryPort + " and " + fallbackPort + ": " + fallbackEx.getMessage());
                return false;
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

            String subject = "Your OTP Code - ShowCart Signup";
            String htmlContent = "<html><body>" +
                    "<h2>ShowCart Signup Verification</h2>" +
                    "<p>Hello,</p>" +
                    "<p>Your One-Time Password (OTP) is:</p>" +
                    "<h3 style='color:blue;'>" + currentOtp + "</h3>" +
                    "<p>This OTP is valid for 10 minutes.</p>" +
                    "<p>If you didn't request this, please ignore this email.</p>" +
                    "<br><p>Thanks,<br>ShowCart Team</p>" +
                    "</body></html>";

            boolean sent = sendViaHttpApi(email, subject, htmlContent);

            if (!sent) {
                sent = sendMessageWithFallback((message) -> {
                    message.setFrom(new InternetAddress(mailUsername, "showcart"));
                    message.addRecipient(Message.RecipientType.TO, new InternetAddress(email));
                    message.setSubject(subject);
                    message.setContent(htmlContent, "text/html");
                });
            }

            if (!sent) {
                System.out.println("\n=======================================================");
                System.out.println(" [DEV FALLBACK] OTP FOR " + email + " IS: " + currentOtp);
                System.out.println("=======================================================\n");
            }
        }

        return otpValue;
    }

    public void sendDeliveryAgentConfirmation(String email, String agentName) {
        if (email != null && !email.trim().isEmpty()) {
            String subject = "Welcome to Flipcart - Delivery Agent Confirmation";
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

            boolean sent = sendViaHttpApi(email, subject, htmlContent);

            if (!sent) {
                sendMessageWithFallback((message) -> {
                    message.setFrom(new InternetAddress(mailUsername, "Flipcart Team"));
                    message.addRecipient(Message.RecipientType.TO, new InternetAddress(email));
                    message.setSubject(subject);
                    message.setContent(htmlContent, "text/html");
                });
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

            String subject = "Your OTP Code - ShowCart Order";
            String htmlContent = "<html><body>" +
                    "<h2>ShowCart - " + sub +" Verification</h2>" +
                    "<p>Dear Customer,</p>" +
                    "<p>Please confirm your order " + sub +" with the following OTP:</p>" +
                    "<h3 style='color:#2e63e7; font-size:24px;'>" + currentOtp + "</h3>" +
                    "<p>This OTP is valid for 10 minutes.</p>" +
                    "<p>If you didn't request this "+ sub +", please contact our support team.</p>" +
                    "<br><p>Thanks,<br>ShowCart Team</p>" +
                    "</body></html>";

            boolean sent = sendViaHttpApi(email, subject, htmlContent);

            if (!sent) {
                sent = sendMessageWithFallback((message) -> {
                    message.setFrom(new InternetAddress(mailUsername, "showcart"));
                    message.addRecipient(Message.RecipientType.TO, new InternetAddress(email));
                    message.setSubject(subject);
                    message.setContent(htmlContent, "text/html");
                });
            }

            if (!sent) {
                System.out.println("\n=======================================================");
                System.out.println(" [DEV FALLBACK] DELIVERY OTP FOR " + email + " IS: " + currentOtp);
                System.out.println("=======================================================\n");
            }
        }

        return otpValue;
    }
}