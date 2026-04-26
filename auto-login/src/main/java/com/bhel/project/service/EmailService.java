package com.bhel.project.service;

import com.bhel.project.dto.SessionLogRequest;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Sends the optional logout activity email.
 */
@Service
public class EmailService {

    private static final Logger LOGGER = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender javaMailSender;

    @Value("${spring.mail.username}")
    private String mailUsername;

    @Value("${app.mail.activity.enabled:true}")
    private boolean activityMailEnabled;

    public EmailService(JavaMailSender javaMailSender) {
        this.javaMailSender = javaMailSender;
    }

    /**
     * Skips delivery safely when SMTP is not configured so the demo can still run locally.
     */
    public boolean sendActivityReport(SessionLogRequest request) {
        String recipientEmail = resolveRecipientEmail(request);

        if (!activityMailEnabled || !smtpConfigured() || recipientEmail == null || recipientEmail.isBlank()) {
            LOGGER.warn("Skipping activity email for {} because SMTP is not configured or no recipient email was found.",
                    request.getUsername());
            return false;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(mailUsername);
            message.setTo(recipientEmail);
            message.setSubject("Login Activity Report - BHEL System");
            message.setText(buildEmailBody(request));
            javaMailSender.send(message);
            return true;
        } catch (Exception exception) {
            LOGGER.error("Failed to send activity email for {}", request.getUsername(), exception);
            return false;
        }
    }

    /**
     * Treats the placeholder username as "mail disabled" to avoid noisy local failures.
     */
    private boolean smtpConfigured() {
        return mailUsername != null
                && !mailUsername.isBlank()
                && !mailUsername.contains("your-email@gmail.com");
    }

    /**
     * Prefers an explicit email from the request but can fall back to the demo BHEL naming convention.
     */
    private String resolveRecipientEmail(SessionLogRequest request) {
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            return request.getEmail();
        }

        if (request.getUsername() == null || request.getUsername().isBlank()) {
            return null;
        }

        return request.getUsername().trim().toLowerCase() + "@bhel.co.in";
    }

    /**
     * Builds a plain-text summary that mirrors the user's module navigation.
     */
    private String buildEmailBody(SessionLogRequest request) {
        String systemsAccessed = formatSystems(request.getPagesVisited());
        return """
                Hello %s,

                Login Details:
                -----------------------------------
                Username: %s
                Login Time: %s
                Logout Time: %s
                Session Duration: %s

                Systems Accessed:
                %s

                If this was not you, contact admin.
                """.formatted(
                request.getUsername(),
                request.getUsername(),
                request.getLoginTime(),
                request.getLogoutTime(),
                request.getDuration(),
                systemsAccessed
        );
    }

    /**
     * Formats the visited-page list as a mail-friendly bullet list.
     */
    private String formatSystems(List<String> pagesVisited) {
        if (pagesVisited == null || pagesVisited.isEmpty()) {
            return "- Dashboard";
        }

        return pagesVisited.stream()
                .map(page -> "- " + page)
                .reduce((left, right) -> left + System.lineSeparator() + right)
                .orElse("- Dashboard");
    }
}
