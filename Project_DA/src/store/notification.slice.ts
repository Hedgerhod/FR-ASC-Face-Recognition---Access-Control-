import { createSlice, createAsyncThunk } from "@reduxjs/toolkit";
import type { PayloadAction } from "@reduxjs/toolkit";
import type {
  INotification,
  INotificationState,
} from "@/types/notification.type";
import type { GenericErrors } from "@/types/error.type";
import * as notificationService from "@/service/notification.service";
import { getCurrentUserId } from "@/utils/userUtils";

const initialState: INotificationState = {
  notifications: [],
  unreadCount: 0,
  isLoading: false,
  isLoadingMore: false,
  error: null,
  currentPage: 0,
  pageSize: 10,
  hasMore: false, // Start with false, set to true when data comes
};

export const fetchNotifications = createAsyncThunk(
  "notification/fetchNotifications",
  async (reset: boolean = true, { rejectWithValue, getState }) => {
    const userId = getCurrentUserId();
    if (!userId) {
      return rejectWithValue({ general: ["User not authenticated"] });
    }

    const state = getState() as { notification: INotificationState };
    const page = reset ? 0 : state.notification.currentPage;
    const pageSize = state.notification.pageSize;

    const result = await notificationService.getNotifications(
      userId,
      page,
      pageSize
    );
    if (result.isOk()) {
      return {
        notifications: result.unwrap(),
        page,
        reset,
        hasMore: result.unwrap().length === pageSize,
      };
    } else {
      return rejectWithValue(
        result.err().unwrapOr({ general: ["Error fetching notifications"] })
      );
    }
  }
);

export const loadMoreNotifications = createAsyncThunk(
  "notification/loadMoreNotifications",
  async (_, { rejectWithValue, getState }) => {
    const userId = getCurrentUserId();
    if (!userId) {
      return rejectWithValue({ general: ["User not authenticated"] });
    }

    const state = getState() as { notification: INotificationState };
    const nextPage = state.notification.currentPage + 1;
    const pageSize = state.notification.pageSize;

    const result = await notificationService.getNotifications(
      userId,
      nextPage,
      pageSize
    );
    if (result.isOk()) {
      return {
        notifications: result.unwrap(),
        page: nextPage,
        hasMore: result.unwrap().length === pageSize,
      };
    } else {
      return rejectWithValue(
        result.err().unwrapOr({ general: ["Error loading more notifications"] })
      );
    }
  }
);

export const markNotificationAsRead = createAsyncThunk(
  "notification/markAsRead",
  async (notificationId: number, { rejectWithValue }) => {
    const userId = getCurrentUserId();
    if (!userId) {
      return rejectWithValue({ general: ["User not authenticated"] });
    }
    const result = await notificationService.markNotificationAsRead(
      notificationId,
      userId
    );
    if (result.isOk()) {
      return notificationId;
    } else {
      return rejectWithValue(
        result
          .err()
          .unwrapOr({ general: ["Error marking notification as read"] })
      );
    }
  }
);

export const markAllNotificationsAsRead = createAsyncThunk(
  "notification/markAllAsRead",
  async (_, { rejectWithValue }) => {
    const userId = getCurrentUserId();
    if (!userId) {
      return rejectWithValue({ general: ["User not authenticated"] });
    }
    const result = await notificationService.markAllNotificationsAsRead(userId);
    if (result.isOk()) {
      return true;
    } else {
      return rejectWithValue(
        result
          .err()
          .unwrapOr({ general: ["Error marking all notifications as read"] })
      );
    }
  }
);

export const deleteNotification = createAsyncThunk(
  "notification/deleteNotification",
  async (notificationId: number, { rejectWithValue }) => {
    const userId = getCurrentUserId();
    if (!userId) {
      return rejectWithValue({ general: ["User not authenticated"] });
    }
    const result = await notificationService.deleteNotification(
      notificationId,
      userId
    );
    if (result.isOk()) {
      return notificationId;
    } else {
      return rejectWithValue(
        result.err().unwrapOr({ general: ["Error deleting notification"] })
      );
    }
  }
);

const notificationSlice = createSlice({
  name: "notification",
  initialState,
  reducers: {
    addNotification: (state, action: PayloadAction<INotification>) => {
      // Check if notification already exists
      const existingNotification = state.notifications.find(
        (n) => n.id === action.payload.id
      );

      if (!existingNotification) {
        state.notifications.unshift(action.payload);
        if (!action.payload.isRead) {
          state.unreadCount += 1;
        }
      }
    },
    updateNotificationCount: (state, action: PayloadAction<number>) => {
      state.unreadCount = action.payload;
    },
    clearError: (state) => {
      state.error = null;
    },
    clearNotifications: (state) => {
      state.notifications = [];
      state.unreadCount = 0;
      state.currentPage = 0;
      state.hasMore = false;
      state.error = null;
    },
  },
  extraReducers: (builder) => {
    builder
      // Fetch notifications
      .addCase(fetchNotifications.pending, (state) => {
        state.isLoading = true;
        state.error = null;
      })
      .addCase(fetchNotifications.fulfilled, (state, action) => {
        state.isLoading = false;
        const { notifications, page, reset, hasMore } = action.payload;

        if (reset) {
          state.notifications = notifications;
          state.currentPage = page;
        } else {
          state.notifications = [...state.notifications, ...notifications];
          state.currentPage = page;
        }

        state.hasMore = hasMore;
        state.unreadCount = state.notifications.filter((n) => !n.isRead).length;
      })
      .addCase(fetchNotifications.rejected, (state, action) => {
        state.isLoading = false;
        state.error =
          (action.payload as GenericErrors)?.general?.[0] ||
          "Error fetching notifications";
      })
      // Load more notifications
      .addCase(loadMoreNotifications.pending, (state) => {
        state.isLoadingMore = true;
        state.error = null;
      })
      .addCase(loadMoreNotifications.fulfilled, (state, action) => {
        state.isLoadingMore = false;
        const { notifications, page, hasMore } = action.payload;

        state.notifications = [...state.notifications, ...notifications];
        state.currentPage = page;
        state.hasMore = hasMore;
        state.unreadCount = state.notifications.filter((n) => !n.isRead).length;
      })
      .addCase(loadMoreNotifications.rejected, (state, action) => {
        state.isLoadingMore = false;
        state.error =
          (action.payload as GenericErrors)?.general?.[0] ||
          "Error loading more notifications";
      })
      // Mark as read
      .addCase(markNotificationAsRead.fulfilled, (state, action) => {
        const notification = state.notifications.find(
          (n) => n.id === action.payload
        );
        if (notification && !notification.isRead) {
          notification.isRead = true;
          state.unreadCount = Math.max(0, state.unreadCount - 1);
        }
      })
      // Mark all as read
      .addCase(markAllNotificationsAsRead.fulfilled, (state) => {
        state.notifications.forEach((notification) => {
          notification.isRead = true;
        });
        state.unreadCount = 0;
      })
      // Delete notification
      .addCase(deleteNotification.fulfilled, (state, action) => {
        const deletedNotification = state.notifications.find(
          (n) => n.id === action.payload
        );
        if (deletedNotification && !deletedNotification.isRead) {
          state.unreadCount = Math.max(0, state.unreadCount - 1);
        }
        state.notifications = state.notifications.filter(
          (n) => n.id !== action.payload
        );
      });
  },
});

export const {
  addNotification,
  updateNotificationCount,
  clearError,
  clearNotifications,
} = notificationSlice.actions;
export default notificationSlice.reducer;
