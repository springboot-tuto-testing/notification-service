package com.ecommerce.notification;

import com.ecommerce.notification.channel.NotificationChannel;
import com.ecommerce.notification.channel.SendResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final List<NotificationChannel> channels;
    private final NotificationRepository repository;

    public SendResult send(Notification notification) {
        NotificationChannel channel = channels.stream()
                .filter(c -> c.supports(notification.getChannel()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No channel for: " + notification.getChannel()));

        // Persist as PENDING first
        Notification saved = repository.save(notification);

        SendResult result = channel.send(saved);

        saved.setStatus(result.success() ? Notification.NotificationStatus.SENT : Notification.NotificationStatus.FAILED);
        saved.setSentAt(result.success() ? LocalDateTime.now() : null);
        saved.setErrorMessage(result.error());
        repository.save(saved);

        return result;
    }
}
