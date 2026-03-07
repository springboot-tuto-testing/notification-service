package com.ecommerce.notification.channel;

import com.ecommerce.notification.Notification;
import com.ecommerce.notification.template.TemplateService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class EmailChannel implements NotificationChannel {

    private final JavaMailSender mailSender;
    private final TemplateService templateService;

    @Override
    public boolean supports(Notification.ChannelType type) {
        return type == Notification.ChannelType.EMAIL;
    }

    @Override
    public SendResult send(Notification notification) {
        try {
            String html = templateService.render(notification.getTemplateId(), notification.getVariables());

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(notification.getRecipient());
            helper.setSubject(notification.getSubject());
            helper.setText(html, true);
            helper.setFrom("noreply@ecommerce.com");

            mailSender.send(message);
            log.info("Email sent to: {} subject: {}", notification.getRecipient(), notification.getSubject());
            return new SendResult(true, notification.getId() != null ? notification.getId().toString() : null, null);

        } catch (MessagingException e) {
            log.error("Failed to send email to {}: {}", notification.getRecipient(), e.getMessage());
            return new SendResult(false, null, e.getMessage());
        }
    }
}
