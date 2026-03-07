package com.ecommerce.notification.channel;

import com.ecommerce.notification.Notification;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class SmsChannel implements NotificationChannel {

    @Override
    public boolean supports(Notification.ChannelType type) {
        return type == Notification.ChannelType.SMS;
    }

    @Override
    public SendResult send(Notification notification) {
        // Stub — integrate Twilio in the future
        log.info("SMS stub — would send to: {}", notification.getRecipient());
        return new SendResult(true, "sms-stub", null);
    }
}
