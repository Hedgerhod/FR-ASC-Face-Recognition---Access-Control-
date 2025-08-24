package com.fracs.notification_service.services;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.corundumstudio.socketio.SocketIOClient;
import com.corundumstudio.socketio.SocketIOServer;
import com.fracs.notification_service.dtos.NotificationDTO;
import com.fracs.notification_service.dtos.PaymentStatusUpdateDTO;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class SocketIOService {

    @Autowired
    private SocketIOServer socketIOServer;

    // Store user connections: userId -> client
    private final Map<String, SocketIOClient> userConnections = new ConcurrentHashMap<>();

    public SocketIOService() {
        // Will be initialized after @Autowired injection
    }

    @Autowired
    public void configureSocketIOEvents(SocketIOServer server) {
        // Handle connection
        server.addConnectListener(client -> {
            String userId = client.getHandshakeData().getSingleUrlParam("userId");
            String clientId = client.getSessionId().toString();

            log.debug("[SocketIO] Client connected - ID: {}, userId: {}", clientId, userId);

            if (userId != null) {
                userConnections.put(userId, client);

                // Join user to personal room
                client.joinRoom("user_" + userId);

                // Send welcome message
                client.sendEvent("connected", "Welcome user " + userId);

                log.debug("[SocketIO] User {} joined room: user_{}", userId, userId);
            } else {
                log.warn("[SocketIO] Connection without userId - rejecting");
                client.disconnect();
            }
        });

        // Handle disconnection
        server.addDisconnectListener(client -> {
            String userId = client.getHandshakeData().getSingleUrlParam("userId");
            String clientId = client.getSessionId().toString();

            log.debug("[SocketIO] Client disconnected - ID: {}, userId: {}", clientId, userId);

            if (userId != null) {
                userConnections.remove(userId);
                log.debug("[SocketIO] User {} removed from connections", userId);
            }
        });

        // Handle ping/pong for heartbeat
        server.addEventListener("ping", String.class, (client, data, ackSender) -> {
            log.debug("[SocketIO] Ping received from client: {}", client.getSessionId());
            client.sendEvent("pong", "pong");
        });
    }

    // Support both String and UUID for userId
    public void sendNotificationToUser(String userId, NotificationDTO notification) {
        SocketIOClient client = userConnections.get(userId);
        if (client != null && client.isChannelOpen()) {
            client.sendEvent("notification", notification);
            log.info("[SocketIO] Notification sent to user: {}", userId);
        } else {
            log.debug("[SocketIO] User not connected: {}", userId);
        }
    }

    public void sendNotificationToUser(UUID userId, NotificationDTO notification) {
        sendNotificationToUser(userId.toString(), notification);
    }

    public void sendNotificationCountToUser(String userId, Long count) {
        SocketIOClient client = userConnections.get(userId);
        if (client != null && client.isChannelOpen()) {
            client.sendEvent("notificationCount", count);
            log.debug("[SocketIO] Count sent to user {}: {}", userId, count);
        } else {
            log.debug("[SocketIO] User not connected for count update: {}", userId);
        }
    }

    public void sendNotificationCountToUser(UUID userId, Long count) {
        sendNotificationCountToUser(userId.toString(), count);
    }

    public void broadcastNotification(NotificationDTO notification) {
        socketIOServer.getBroadcastOperations().sendEvent("broadcast", notification);
        log.info("[SocketIO] Broadcast notification sent to all users");
    }

    public boolean isUserConnected(String userId) {
        SocketIOClient client = userConnections.get(userId);
        return client != null && client.isChannelOpen();
    }

    public boolean isUserConnected(UUID userId) {
        return isUserConnected(userId.toString());
    }

    public int getConnectedUsersCount() {
        return userConnections.size();
    }

    /**
     * Send payment status update to specific user
     */
    public void sendPaymentStatusUpdateToUser(String userId, PaymentStatusUpdateDTO paymentUpdate) {
        SocketIOClient client = userConnections.get(userId);
        if (client != null && client.isChannelOpen()) {
            client.sendEvent("paymentStatusUpdate", paymentUpdate);
            log.info("[SocketIO] Payment status update sent to user: {} for payment: {}", userId, paymentUpdate.getPaymentId());
        } else {
            log.debug("[SocketIO] User not connected for payment update: {}", userId);
        }
    }

    public void sendPaymentStatusUpdateToUser(UUID userId, PaymentStatusUpdateDTO paymentUpdate) {
        sendPaymentStatusUpdateToUser(userId.toString(), paymentUpdate);
    }

    /**
     * Send payment status update to user's room (for real-time updates)
     */
    public void sendPaymentStatusUpdateToRoom(String userId, PaymentStatusUpdateDTO paymentUpdate) {
        socketIOServer.getRoomOperations("user_" + userId).sendEvent("paymentStatusUpdate", paymentUpdate);
        log.info("[SocketIO] Payment status update sent to room user_{} for payment: {}", userId, paymentUpdate.getPaymentId());
    }

    public void sendPaymentStatusUpdateToRoom(UUID userId, PaymentStatusUpdateDTO paymentUpdate) {
        sendPaymentStatusUpdateToRoom(userId.toString(), paymentUpdate);
    }
}