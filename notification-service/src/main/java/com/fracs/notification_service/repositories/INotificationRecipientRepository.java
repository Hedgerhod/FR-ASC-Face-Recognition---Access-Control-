package com.fracs.notification_service.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.edu.fpt.model.entities.NotificationRecipient;
import vn.edu.fpt.model.entities.User;
import java.util.List;

@Repository
public interface INotificationRecipientRepository extends JpaRepository<NotificationRecipient, Integer> {
    List<NotificationRecipient> findByRecipientID(User user);
    List<NotificationRecipient> findByRecipientIDAndIsRead(User user, boolean isRead);
    Long countByRecipientIDAndIsRead(User user, boolean isRead);
    void deleteByNotificationID_IdAndRecipientID(Integer notificationId, User user);
    
    @Query("SELECT nr FROM NotificationRecipient nr " +
           "JOIN FETCH nr.notificationID n " +
           "JOIN FETCH n.notificationTypeID nt " +
           "WHERE nr.recipientID = :user " +
           "ORDER BY n.createdAt DESC")
    Page<NotificationRecipient> findByRecipientIDOrderByCreatedAtDesc(@Param("user") User user, Pageable pageable);
} 