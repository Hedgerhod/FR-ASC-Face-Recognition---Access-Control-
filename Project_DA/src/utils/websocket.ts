import { io, Socket } from "socket.io-client";
import type { INotification } from "@/types/notification.type";
import type { PaymentStatusUpdate } from "@/types/payment.type";
import { environment } from "@/environment";

// Use environment configuration for WebSocket URL
const getWebSocketUrl = () => {
  // Use environment variable if available
  if (environment.VITE_WEBSOCKET_URL) {
    return environment.VITE_WEBSOCKET_URL;
  }

  // Fallback logic (keep for safety)
  const hostname = window.location.hostname;
  const isLocalhost =
    hostname === "localhost" ||
    hostname === "127.0.0.1" ||
    hostname.includes("192.168.");

  if (isLocalhost) {
    return "ws://localhost:8090"; // Development WebSocket URL
  } else {
    return "wss://fracs.tech/socket.io"; // Production WebSocket URL with SSL
  }
};

class SocketIOService {
  private socket: Socket | null = null;
  private isConnected = false;
  private reconnectAttempts = 0;
  private maxReconnectAttempts = 3; // Reduce reconnect attempts
  private notificationCallback: ((notification: INotification) => void) | null =
    null;
  private countCallback: ((count: number) => void) | null = null;
  private paymentStatusCallback:
    | ((paymentUpdate: PaymentStatusUpdate) => void)
    | null = null;

  connect(userId: string, token: string) {
    console.log("[SocketIO] 🔌 Attempting to connect to WebSocket...");
    console.log("[SocketIO] User ID:", userId);
    console.log("[SocketIO] Token:", token ? "Present" : "Missing");

    // Prevent multiple simultaneous connections
    if (this.socket && (this.isConnected || this.socket.connected)) {
      console.log("[SocketIO] ⚠️ Already connected, skipping...");
      return;
    }

    // Disconnect existing socket if any
    if (this.socket) {
      console.log("[SocketIO] 🔌 Disconnecting existing socket...");
      this.socket.disconnect();
      this.socket = null;
    }

    const wsUrl = getWebSocketUrl();
    console.log("[SocketIO] 🌐 WebSocket URL:", wsUrl);

    this.socket = io(wsUrl, {
      query: {
        userId: userId,
        token: token,
      },
      transports: ["websocket", "polling"],
      autoConnect: true,
      reconnection: true,
      reconnectionAttempts: this.maxReconnectAttempts,
      reconnectionDelay: 2000,
      reconnectionDelayMax: 5000,
      timeout: 20000,
      forceNew: true,
    });

    // Connection events
    this.socket.on("connect", () => {
      console.log("[SocketIO] ✅ Connected successfully!");
      console.log("[SocketIO] Socket ID:", this.socket?.id);
      this.isConnected = true;
      this.reconnectAttempts = 0;
    });

    this.socket.on("disconnect", (reason) => {
      this.isConnected = false;
    });

    this.socket.on("connect_error", (error: any) => {
      console.error("[SocketIO] ❌ Connection error:", error.message);
      console.error("[SocketIO] Error details:", {
        message: error.message,
        description: error.description,
        context: error.context,
        type: error.type,
        transport: error.transport,
      });

      this.isConnected = false;
      this.reconnectAttempts++;

      // Switch to polling after 1 failed websocket attempt
      if (this.reconnectAttempts >= 1 && this.socket) {
        this.socket.io.opts.transports = ["polling"];
      }
    });

    // Listen for welcome message
    this.socket.on("connected", (message) => {
      // Welcome message received
    });

    // Listen for notifications
    this.socket.on("notification", (notification: INotification) => {
      if (this.notificationCallback) {
        this.notificationCallback(notification);
      }
    });

    // Listen for notification count updates
    this.socket.on("notificationCount", (count: number) => {
      if (this.countCallback) {
        this.countCallback(count);
      }
    });

    // Listen for payment status updates
    this.socket.on(
      "paymentStatusUpdate",
      (paymentUpdate: PaymentStatusUpdate) => {
        console.log(
          "[SocketIO] 🔄 Payment status update received:",
          paymentUpdate
        );
        if (this.paymentStatusCallback) {
          console.log("[SocketIO] ✅ Calling payment status callback");
          this.paymentStatusCallback(paymentUpdate);
        } else {
          console.warn("[SocketIO] ⚠️ No payment status callback registered");
        }
      }
    );

    // Listen for broadcast notifications
    this.socket.on("broadcast", (notification: INotification) => {
      if (this.notificationCallback) {
        this.notificationCallback(notification);
      }
    });

    // Handle reconnection
    this.socket.on("reconnect", (attemptNumber) => {
      this.isConnected = true;
      this.reconnectAttempts = 0;
    });

    this.socket.on("reconnect_failed", () => {
      console.error(
        "[SocketIO] ❌ Reconnection failed after",
        this.maxReconnectAttempts,
        "attempts"
      );
    });

    // Heartbeat mechanism
    this.socket.on("pong", () => {
      // Pong received
    });

    // Send ping every 30 seconds
    const pingInterval = setInterval(() => {
      if (this.socket && this.isConnected) {
        this.socket.emit("ping", "ping");
      } else {
        clearInterval(pingInterval);
      }
    }, 30000);
  }

  disconnect() {
    if (this.socket) {
      this.socket.disconnect();
      this.socket = null;
      this.isConnected = false;
    }
  }

  onNotification(callback: (notification: INotification) => void) {
    this.notificationCallback = callback;
  }

  onNotificationCount(callback: (count: number) => void) {
    this.countCallback = callback;
  }

  onPaymentStatusUpdate(
    callback: (paymentUpdate: PaymentStatusUpdate) => void
  ) {
    this.paymentStatusCallback = callback;
  }

  offNotification() {
    this.notificationCallback = null;
  }

  offNotificationCount() {
    this.countCallback = null;
  }

  offPaymentStatusUpdate() {
    this.paymentStatusCallback = null;
  }

  getConnectionStatus() {
    return this.isConnected;
  }

  emit(event: string, data: unknown) {
    if (this.socket && this.isConnected) {
      this.socket.emit(event, data);
    }
  }

  getSocket() {
    return this.socket;
  }
}

export const socketIOService = new SocketIOService();
