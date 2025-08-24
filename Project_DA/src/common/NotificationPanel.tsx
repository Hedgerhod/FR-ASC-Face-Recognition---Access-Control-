import React, { useEffect, useRef, useState } from "react";
import { useDispatch, useSelector } from "react-redux";
import { FaTimes, FaCheck, FaCheckDouble, FaBell } from "react-icons/fa";
import { format } from "date-fns";
import type { RootState } from "@/store/store";
import type { AppDispatch } from "@/store/store";
import {
  fetchNotifications,
  loadMoreNotifications,
  markNotificationAsRead,
  markAllNotificationsAsRead,
} from "@/store/notification.slice";
import type { INotification } from "@/types/notification.type";
import NotificationDetailModal from "./NotificationDetailModal";
import { getCurrentUserId } from "@/utils/userUtils";

interface NotificationPanelProps {
  onClose: () => void;
}

const NotificationPanel: React.FC<NotificationPanelProps> = ({ onClose }) => {
  const dispatch = useDispatch<AppDispatch>();
  const { notifications, isLoading, isLoadingMore, unreadCount, hasMore } =
    useSelector((state: RootState) => state.notification);

  const scrollContainerRef = useRef<HTMLDivElement>(null);
  const [showLoadMore, setShowLoadMore] = useState(false);
  const [selectedNotification, setSelectedNotification] =
    useState<INotification | null>(null);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [hasFetched, setHasFetched] = useState(false);
  const [lastUserId, setLastUserId] = useState<string | null>(null);

  useEffect(() => {
    const currentUserId = getCurrentUserId();
    // Nếu user đổi thì reset flag
    if (lastUserId !== currentUserId) {
      setHasFetched(false);
      setLastUserId(currentUserId);
    }
    // Chỉ fetch nếu chưa fetch cho user này
    if (
      !hasFetched &&
      !isLoading &&
      notifications.length === 0 &&
      currentUserId
    ) {
      dispatch(fetchNotifications(true));
      setHasFetched(true);
    }
  }, [dispatch, notifications.length, isLoading, hasFetched, lastUserId]);

  // Handle scroll to detect when user reaches bottom
  useEffect(() => {
    const scrollContainer = scrollContainerRef.current;
    if (!scrollContainer) return;

    const handleScroll = () => {
      const { scrollTop, scrollHeight, clientHeight } = scrollContainer;
      // Calculate how much content is left to scroll
      const scrollBottom = scrollHeight - scrollTop - clientHeight;
      const isNearBottom = scrollBottom <= 100; // Show when 100px or less from bottom

      if (isNearBottom && hasMore && !isLoadingMore) {
        setShowLoadMore(true);
      } else {
        setShowLoadMore(false);
      }
    };

    scrollContainer.addEventListener("scroll", handleScroll);
    // Also check on mount in case content is already short
    handleScroll();

    return () => scrollContainer.removeEventListener("scroll", handleScroll);
  }, [hasMore, isLoadingMore]);

  const handleLoadMore = () => {
    if (!isLoadingMore && hasMore) {
      dispatch(loadMoreNotifications());
      setShowLoadMore(false); // Hide button after clicking
    }
  };

  const handleMarkAsRead = (notificationId: number) => {
    dispatch(markNotificationAsRead(notificationId));
  };

  const handleMarkAllAsRead = () => {
    dispatch(markAllNotificationsAsRead());
  };

  const handleNotificationClick = (notification: INotification) => {
    setSelectedNotification(notification);
    setIsModalOpen(true);
    // Mark as read when clicked
    if (!notification.isRead) {
      handleMarkAsRead(notification.id);
    }
  };

  const handleModalClose = () => {
    setIsModalOpen(false);
    setSelectedNotification(null);
  };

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
        return "bg-blue-100 text-blue-800";
      case "DISCOUNT":
        return "bg-green-100 text-green-800";
      case "CONTROL_POINT":
        return "bg-purple-100 text-purple-800";
      case "PACKAGE_EXPIRATION":
        return "bg-orange-100 text-orange-800";
      default:
        return "bg-gray-100 text-gray-800";
    }
  };

  return (
    <div className="max-h-96 overflow-hidden flex flex-col">
      {/* Header */}
      <div className="flex items-center justify-between p-4 border-b border-gray-200 bg-gray-50 rounded-t-lg flex-shrink-0">
        <div className="flex items-center space-x-2">
          <h3 className="text-lg font-semibold text-gray-900">Notifications</h3>
          {unreadCount > 0 && (
            <span className="bg-red-500 text-white text-xs px-2 py-1 rounded-full">
              {unreadCount}
            </span>
          )}
        </div>
        <div className="flex items-center space-x-2">
          {unreadCount > 0 && (
            <button
              onClick={handleMarkAllAsRead}
              className="p-1 text-gray-500 hover:text-green-600 transition-colors"
              title="Mark all as read"
            >
              <FaCheckDouble className="w-4 h-4" />
            </button>
          )}
          <button
            onClick={onClose}
            className="p-1 text-gray-500 hover:text-red-600 transition-colors"
            title="Close"
          >
            <FaTimes className="w-4 h-4" />
          </button>
        </div>
      </div>

      {/* Content */}
      <div ref={scrollContainerRef} className="overflow-y-auto flex-1 min-h-0">
        {isLoading && notifications.length === 0 ? (
          <div className="p-4 text-center text-gray-500">
            <div className="animate-spin rounded-full h-6 w-6 border-b-2 border-blue-600 mx-auto"></div>
            <p className="mt-2">Loading notifications...</p>
          </div>
        ) : notifications.length === 0 ? (
          <div className="p-8 text-center text-gray-500">
            <FaBell className="w-12 h-12 mx-auto mb-4 text-gray-300" />
            <p className="text-lg font-medium">No notifications</p>
            <p className="text-sm">You're all caught up!</p>
          </div>
        ) : (
          <div className="divide-y divide-gray-100">
            {[...notifications]
              .sort((a, b) => {
                if (a.isRead !== b.isRead) return a.isRead ? 1 : -1;
                return (
                  new Date(b.createdAt).getTime() -
                  new Date(a.createdAt).getTime()
                );
              })
              .map((notification, index) => (
                <div
                  key={`${notification.id}-${index}`}
                  className={`p-4 hover:bg-gray-50 transition-colors cursor-pointer ${
                    !notification.isRead ? "bg-blue-50" : ""
                  }`}
                  onClick={() => handleNotificationClick(notification)}
                >
                  <div className="flex items-start space-x-3">
                    <div className="flex-shrink-0">
                      <span className="text-lg">
                        {getNotificationIcon(notification.notificationType)}
                      </span>
                    </div>
                    <div className="flex-1 min-w-0">
                      <div className="flex items-center justify-between">
                        <p
                          className={`text-sm font-medium text-gray-900 ${
                            !notification.isRead ? "font-bold" : ""
                          }`}
                        >
                          {notification.title}
                        </p>
                        <span
                          className={`inline-flex items-center px-2 py-1 rounded-full text-xs font-medium ${getNotificationColor(
                            notification.notificationType
                          )}`}
                        >
                          {notification.notificationType}
                        </span>
                      </div>
                      <p className="text-sm text-gray-600 mt-1 line-clamp-2">
                        {notification.content}
                      </p>
                      <div className="flex items-center justify-between mt-2">
                        <p className="text-xs text-gray-400">
                          {format(
                            new Date(notification.createdAt),
                            "MMM dd, yyyy HH:mm"
                          )}
                        </p>
                        <div className="flex items-center space-x-1">
                          {!notification.isRead && (
                            <button
                              onClick={(e) => {
                                e.stopPropagation();
                                handleMarkAsRead(notification.id);
                              }}
                              className="p-1 text-gray-400 hover:text-green-600 transition-colors"
                              title="Mark as read"
                            >
                              <FaCheck className="w-3 h-3" />
                            </button>
                          )}
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              ))}
          </div>
        )}
      </div>

      {/* Load More Button - Only show when scrolled to bottom */}
      {showLoadMore && hasMore && (
        <div className="p-3 border-t border-gray-200 bg-gray-50 rounded-b-lg flex-shrink-0">
          <button
            onClick={handleLoadMore}
            disabled={isLoadingMore}
            className="w-full px-3 py-2 text-sm text-blue-600 hover:text-blue-800 hover:bg-blue-50 rounded-md transition-colors disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center"
          >
            {isLoadingMore ? (
              <>
                <div className="animate-spin rounded-full h-4 w-4 border-b-2 border-blue-600 mr-2"></div>
                Loading more...
              </>
            ) : (
              "Load more notifications"
            )}
          </button>
        </div>
      )}

      {/* Notification Detail Modal */}
      <NotificationDetailModal
        notification={selectedNotification}
        isOpen={isModalOpen}
        onClose={handleModalClose}
        onMarkAsRead={handleMarkAsRead}
      />
    </div>
  );
};

export default NotificationPanel;
