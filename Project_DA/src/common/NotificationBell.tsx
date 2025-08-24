import React, { useState } from "react";
import { FaBell } from "react-icons/fa";
import { useSelector } from "react-redux";
import type { RootState } from "@/store/store";
import NotificationPanel from "./NotificationPanel";

const NotificationBell: React.FC = () => {
  const [isOpen, setIsOpen] = useState(false);
  const { unreadCount } = useSelector((state: RootState) => state.notification);

  const handleToggle = () => {
    setIsOpen(!isOpen);
  };

  return (
    <div className="relative">
      <button
        onClick={handleToggle}
        className={`relative p-2 transition-colors duration-200 focus:outline-none rounded-full ${
          isOpen ? "text-gray-400" : "text-gray-600"
        }`}
      >
        <FaBell className="w-5 h-5" />
        {!isOpen && unreadCount > 0 && (
          <span className="absolute -top-1 -right-1 bg-red-500 text-white text-xs rounded-full h-5 w-5 flex items-center justify-center font-medium animate-pulse">
            {unreadCount > 99 ? "99+" : unreadCount}
          </span>
        )}
      </button>

      {isOpen && (
        <div className="absolute right-0 mt-2 w-80 bg-white rounded-lg shadow-xl border border-gray-200 z-50">
          <NotificationPanel onClose={() => setIsOpen(false)} />
        </div>
      )}

      {/* Backdrop */}
      {isOpen && (
        <div className="fixed inset-0 z-40" onClick={() => setIsOpen(false)} />
      )}
    </div>
  );
};

export default NotificationBell;
