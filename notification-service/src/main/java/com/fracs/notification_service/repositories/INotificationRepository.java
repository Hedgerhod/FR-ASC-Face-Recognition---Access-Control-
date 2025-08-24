package com.fracs.notification_service.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import vn.edu.fpt.model.entities.Notification;

@Repository
public interface INotificationRepository extends JpaRepository<Notification, Integer> {
}