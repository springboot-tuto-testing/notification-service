package com.ecommerce.notification.channel;

import com.ecommerce.notification.Notification;

public interface NotificationChannel {
    SendResult send(Notification notification);
    boolean supports(Notification.ChannelType type);
}
