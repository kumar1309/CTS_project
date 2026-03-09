package com.cts.promoengine.modules.notification.repository;

import com.cts.promoengine.modules.identity.entity.User;
import com.cts.promoengine.modules.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByUserAndStatus(User user, String status);
}

