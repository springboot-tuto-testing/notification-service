package com.ecommerce.notification.channel;

import com.ecommerce.notification.Notification;

public record SendResult(boolean success, String messageId, String error) {}
