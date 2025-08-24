import React, { useEffect, useState, useRef } from "react";
import { useDispatch } from "react-redux";
import type { AppDispatch } from "@/store/store";
import {
  addNotification,
  clearNotifications,
  updateNotificationCount,
  fetchNotifications,
} from "@/store/notification.slice"; // Fix import path - remove 's' from slices
import { socketIOService } from "@/utils/websocket";
import type { INotification } from "@/types/notification.type";
import { getCurrentUserId } from "@/utils/userUtils";

interface NotificationProviderProps {
  children: React.ReactNode;
}

const NotificationProvider: React.FC<NotificationProviderProps> = ({
  children,
}) => {
  const dispatch = useDispatch<AppDispatch>();
  const [currentToast, setCurrentToast] = useState<INotification | null>(null);
  const isConnectedRef = useRef(false);
  const currentUserIdRef = useRef<string | null>(null);

  useEffect(() => {
    // Get user info from localStorage or auth state
    const token = localStorage.getItem("accessToken");
    const userId = getCurrentUserId();

    console.log(
      "[DEBUG] NotificationProvider - Token:",
      !!token,
      "UserId:",
      userId,
      "Already connected:",
      isConnectedRef.current,
      "Current user:",
      currentUserIdRef.current
    );

    if (token && userId) {
      // Only reconnect if user changed or not connected
      if (!isConnectedRef.current || currentUserIdRef.current !== userId) {
        console.log("[DEBUG] Connecting WebSocket for user:", userId);

        // Clear previous connection
        dispatch(clearNotifications());
        socketIOService.disconnect();

        // Small delay to ensure clean disconnect
        setTimeout(() => {
          // Connect to WebSocket with current user
          socketIOService.connect(userId, token);

          // Update refs
          isConnectedRef.current = true;
          currentUserIdRef.current = userId;

          // Fetch notifications for current user
          dispatch(fetchNotifications(true));

          // Listen for new notifications
          socketIOService.onNotification((notification: INotification) => {
            dispatch(
              addNotification({
                ...notification,
                isRead: false,
              })
            );
            setCurrentToast(notification);
          });

          // Listen for notification count updates
          socketIOService.onNotificationCount((count: number) => {
            dispatch(updateNotificationCount(count));
          });

          // Log WebSocket connection status
          console.log(
            "[NotificationProvider] 🔌 WebSocket connected successfully for user:",
            userId
          );
        }, 100);
      } else {
        console.log("[DEBUG] WebSocket already connected for this user");
      }

      // Cleanup on unmount
      return () => {
        console.log("[DEBUG] Cleaning up WebSocket connection");
        socketIOService.offNotification();
        socketIOService.offNotificationCount();
        socketIOService.disconnect();
        isConnectedRef.current = false;
        currentUserIdRef.current = null;
      };
    } else {
      // No token or userId, clear notifications
      console.log("[DEBUG] No token/userId, clearing notifications");
      dispatch(clearNotifications());
      if (isConnectedRef.current) {
        socketIOService.disconnect();
        isConnectedRef.current = false;
        currentUserIdRef.current = null;
      }
    }
  }, [dispatch]); // Only depend on dispatch

  return (
    <>
      {children}
      {currentToast && (
        <div className="fixed top-4 right-4 z-50">
          <div className="bg-blue-500 text-white p-4 rounded-lg shadow-lg max-w-sm">
            <h4 className="font-bold">{currentToast.title}</h4>
            <p className="text-sm">{currentToast.content}</p>
            <button
              onClick={() => setCurrentToast(null)}
              className="mt-2 text-xs underline"
            >
              Close
            </button>
          </div>
        </div>
      )}
    </>
  );
};

export default NotificationProvider;
