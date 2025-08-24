package com.fracs.notification_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.corundumstudio.socketio.BroadcastOperations;
import com.corundumstudio.socketio.HandshakeData;
import com.corundumstudio.socketio.SocketIOClient;
import com.corundumstudio.socketio.SocketIOServer;
import com.fracs.notification_service.dtos.NotificationDTO;

@ExtendWith(MockitoExtension.class)
class SocketIOServiceTest {

  @Mock
  private SocketIOServer socketIOServer;

  @Mock
  private SocketIOClient socketIOClient;

  @Mock
  private HandshakeData handshakeData;

  @Mock
  private BroadcastOperations broadcastOperations;

  @InjectMocks
  private SocketIOService socketIOService;

  private NotificationDTO testNotification;
  private UUID testUserId;
  private String testUserIdString;

  @BeforeEach
  void setUp() {
    setupTestData();
    setupMocks();
  }

  private void setupTestData() {
    testUserId = UUID.randomUUID();
    testUserIdString = testUserId.toString();

    testNotification = new NotificationDTO();
    testNotification.setId(1);
    testNotification.setTitle("Test Notification");
    testNotification.setContent("Test content");
    testNotification.setNotificationType("SYSTEM_ALERT");
    testNotification.setIsRead(false);
  }

  private void setupMocks() {
    lenient().when(socketIOClient.getHandshakeData()).thenReturn(handshakeData);
    lenient().when(socketIOClient.isChannelOpen()).thenReturn(true);
    lenient().when(socketIOServer.getBroadcastOperations()).thenReturn(broadcastOperations);
  }

  @Test
  void testSendNotificationToUser_userNotConnected() {
    // Given - no user connection established

    // When
    socketIOService.sendNotificationToUser(testUserIdString, testNotification);

    // Then
    verify(socketIOClient, never()).sendEvent(anyString(), any());
  }

  @Test
  void testSendNotificationCountToUser_userNotConnected() {
    // Given - no user connection established

    // When
    socketIOService.sendNotificationCountToUser(testUserIdString, 5L);

    // Then
    verify(socketIOClient, never()).sendEvent(anyString(), any());
  }

  @Test
  void testBroadcastNotification() {
    // When
    socketIOService.broadcastNotification(testNotification);

    // Then
    verify(socketIOServer).getBroadcastOperations();
    verify(broadcastOperations).sendEvent("broadcast", testNotification);
  }

  @Test
  void testIsUserConnected_notConnected() {
    // Given - no user connection established

    // When
    boolean result = socketIOService.isUserConnected(testUserIdString);

    // Then
    assertFalse(result);
  }

  @Test
  void testIsUserConnected_uuidUserId_notConnected() {
    // Given - no user connection established

    // When
    boolean result = socketIOService.isUserConnected(testUserId);

    // Then
    assertFalse(result);
  }

  @Test
  void testGetConnectedUsersCount_noConnections() {
    // When
    int count = socketIOService.getConnectedUsersCount();

    // Then
    assertEquals(0, count);
  }

  @Test
  void testConfigureSocketIOEvents_callsCorrectMethods() {
    // When
    socketIOService.configureSocketIOEvents(socketIOServer);

    // Then
    verify(socketIOServer).addConnectListener(any());
    verify(socketIOServer).addDisconnectListener(any());
    verify(socketIOServer).addEventListener(eq("ping"), eq(String.class), any());
  }

  @Test
  void testSendNotificationToUser_withStringUserId() {
    // Test that method accepts string userId without error
    assertDoesNotThrow(() -> {
      socketIOService.sendNotificationToUser(testUserIdString, testNotification);
    });
  }

  @Test
  void testSendNotificationToUser_withUuidUserId() {
    // Test that method accepts UUID userId without error
    assertDoesNotThrow(() -> {
      socketIOService.sendNotificationToUser(testUserId, testNotification);
    });
  }

  @Test
  void testSendNotificationCountToUser_withStringUserId() {
    // Test that method accepts string userId without error
    assertDoesNotThrow(() -> {
      socketIOService.sendNotificationCountToUser(testUserIdString, 5L);
    });
  }

