package com.cts.promoengine.modules.notification.service;

import com.cts.promoengine.modules.identity.entity.User;
import com.cts.promoengine.modules.notification.entity.Notification;
import com.cts.promoengine.modules.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public void notify(User user, String category, String message) {
        Notification notification = Notification.builder()
                .user(user)
                .category(category)
                .message(message)
                .status("UNREAD")
                .createdDate(LocalDateTime.now())
                .build();
        notificationRepository.save(notification);
        log.info("Notification sent to {}: {}", user.getEmail(), message);
    }

    public List<Notification> unreadFor(User user) {
        return notificationRepository.findByUserAndStatus(user, "UNREAD");
    }
}

