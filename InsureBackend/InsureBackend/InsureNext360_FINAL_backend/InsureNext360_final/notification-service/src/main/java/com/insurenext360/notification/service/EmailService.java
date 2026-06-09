package com.insurenext360.notification.service;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {
    private final JavaMailSender mailSender;
    @Value("${notification.from-email}")
    private String fromEmail;
    @Value("${notification.from-name}")
    private String fromName;
    @Async
    public void sendEmail(String toEmail, String toName,
            String subject, String htmlBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(
                    message, true, "UTF-8");
            helper.setFrom(fromEmail, fromName);
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(message);
            log.info("Email sent successfully to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}",
                    toEmail, e.getMessage());
            throw new RuntimeException(
                    "Email sending failed: " + e.getMessage());
        }
    }
    public String buildHtmlEmail(String recipientName,
            String subject, String bodyContent) {
        return "<!DOCTYPE html>"
                + "<html><head><meta charset='UTF-8'>"
                + "<style>"
                + "body{font-family:Arial,sans-serif;"
                + "background:#f4f4f4;margin:0;padding:0;}"
                + ".container{max-width:600px;margin:30px auto;"
                + "background:#fff;border-radius:8px;overflow:hidden;"
                + "box-shadow:0 2px 8px rgba(0,0,0,0.1);}"
                + ".header{background:#1a3c6e;color:#fff;padding:24px 32px;}"
                + ".header h1{margin:0;font-size:22px;}"
                + ".header p{margin:4px 0 0;font-size:13px;opacity:0.8;}"
                + ".body{padding:32px;color:#333;line-height:1.6;}"
                + ".body h2{color:#1a3c6e;margin-top:0;}"
                + ".info-box{background:#f0f5ff;border-left:4px solid #1a3c6e;"
                + "padding:16px;border-radius:4px;margin:16px 0;}"
                + ".footer{background:#f4f4f4;padding:16px 32px;"
                + "text-align:center;font-size:12px;color:#888;}"
                + "</style></head>"
                + "<body><div class='container'>"
                + "<div class='header'>"
                + "<h1>InsureNext360</h1>"
                + "<p>Comprehensive Insurance Administration Platform</p>"
                + "</div>"
                + "<div class='body'>"
                + "<h2>Dear "
                + (recipientName != null ? recipientName : "Valued Customer")
                + ",</h2>"
                + "<div class='info-box'>"
                + bodyContent
                + "</div>"
                + "<p>If you have any questions, "
                + "please contact our support team.</p>"
                + "<p>Regards,<br>"
                + "<strong>InsureNext360 Team</strong></p>"
                + "</div>"
                + "<div class='footer'>"
                + "© 2024 InsureNext360. All rights reserved.<br>"
                + "This is an automated notification. "
                + "Please do not reply to this email."
                + "</div>"
                + "</div></body></html>";
    }
}
