package com.fracs.notification_service.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.fpt.model.entities.NotificationType;

public interface INotificationTypeRepository extends JpaRepository<NotificationType, Integer> {
    NotificationType findByName(String name);
} 