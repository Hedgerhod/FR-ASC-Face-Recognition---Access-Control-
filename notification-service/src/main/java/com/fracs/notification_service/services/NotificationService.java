package com.fracs.notification_service.services;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fracs.notification_service.dtos.NotificationDTO;
import com.fracs.notification_service.repositories.INotificationRecipientRepository;
import com.fracs.notification_service.repositories.INotificationRepository;
import com.fracs.notification_service.repositories.INotificationTypeRepository;
import com.fracs.notification_service.repositories.IUserRepository;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.dtos.NotificationMessage;
import vn.edu.fpt.model.entities.Notification;
import vn.edu.fpt.model.entities.NotificationRecipient;
import vn.edu.fpt.model.entities.NotificationType;
import vn.edu.fpt.model.entities.User;

@Slf4j
@Service
public class NotificationService implements INotificationService {
    @Autowired
    private INotificationRepository notificationRepository;
    @Autowired
    private INotificationTypeRepository notificationTypeRepository;
    @Autowired
    private IUserRepository userRepository;
    @Autowired
    private INotificationRecipientRepository notificationRecipientRepository;
    @Autowired
    private SocketIOService socketIOService;
    @Autowired
    private EmailService emailService;

    @Override
    @Transactional
    public void createNotification(NotificationMessage message) {
        // Check recipientIds is not null
        List<UUID> recipientIds = message.getRecipientIds();
        if (recipientIds == null || recipientIds.isEmpty()) {
            log.warn("Warning: recipientIds is null or empty for notification: {}", message.getTitle());
            return; // Exit early if no recipients
        }

        // Check notification type to decide whether to send email or web notification
        boolean isEmailNotification = "EMAIL".equalsIgnoreCase(message.getNotificationType());

        // Create notification record in database only when not email notification
        Notification notification = null;
        if (!isEmailNotification) {
            NotificationType type = notificationTypeRepository.findByName(message.getNotificationType());
            notification = new Notification();
            notification.setNotificationTypeID(type);
            notification.setTitle(message.getTitle());
            notification.setContent(message.getContent());
            notification.setCreatedAt(Instant.now());
            notification.setUpdatedAt(Instant.now());
            notification = notificationRepository.save(notification);
        }

        for (UUID userId : recipientIds) {
            try {
                User user = userRepository.findById(userId).orElseThrow();

                if (isEmailNotification) {
                    // Handle email notification - get email from user and send email
                    sendEmailNotification(user, message);
                } else {
                    // Handle web notification (legacy logic)
                    NotificationRecipient recipient = new NotificationRecipient();
                    recipient.setNotificationID(notification);
                    recipient.setRecipientType("USER");
                    recipient.setRecipientID(user);
                    recipient.setIsRead(false);
                    recipient.setCreatedAt(Instant.now());
                    recipient.setUpdatedAt(Instant.now());
                    notificationRecipientRepository.save(recipient);

                    // Send notification via WebSocket
                    NotificationDTO notificationDTO = new NotificationDTO(
                            notification.getId(),
                            notification.getTitle(),
                            notification.getContent(),
                            notification.getNotificationTypeID().getName(),
                            false,
                            notification.getCreatedAt().toString(),
                            notification.getUpdatedAt().toString());
                    socketIOService.sendNotificationToUser(userId, notificationDTO);

                    // Send count update
                    Long unreadCount = getUnreadCount(userId);
                    socketIOService.sendNotificationCountToUser(userId, unreadCount);
                }

            } catch (Exception e) {
                log.error("Error processing notification for userId {}: {}", userId, e.getMessage(), e);
                // Continue processing other userIds if there's an error with one userId
            }
        }
    }

    @Override
    public List<NotificationDTO> getUserNotifications(UUID userId, int page, int size) {
        User user = userRepository.findById(userId).orElseThrow();
        Pageable pageable = PageRequest.of(page, size);
        Page<NotificationRecipient> recipientPage = notificationRecipientRepository
                .findByRecipientIDOrderByCreatedAtDesc(user, pageable);

        return recipientPage.getContent().stream().map(recipient -> {
            Notification n = recipient.getNotificationID();
            return new NotificationDTO(
                    n.getId(),
                    n.getTitle(),
                    n.getContent(),
                    n.getNotificationTypeID().getName(),
                    recipient.getIsRead(),
                    n.getCreatedAt().toString(),
                    n.getUpdatedAt().toString());
        }).collect(Collectors.toList());
    }

    @Override
    public Long getUnreadCount(UUID userId) {
        User user = userRepository.findById(userId).orElseThrow();
        return notificationRecipientRepository.countByRecipientIDAndIsRead(user, false);
    }

    @Override
    @Transactional
    public void markAsRead(Integer notificationId, UUID userId) {
        User user = userRepository.findById(userId).orElseThrow();
        List<NotificationRecipient> recipients = notificationRecipientRepository.findByRecipientID(user);
        recipients.stream()
                .filter(r -> r.getNotificationID().getId().equals(notificationId))
                .forEach(r -> {
                    r.setIsRead(true);
                    r.setUpdatedAt(Instant.now());
                    notificationRecipientRepository.save(r);
                });

        // Send count update after mark as read
        Long unreadCount = getUnreadCount(userId);
        socketIOService.sendNotificationCountToUser(userId, unreadCount);
    }

    @Override
    @Transactional
    public void markAllAsRead(UUID userId) {
        User user = userRepository.findById(userId).orElseThrow();
        List<NotificationRecipient> recipients = notificationRecipientRepository.findByRecipientIDAndIsRead(user,
                false);
        recipients.forEach(r -> {
            r.setIsRead(true);
            r.setUpdatedAt(Instant.now());
            notificationRecipientRepository.save(r);
        });
    }

    @Override
    @Transactional
    public void deleteNotification(Integer notificationId, UUID userId) {
        User user = userRepository.findById(userId).orElseThrow();
        notificationRecipientRepository.deleteByNotificationID_IdAndRecipientID(notificationId, user);
    }

    /**
     * Send email notification to user using their email address from userId
     */
    private void sendEmailNotification(User user, NotificationMessage message) {
        try {
            if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
                log.warn("User {} ({}) does not have a valid email address", user.getId(), user.getUsername());
                return;
            }

            // Send email notification with default template
            emailService.sendNotificationEmail(
                    user.getEmail(),
                    message.getTitle(),
                    message.getContent(),
                    "EMAIL" // Use EMAIL type for email notifications
            );

            log.info("Email sent successfully to: {} (User: {})", user.getEmail(), user.getUsername());

        } catch (Exception e) {
            log.error("Failed to send email to user {} ({}): {}", user.getId(), user.getEmail(), e.getMessage(), e);
        }
    }
}