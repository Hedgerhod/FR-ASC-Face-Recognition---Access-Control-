package com.fracs.notification_service.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    /**
     * Send an email with HTML content
     * 
     * @param to          recipient email address
     * @param subject     email subject
     * @param htmlContent email body in HTML format
     * @throws MessagingException if there's an error sending the email
     */
    public void sendHtmlEmail(String to, String subject, String htmlContent) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlContent, true); // true indicates HTML content

        mailSender.send(message);
    }

    /**
     * Send notification email with predefined template
     * 
     * @param to               recipient email address
     * @param title            notification title
     * @param content          notification content
     * @param notificationType type of notification
     * @throws MessagingException if there's an error sending the email
     */
    public void sendNotificationEmail(String to, String title, String content, String notificationType)
            throws MessagingException {
        String htmlContent = buildNotificationEmailTemplate(title, content, notificationType);
        sendHtmlEmail(to, title, htmlContent);
    }

    /**
     * Build HTML email template for notifications
     */
    private String buildNotificationEmailTemplate(String title, String content, String notificationType) {
        String backgroundColor = getBackgroundColorByType(notificationType);
        String iconEmoji = getIconByType(notificationType);

        // Format content for better HTML display
        String formattedContent = formatContentForHtml(content);

        return String.format(
                "<div style='font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px;'>" +
                        "  <div style='background-color: %s; padding: 20px; border-radius: 10px; margin-bottom: 20px;'>"
                        +
                        "    <h2 style='color: white; margin: 0; text-align: center;'>%s %s</h2>" +
                        "  </div>" +
                        "  <div style='background-color: #f9f9f9; padding: 20px; border-radius: 8px; border-left: 4px solid %s;'>"
                        +
                        "    <div style='color: #333; font-size: 16px; line-height: 1.6;'>%s</div>" +
                        "  </div>" +
                        "  <div style='margin-top: 30px; padding: 15px; background-color: #e8f4fd; border-radius: 5px;'>"
                        +
                        "    <p style='color: #666; font-size: 14px; margin: 0; text-align: center;'>" +
                        "      <strong>FR-ACS Notification System</strong><br>" +
                        "      You received this email because there is a new notification in the FR-ACS system.<br>" +
                        "      Please log in to the system to view details." +
                        "    </p>" +
                        "  </div>" +
                        "  <div style='margin-top: 20px; text-align: center; color: #999; font-size: 12px;'>" +
                        "    <p>© 2025 FR-ACS System. All rights reserved.</p>" +
                        "  </div>" +
                        "</div>",
                backgroundColor, iconEmoji, title, backgroundColor, formattedContent);
    }

    /**
     * Format plain text content for proper HTML display
     * Handles line breaks, multiple spaces, and special formatting
     */
    private String formatContentForHtml(String content) {
        if (content == null) {
            return "";
        }

        // Convert line breaks to HTML breaks
        String formatted = content.replace("\n", "<br>");

        // Convert double line breaks to paragraphs for better spacing
        formatted = formatted.replace("<br><br>", "</p><p style='margin: 10px 0;'>");

        // Wrap content in paragraph tags if it contains paragraph breaks
        if (formatted.contains("</p><p")) {
            formatted = "<p style='margin: 10px 0;'>" + formatted + "</p>";
        }

        // Preserve multiple spaces (though this is rare in email content)
        formatted = formatted.replace("  ", "&nbsp;&nbsp;");

        return formatted;
    }

    /**
     * Get background color based on notification type
     */
    private String getBackgroundColorByType(String notificationType) {
        switch (notificationType.toUpperCase()) {
            case "SUPPORT_REQUEST_CREATED":
            case "SUPPORT_REQUEST_REPLIED":
                return "#4CAF50"; // Green
            case "SUPPORT_REQUEST_STATUS_CHANGED":
                return "#2196F3"; // Blue
            case "ACCESS_GRANTED":
                return "#4CAF50"; // Green
            case "ACCESS_DENIED":
                return "#F44336"; // Red
            case "PAYMENT_SUCCESS":
                return "#4CAF50"; // Green
            case "PAYMENT_FAILED":
                return "#F44336"; // Red
            case "PACKAGE_EXPIRED":
                return "#FF9800"; // Orange
            case "SECURITY_ALERT":
                return "#F44336"; // Red
            case "SYSTEM_MAINTENANCE":
                return "#9C27B0"; // Purple
            case "ACCOUNT_CREATED":
            case "EMAIL":
                return "#2196F3"; // Blue for general emails
            default:
                return "#607D8B"; // Blue Grey
        }
    }

    /**
     * Get icon emoji based on notification type
     */
    private String getIconByType(String notificationType) {
        switch (notificationType.toUpperCase()) {
            case "SUPPORT_REQUEST_CREATED":
            case "SUPPORT_REQUEST_REPLIED":
                return "💬";
            case "SUPPORT_REQUEST_STATUS_CHANGED":
                return "📋";
            case "ACCESS_GRANTED":
                return "✅";
            case "ACCESS_DENIED":
                return "❌";
            case "PAYMENT_SUCCESS":
                return "💳";
            case "PAYMENT_FAILED":
                return "⚠️";
            case "PACKAGE_EXPIRED":
                return "⏰";
            case "SECURITY_ALERT":
                return "🚨";
            case "SYSTEM_MAINTENANCE":
                return "🔧";
            case "ACCOUNT_CREATED":
                return "👤";
            case "EMAIL":
                return "📧";
            default:
                return "📢";
        }
    }
}
