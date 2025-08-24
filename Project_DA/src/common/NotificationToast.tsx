import React, { useEffect, useState } from "react";
import { FaTimes } from "react-icons/fa";
import { motion, AnimatePresence } from "framer-motion";
import type { INotification } from "@/types/notification.type";

interface NotificationToastProps {
  notification: INotification | null;
  onClose: () => void;
}

const NotificationToast: React.FC<NotificationToastProps> = ({
  notification,
  onClose,
}) => {
  const [isVisible, setIsVisible] = useState(false);

  useEffect(() => {
    if (notification) {
      setIsVisible(true);
      const timer = setTimeout(() => {
        setIsVisible(false);
        setTimeout(onClose, 300); // Wait for animation to complete
      }, 5000); // Auto hide after 5 seconds

      return () => clearTimeout(timer);
    }
  }, [notification, onClose]);

  const getNotificationIcon = (type: string) => {
    switch (type) {
      case "SYSTEM":
        return "🔔";
      case "DISCOUNT":
        return "🎫";
      case "CONTROL_POINT":
        return "🚪";
      case "PACKAGE_EXPIRATION":
        return "📦";
      default:
        return "📢";
    }
  };

  const getNotificationColor = (type: string) => {
    switch (type) {
      case "SYSTEM":
        return "border-l-blue-500 bg-blue-50";
      case "DISCOUNT":
        return "border-l-green-500 bg-green-50";
      case "CONTROL_POINT":
        return "border-l-purple-500 bg-purple-50";
      case "PACKAGE_EXPIRATION":
        return "border-l-orange-500 bg-orange-50";
      default:
        return "border-l-gray-500 bg-gray-50";
    }
  };

  if (!notification) return null;

  return (
    <AnimatePresence>
      {isVisible && (
        <motion.div
          initial={{ opacity: 0, x: 300, scale: 0.8 }}
          animate={{ opacity: 1, x: 0, scale: 1 }}
          exit={{ opacity: 0, x: 300, scale: 0.8 }}
          transition={{ duration: 0.3, ease: "easeOut" }}
          className={`fixed top-20 right-4 w-80 max-w-sm bg-white rounded-lg shadow-lg border-l-4 ${getNotificationColor(
            notification.notificationType
          )} z-50`}
        >
          <div className="p-4">
            <div className="flex items-start space-x-3">
              <div className="flex-shrink-0">
                <span className="text-2xl">
                  {getNotificationIcon(notification.notificationType)}
                </span>
              </div>
              <div className="flex-1 min-w-0">
                <div className="flex items-center justify-between">
                  <p className="text-sm font-semibold text-gray-900">
                    {notification.title}
                  </p>
                  <button
                    onClick={() => {
                      setIsVisible(false);
                      setTimeout(onClose, 300);
                    }}
                    className="flex-shrink-0 ml-2 p-1 text-gray-400 hover:text-gray-600 transition-colors"
                  >
                    <FaTimes className="w-3 h-3" />
                  </button>
                </div>
                <p className="text-sm text-gray-600 mt-1 line-clamp-2">
                  {notification.content}
                </p>
                <div className="flex items-center justify-between mt-2">
                  <span
                    className={`inline-flex items-center px-2 py-1 rounded-full text-xs font-medium ${
                      notification.notificationType === "SYSTEM"
                        ? "bg-blue-100 text-blue-800"
                        : notification.notificationType === "DISCOUNT"
                        ? "bg-green-100 text-green-800"
                        : notification.notificationType === "CONTROL_POINT"
                        ? "bg-purple-100 text-purple-800"
                        : notification.notificationType === "PACKAGE_EXPIRATION"
                        ? "bg-orange-100 text-orange-800"
                        : "bg-gray-100 text-gray-800"
                    }`}
                  >
                    {notification.notificationType}
                  </span>
                  <span className="text-xs text-gray-400">Just now</span>
                </div>
              </div>
            </div>
          </div>
        </motion.div>
      )}
    </AnimatePresence>
  );
};

export default NotificationToast;