  @Test
  void testSendNotificationCountToUser_withUuidUserId() {
    // Test that method accepts UUID userId without error
    assertDoesNotThrow(() -> {
      socketIOService.sendNotificationCountToUser(testUserId, 3L);
    });
  }

  @Test
  void testConnectListener_withoutUserId() {
    // Given
    when(handshakeData.getSingleUrlParam("userId")).thenReturn(null);
    when(socketIOClient.getSessionId()).thenReturn(UUID.randomUUID());

    socketIOService.configureSocketIOEvents(socketIOServer);

    ArgumentCaptor<com.corundumstudio.socketio.listener.ConnectListener> connectCaptor = ArgumentCaptor
        .forClass(com.corundumstudio.socketio.listener.ConnectListener.class);
    verify(socketIOServer).addConnectListener(connectCaptor.capture());

    // When
    connectCaptor.getValue().onConnect(socketIOClient);

    // Then
    verify(socketIOClient).disconnect();
    verify(socketIOClient, never()).joinRoom(anyString());
  }

  @Test
  void testConnectListener_withUserId() {
    // Given
    when(handshakeData.getSingleUrlParam("userId")).thenReturn(testUserIdString);
    when(socketIOClient.getSessionId()).thenReturn(UUID.randomUUID());

    socketIOService.configureSocketIOEvents(socketIOServer);

    ArgumentCaptor<com.corundumstudio.socketio.listener.ConnectListener> connectCaptor = ArgumentCaptor
        .forClass(com.corundumstudio.socketio.listener.ConnectListener.class);
    verify(socketIOServer).addConnectListener(connectCaptor.capture());

    // When
    connectCaptor.getValue().onConnect(socketIOClient);

    // Then
    verify(socketIOClient).joinRoom("user_" + testUserIdString);
    verify(socketIOClient).sendEvent("connected", "Welcome user " + testUserIdString);
    verify(socketIOClient, never()).disconnect();
  }

  @Test
  void testDisconnectListener() {
    // Given
    when(handshakeData.getSingleUrlParam("userId")).thenReturn(testUserIdString);
    when(socketIOClient.getSessionId()).thenReturn(UUID.randomUUID());

    socketIOService.configureSocketIOEvents(socketIOServer);

    ArgumentCaptor<com.corundumstudio.socketio.listener.DisconnectListener> disconnectCaptor = ArgumentCaptor
        .forClass(com.corundumstudio.socketio.listener.DisconnectListener.class);
    verify(socketIOServer).addDisconnectListener(disconnectCaptor.capture());

    // When - Should not throw exception
    assertDoesNotThrow(() -> {
      disconnectCaptor.getValue().onDisconnect(socketIOClient);
    });
  }

  @Test
  void testPingPongEvent() throws Exception {
    // Given
    socketIOService.configureSocketIOEvents(socketIOServer);

    @SuppressWarnings("unchecked")
    ArgumentCaptor<com.corundumstudio.socketio.listener.DataListener<String>> eventCaptor = ArgumentCaptor
        .forClass(com.corundumstudio.socketio.listener.DataListener.class);

    verify(socketIOServer).addEventListener(eq("ping"), eq(String.class), eventCaptor.capture());

    // When
    eventCaptor.getValue().onData(socketIOClient, "ping", null);

    // Then
    verify(socketIOClient).sendEvent("pong", "pong");
  }

  @Test
  void testNullHandling() {
    // Test that methods handle null values appropriately
    // Note: The service doesn't currently check for null, so these will throw NPE
    // This test documents the current behavior

    assertThrows(NullPointerException.class, () -> {
      socketIOService.sendNotificationToUser((String) null, testNotification);
    });

    assertThrows(NullPointerException.class, () -> {
      socketIOService.sendNotificationCountToUser((String) null, 5L);
    });

    assertThrows(NullPointerException.class, () -> {
      socketIOService.isUserConnected((String) null);
    });

    // UUID methods call toString() so will also throw NPE
    assertThrows(NullPointerException.class, () -> {
      socketIOService.sendNotificationToUser((UUID) null, testNotification);
    });

    assertThrows(NullPointerException.class, () -> {
      socketIOService.sendNotificationCountToUser((UUID) null, 5L);
    });

    assertThrows(NullPointerException.class, () -> {
      socketIOService.isUserConnected((UUID) null);
    });
  }
}
