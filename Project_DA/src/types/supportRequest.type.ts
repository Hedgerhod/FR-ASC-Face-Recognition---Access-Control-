export interface ISupportRequest {
  id: number;
  customerId: number;
  customerPackageId: number;
  customerName: string;
  title: string;
  description: string;
  status: SupportRequestStatus;
  priority: SupportRequestPriority;
  createdAt: string;
  updatedAt: string;
  assignedSalesUserId?: string;
  assignedSalesUserName?: string;
  replyCount: number;
  lastReplyAt?: string;
  replies?: ISupportRequestReply[];
}

export interface ISupportRequestReply {
  id: number;
  supportRequestId: number;
  userId: string;
  userName: string;
  replyContent: string;
  isFromCustomer: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface ICreateSupportRequest {
  userId: string; // Changed from customerId to userId (UUID string)
  customerPackageId: number;
  title: string;
  description?: string;
  priority?: SupportRequestPriority;
}

export interface ICreateSupportRequestReply {
  supportRequestId: number;
  userId: string;
  replyContent: string;
  isFromCustomer?: boolean;
}

export interface IUpdateSupportRequestStatus {
  status: SupportRequestStatus;
  priority?: SupportRequestPriority;
}

export interface ICustomerSupportStats {
  customerId: number;
  totalRequests: number;
  pendingRequests: number;
  inProgressRequests: number;
  processedRequests: number;
  closedRequests: number;
}

export interface ISystemSupportStats {
  totalUnresolved: number;
  totalPending: number;
  totalInProgress: number;
  totalProcessed: number;
  totalClosed: number;
  recentRequestsCount: number;
  recentRequests: ISupportRequest[];
}

export interface IPagedSupportRequests {
  content: ISupportRequest[];
  totalElements: number;
  totalPages: number;
  currentPage: number;
  pageSize: number;
  hasNext: boolean;
  hasPrevious: boolean;
}

export type SupportRequestStatus =
  | "Pending"
  | "InProgress"
  | "Processed"
  | "Closed";
export type SupportRequestPriority = "Low" | "Medium" | "High" | "Urgent";

export interface ISupportRequestState {
  requests: ISupportRequest[];
  currentRequest: ISupportRequest | null;
  replies: ISupportRequestReply[];
  stats: ICustomerSupportStats | null;
  isLoading: boolean;
  isLoadingReplies: boolean;
  error: string | null;
  currentPage: number;
  pageSize: number;
  hasMore: boolean;
}
