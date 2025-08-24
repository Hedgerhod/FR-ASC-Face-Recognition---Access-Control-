import { createServiceAxios } from "@/utils/axiosInstance";
import type { INotification } from "@/types/notification.type";
import { Err, Ok, type Result } from "@hqoss/monads";
import type { GenericErrors } from "@/types/error.type";
import axios from "axios";

const notificationApi = createServiceAxios("notificationService");

export const getNotifications = async (
  userId: string,
  page: number = 0,
  size: number = 10
): Promise<Result<INotification[], GenericErrors>> => {
  try {
    const { data } = await notificationApi.get(`notifications/user/${userId}`, {
      params: {
        page,
        size,
      },
      withCredentials: true,
      headers: {
        "Content-Type": "application/json",
      },
    });
    return Ok(data || []);
  } catch (error: unknown) {
    if (axios.isAxiosError(error) && error.response) {
      return Err({
        general: [`${error.response.data.description}`],
      });
    }
    return Err({
      general: ["Error fetching notifications"],
    });
  }
};

export const markNotificationAsRead = async (
  notificationId: number,
  userId: string
): Promise<Result<boolean, GenericErrors>> => {
  try {
    await notificationApi.put(
      `notifications/${notificationId}/read?userId=${userId}`,
      {},
      {
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
        },
      }
    );
    return Ok(true);
  } catch (error: unknown) {
    if (axios.isAxiosError(error) && error.response) {
      return Err({
        general: [`${error.response.data.description}`],
      });
    }
    return Err({
      general: ["Error marking notification as read"],
    });
  }
};

export const markAllNotificationsAsRead = async (
  userId: string
): Promise<Result<boolean, GenericErrors>> => {
  try {
    await notificationApi.put(
      `notifications/user/${userId}/read-all`,
      {},
      {
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
        },
      }
    );
    return Ok(true);
  } catch (error: unknown) {
    if (axios.isAxiosError(error) && error.response) {
      return Err({
        general: [`${error.response.data.description}`],
      });
    }
    return Err({
      general: ["Error marking all notifications as read"],
    });
  }
};

export const deleteNotification = async (
  notificationId: number,
  userId: string
): Promise<Result<boolean, GenericErrors>> => {
  try {
    await notificationApi.delete(
      `notifications/${notificationId}?userId=${userId}`,
      {
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
        },
      }
    );
    return Ok(true);
  } catch (error: unknown) {
    if (axios.isAxiosError(error) && error.response) {
      return Err({
        general: [`${error.response.data.description}`],
      });
    }
    return Err({
      general: ["Error deleting notification"],
    });
  }
};
