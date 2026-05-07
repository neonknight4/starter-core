package com.starter.mail;

import com.starter.config.AppConfig;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public class EmailService {

    private static final Logger LOG = Logger.getLogger(EmailService.class.getName());

    public boolean isConfigured() {
        return AppConfig.getMailHost() != null;
    }

    public void sendWelcomeEmail(String toEmail, String fullName) {
        if (!isConfigured()) {
            return;
        }
        try {
            String body = loadTemplate("welcome.html")
                    .replace("{fullName}", escapeHtml(fullName))
                    .replace("{email}", escapeHtml(toEmail));
            send(toEmail, "Dobrodošli u starter-core", body);
        } catch (Exception ex) {
            LOG.log(Level.WARNING, "Failed to send welcome email to " + toEmail, ex);
        }
    }

    public void sendVerificationEmail(String toEmail, String fullName, String verifyUrl) {
        if (!isConfigured()) {
            return;
        }
        try {
            String body = loadTemplate("verify.html")
                    .replace("{fullName}", escapeHtml(fullName))
                    .replace("{verifyUrl}", escapeHtml(verifyUrl));
            send(toEmail, "Potvrdite vašu email adresu", body);
        } catch (Exception ex) {
            LOG.log(Level.WARNING, "Failed to send verification email to " + toEmail, ex);
        }
    }

    private void send(String toEmail, String subject, String htmlBody) throws MessagingException {
        Session session = buildSession();
        MimeMessage msg = new MimeMessage(session);
        msg.setFrom(new InternetAddress(AppConfig.getMailFrom()));
        msg.setRecipient(Message.RecipientType.TO, new InternetAddress(toEmail));
        msg.setSubject(subject, "UTF-8");
        msg.setContent(htmlBody, "text/html; charset=UTF-8");
        Transport.send(msg);
    }

    private Session buildSession() {
        String host = AppConfig.getMailHost();
        String port = AppConfig.getMailPort();
        String user = AppConfig.getMailUser();
        String password = AppConfig.getMailPassword();
        boolean tls = !"false".equalsIgnoreCase(AppConfig.getMailTls());

        Properties props = new Properties();
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", port != null ? port : "587");
        props.put("mail.smtp.auth", user != null ? "true" : "false");
        if (tls) {
            props.put("mail.smtp.starttls.enable", "true");
        }

        if (user != null) {
            return Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(user, password);
                }
            });
        }
        return Session.getInstance(props);
    }

    private String loadTemplate(String name) throws IOException {
        String path = "/WEB-INF/mail-templates/" + name;
        try (InputStream in = getClass().getResourceAsStream(path)) {
            if (in == null) {
                return "<p>Pozdrav {fullName}, dobrodošli!</p>";
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private String escapeHtml(String input) {
        if (input == null) return "";
        return input.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                    .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
