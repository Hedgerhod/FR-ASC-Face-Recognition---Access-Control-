import React from "react";
import { FaTimes, FaCheck, FaClock, FaCalendarAlt } from "react-icons/fa";
import { format } from "date-fns";
import { motion, AnimatePresence } from "framer-motion";
import type { INotification } from "@/types/notification.type";

interface NotificationDetailModalProps {
  notification: INotification | null;
  isOpen: boolean;
  onClose: () => void;
  onMarkAsRead: (id: number) => void;
}

const NotificationDetailModal: React.FC<NotificationDetailModalProps> = ({
  notification,
  isOpen,
  onClose,
  onMarkAsRead,
}) => {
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
        return "bg-blue-100 text-blue-800 border-blue-200";
      case "DISCOUNT":
        return "bg-green-100 text-green-800 border-green-200";
      case "CONTROL_POINT":
        return "bg-purple-100 text-purple-800 border-purple-200";
      case "PACKAGE_EXPIRATION":
        return "bg-orange-100 text-orange-800 border-orange-200";
      default:
        return "bg-gray-100 text-gray-800 border-gray-200";
    }
  };

  const getNotificationBgColor = (type: string) => {
    switch (type) {
      case "SYSTEM":
        return "bg-blue-50";
      case "DISCOUNT":
        return "bg-green-50";
      case "CONTROL_POINT":
        return "bg-purple-50";
      case "PACKAGE_EXPIRATION":
        return "bg-orange-50";
      default:
        return "bg-gray-50";
    }
  };

  const handleMarkAsRead = () => {
    if (!notification.isRead) {
      onMarkAsRead(notification.id);
    }
  };

  const handleBackdropClick = (e: React.MouseEvent) => {
    if (e.target === e.currentTarget) {
      onClose();
    }
  };

  const handleEscapeKey = React.useCallback(
    (e: KeyboardEvent) => {
      if (e.key === "Escape") {
        onClose();
      }
    },
    [onClose]
  );

  React.useEffect(() => {
    if (isOpen) {
      document.addEventListener("keydown", handleEscapeKey);
      document.body.style.overflow = "hidden";
    } else {
      document.removeEventListener("keydown", handleEscapeKey);
      document.body.style.overflow = "unset";
    }

    return () => {
      document.removeEventListener("keydown", handleEscapeKey);
      document.body.style.overflow = "unset";
    };
  }, [isOpen, handleEscapeKey]);

  if (!notification) return null;

  return (
    <AnimatePresence>
      {isOpen && (
        <motion.div
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          exit={{ opacity: 0 }}
          transition={{ duration: 0.2 }}
          className="fixed inset-0 z-50 flex items-center justify-center p-4 notification-modal"
          onClick={handleBackdropClick}
        >
          <motion.div
            initial={{ scale: 0.9, opacity: 0, y: -20 }}
            animate={{ scale: 1, opacity: 1, y: 0 }}
            exit={{ scale: 0.9, opacity: 0, y: -20 }}
            transition={{ duration: 0.2, type: "spring", stiffness: 300 }}
            className="w-full max-w-lg bg-white rounded-lg shadow-2xl border border-gray-200 overflow-hidden"
            onClick={(e) => e.stopPropagation()}
            style={{
              boxShadow:
                "0 25px 50px -12px rgba(0, 0, 0, 0.25), 0 0 0 1px rgba(0, 0, 0, 0.05)",
            }}
          >
            {/* Header */}
            <div
              className={`${getNotificationBgColor(
                notification.notificationType
              )} p-6 border-b border-gray-200`}
            >
              <div className="flex items-start justify-between">
                <div className="flex items-center space-x-3">
                  <div className="flex-shrink-0">
                    <span className="text-2xl">
                      {getNotificationIcon(notification.notificationType)}
                    </span>
                  </div>
                  <div className="flex-1 min-w-0">
                    <div className="flex items-center space-x-2 mb-2">
                      <span
                        className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium border ${getNotificationColor(
                          notification.notificationType
                        )}`}
                      >
                        {notification.notificationType}
                      </span>
                      {!notification.isRead && (
                        <span className="inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium bg-red-100 text-red-800">
                          Unread
                        </span>
                      )}
                    </div>
                    <h2 className="text-lg font-semibold text-gray-900 break-words">
                      {notification.title}
                    </h2>
                  </div>
                </div>
                <button
                  onClick={onClose}
                  className="flex-shrink-0 p-2 text-gray-400 hover:text-gray-600 transition-colors rounded-full hover:bg-white"
                >
                  <FaTimes className="w-5 h-5" />
                </button>
              </div>
            </div>

            {/* Content */}
            <div className="p-6">
              <div className="prose prose-sm max-w-none">
                <p className="text-gray-700 text-sm leading-relaxed whitespace-pre-wrap notification-content">
                  {notification.content}
                </p>
              </div>
            </div>

            {/* Footer */}
            <div className="px-6 py-4 bg-gray-50 border-t border-gray-200">
              <div className="flex items-center justify-between">
                <div className="flex items-center space-x-4 text-xs text-gray-500">
                  <div className="flex items-center space-x-1">
                    <FaCalendarAlt className="w-3 h-3" />
                    <span>
                      {format(new Date(notification.createdAt), "MMM dd, yyyy")}
                    </span>
                  </div>
                  <div className="flex items-center space-x-1">
                    <FaClock className="w-3 h-3" />
                    <span>
                      {format(new Date(notification.createdAt), "HH:mm")}
                    </span>
                  </div>
                  {notification.updatedAt !== notification.createdAt && (
                    <div className="flex items-center space-x-1">
                      <span>•</span>
                      <span>
                        Updated:{" "}
                        {format(
                          new Date(notification.updatedAt),
                          "MMM dd, HH:mm"
                        )}
                      </span>
                    </div>
                  )}
                </div>
                <div className="flex items-center space-x-2">
                  {!notification.isRead && (
                    <button
                      onClick={handleMarkAsRead}
                      className="inline-flex items-center px-3 py-1.5 border border-transparent text-xs font-medium rounded-md text-green-700 bg-green-100 hover:bg-green-200 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-green-500 transition-colors"
                    >
                      <FaCheck className="w-3 h-3 mr-1" />
                      Mark as Read
                    </button>
                  )}
                </div>
              </div>
            </div>
          </motion.div>
        </motion.div>
      )}
    </AnimatePresence>
  );
};

export default NotificationDetailModal;
