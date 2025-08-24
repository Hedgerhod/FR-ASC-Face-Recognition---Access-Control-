export interface INotification {
  id: number;
  title: string;
  content: string;
  notificationType: string;
  isRead: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface INotificationMessage {
  notificationType: string;
  title: string;
  content: string;
  recipientIds: string[];
}

export interface INotificationState {
  notifications: INotification[];
  unreadCount: number;
  isLoading: boolean;
  isLoadingMore: boolean;
  error: string | null;
  currentPage: number;
  pageSize: number;
  hasMore: boolean;
}

export interface INotificationResponse {
  statusCode: number;
  message: string;
  data: INotification[];
  success: boolean;
}
