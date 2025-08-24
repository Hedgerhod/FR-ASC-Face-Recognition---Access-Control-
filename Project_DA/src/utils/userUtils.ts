import type { IUserLocalStorage } from "@/types/auth.type";

interface IUserWithId extends IUserLocalStorage {
  id?: string;
}

function getUserIdFromToken(): string | null {
  const token = localStorage.getItem("accessToken");
  if (!token) return null;
  try {
    const payload = JSON.parse(atob(token.split(".")[1]));
    return payload.sub || null;
  } catch {
    return null;
  }
}

export const getCurrentUserId = (): string | null => {
  // Thử lấy từ localStorage trước
  const userId = localStorage.getItem("userId");
  if (userId) {
    return userId;
  }

  // Nếu không có, thử lấy từ user info
  const userStr = localStorage.getItem("user");
  if (userStr) {
    try {
      const user: IUserWithId = JSON.parse(userStr);
      // Nếu user object có id field
      if (user.id) {
        return user.id;
      }
    } catch (error) {
      console.error("Error parsing user from localStorage:", error);
    }
  }

  // Nếu vẫn không có, lấy từ token
  const tokenUserId = getUserIdFromToken();
  if (tokenUserId) {
    // Lưu lại vào localStorage để lần sau dùng luôn
    localStorage.setItem("userId", tokenUserId);
    return tokenUserId;
  }

  return null;
};

export const setCurrentUserId = (userId: string): void => {
  localStorage.setItem("userId", userId);
  // Dispatch custom event to notify about user change
  window.dispatchEvent(new CustomEvent("userChanged"));
};

export const clearCurrentUserId = (): void => {
  localStorage.removeItem("userId");
  localStorage.removeItem("user");
  localStorage.removeItem("accessToken");
  // Dispatch custom event to notify about user change (logout)
  window.dispatchEvent(new CustomEvent("userChanged"));
};
