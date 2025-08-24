import { createServiceAxios } from "@/utils/axiosInstance";
import type {
  ISupportRequest,
  ISupportRequestReply,
  ICreateSupportRequest,
  ICreateSupportRequestReply,
  IUpdateSupportRequestStatus,
  ICustomerSupportStats,
  ISystemSupportStats,
  IPagedSupportRequests,
} from "@/types/supportRequest.type";
import { Err, Ok, type Result } from "@hqoss/monads";
import type { GenericErrors } from "@/types/error.type";
import axios from "axios";

const supportApi = createServiceAxios("notificationService");

// Customer API calls
export const createSupportRequest = async (
  data: ICreateSupportRequest
): Promise<Result<ISupportRequest, GenericErrors>> => {
  try {
    const { data: response } = await supportApi.post("support-requests", data, {
      withCredentials: true,
      headers: {
        "Content-Type": "application/json",
      },
    });
    return Ok(response);
  } catch (error: unknown) {
    if (axios.isAxiosError(error) && error.response) {
      return Err({
        general: [
          `${
            error.response.data.description || "Error creating support request"
          }`,
        ],
      });
    }
    return Err({
      general: ["Error creating support request"],
    });
  }
};

// Export types for use in components
export type {
  ISupportRequest,
  ICustomerSupportStats,
  ISupportRequestReply,
} from "@/types/supportRequest.type";

export const getCustomerSupportRequests = async (
  customerId: number,
  page: number = 0,
  size: number = 10
): Promise<
  Result<{ content: ISupportRequest[]; totalElements: number }, GenericErrors>
> => {
  try {
    const { data } = await supportApi.get(
      `support-requests/customer/${customerId}`,
      {
        params: { page, size },
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
        },
      }
    );
    return Ok(data);
  } catch (error: unknown) {
    if (axios.isAxiosError(error) && error.response) {
      return Err({
        general: [
          `${
            error.response.data.description || "Error fetching support requests"
          }`,
        ],
      });
    }
    return Err({
      general: ["Error fetching support requests"],
    });
  }
};

export const getCustomerSupportRequestsByStatus = async (
  customerId: number,
  status: string,
  page: number = 0,
  size: number = 10
): Promise<
  Result<{ content: ISupportRequest[]; totalElements: number }, GenericErrors>
> => {
  try {
    const { data } = await supportApi.get(
      `support-requests/customer/${customerId}/status/${status}`,
      {
        params: { page, size },
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
        },
      }
    );
    return Ok(data);
  } catch (error: unknown) {
    if (axios.isAxiosError(error) && error.response) {
      return Err({
        general: [
          `${
            error.response.data.description || "Error fetching support requests"
          }`,
        ],
      });
    }
    return Err({
      general: ["Error fetching support requests"],
    });
  }
};

export const getCustomerSupportRequestsByUserId = async (
  userId: string,
  page: number = 0,
  size: number = 10
): Promise<
  Result<{ content: ISupportRequest[]; totalElements: number }, GenericErrors>
> => {
  try {
    const { data } = await supportApi.get(`support-requests/user/${userId}`, {
      params: { page, size },
      withCredentials: true,
      headers: {
        "Content-Type": "application/json",
      },
    });
    return Ok(data);
  } catch (error: unknown) {
    if (axios.isAxiosError(error) && error.response) {
      return Err({
        general: [
          `${
            error.response.data.description || "Error fetching support requests"
          }`,
        ],
      });
    }
    return Err({
      general: ["Error fetching support requests"],
    });
  }
};

export const getCustomerSupportRequestsByStatusAndUserId = async (
  userId: string,
  status: string,
  page: number = 0,
  size: number = 10
): Promise<
  Result<{ content: ISupportRequest[]; totalElements: number }, GenericErrors>
> => {
  try {
    const { data } = await supportApi.get(
      `support-requests/user/${userId}/status/${status}`,
      {
        params: { page, size },
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
        },
      }
    );
    return Ok(data);
  } catch (error: unknown) {
    if (axios.isAxiosError(error) && error.response) {
      return Err({
        general: [
          `${
            error.response.data.description || "Error fetching support requests"
          }`,
        ],
      });
    }
    return Err({
      general: ["Error fetching support requests"],
    });
  }
};

export const getSupportRequestById = async (
  id: number
): Promise<Result<ISupportRequest, GenericErrors>> => {
  try {
    const { data } = await supportApi.get(`support-requests/${id}`, {
      withCredentials: true,
      headers: {
        "Content-Type": "application/json",
      },
    });
    return Ok(data);
  } catch (error: unknown) {
    if (axios.isAxiosError(error) && error.response) {
      return Err({
        general: [
          `${
            error.response.data.description || "Error fetching support request"
          }`,
        ],
      });
    }
    return Err({
      general: ["Error fetching support request"],
    });
  }
};

export const addReplyToSupportRequest = async (
  supportRequestId: number,
  data: Omit<ICreateSupportRequestReply, "supportRequestId">
): Promise<Result<ISupportRequestReply, GenericErrors>> => {
  try {
    const { data: response } = await supportApi.post(
      `support-requests/${supportRequestId}/replies`,
      data,
      {
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
        },
      }
    );
    return Ok(response);
  } catch (error: unknown) {
    if (axios.isAxiosError(error) && error.response) {
      return Err({
        general: [`${error.response.data.description || "Error adding reply"}`],
      });
    }
    return Err({
      general: ["Error adding reply"],
    });
  }
};

export const getRepliesBySupportRequestId = async (
  supportRequestId: number
): Promise<Result<ISupportRequestReply[], GenericErrors>> => {
  try {
    const { data } = await supportApi.get(
      `support-requests/${supportRequestId}/replies`,
      {
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
        },
      }
    );
    return Ok(data || []);
  } catch (error: unknown) {
    if (axios.isAxiosError(error) && error.response) {
      return Err({
        general: [
          `${error.response.data.description || "Error fetching replies"}`,
        ],
      });
    }
    return Err({
      general: ["Error fetching replies"],
    });
  }
};

export const getCustomerSupportStats = async (
  customerId: number
): Promise<Result<ICustomerSupportStats, GenericErrors>> => {
  try {
    const { data } = await supportApi.get(
      `support-requests/customer/${customerId}/stats`,
      {
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
        },
      }
    );
    return Ok(data);
  } catch (error: unknown) {
    if (axios.isAxiosError(error) && error.response) {
      return Err({
        general: [
          `${error.response.data.description || "Error fetching stats"}`,
        ],
      });
    }
    return Err({
      general: ["Error fetching stats"],
    });
  }
};

export const getCustomerSupportStatsByUserId = async (
  userId: string
): Promise<Result<ICustomerSupportStats, GenericErrors>> => {
  try {
    const { data } = await supportApi.get(
      `support-requests/user/${userId}/stats`,
      {
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
        },
      }
    );
    return Ok(data);
  } catch (error: unknown) {
    if (axios.isAxiosError(error) && error.response) {
      return Err({
        general: [
          `${error.response.data.description || "Error fetching stats"}`,
        ],
      });
    }
    return Err({
      general: ["Error fetching stats"],
    });
  }
};

// Admin API calls
export const getAllSupportRequests = async (
  page: number = 0,
  size: number = 10
): Promise<Result<IPagedSupportRequests, GenericErrors>> => {
  try {
    const { data } = await supportApi.get(
      `admin/support-requests?page=${page}&size=${size}`,
      {
        withCredentials: true,
      }
    );
    return Ok(data);
  } catch (error: unknown) {
    if (axios.isAxiosError(error) && error.response) {
      return Err({
        general: [
          `${
            error.response.data.description || "Error fetching support requests"
          }`,
        ],
      });
    }
    return Err({
      general: ["Error fetching support requests"],
    });
  }
};

export const getSupportRequestsByStatus = async (
  status: string,
  page: number = 0,
  size: number = 10
): Promise<Result<IPagedSupportRequests, GenericErrors>> => {
  try {
    const { data } = await supportApi.get(
      `admin/support-requests/status/${status}?page=${page}&size=${size}`,
      {
        withCredentials: true,
      }
    );
    return Ok(data);
  } catch (error: unknown) {
    if (axios.isAxiosError(error) && error.response) {
      return Err({
        general: [
          `${
            error.response.data.description || "Error fetching support requests"
          }`,
        ],
      });
    }
    return Err({
      general: ["Error fetching support requests"],
    });
  }
};

export const getSupportRequestsByPriority = async (
  priority: string,
  page: number = 0,
  size: number = 10
): Promise<Result<IPagedSupportRequests, GenericErrors>> => {
  try {
    const { data } = await supportApi.get(
      `admin/support-requests/priority/${priority}?page=${page}&size=${size}`,
      {
        withCredentials: true,
      }
    );
    return Ok(data);
  } catch (error: unknown) {
    if (axios.isAxiosError(error) && error.response) {
      return Err({
        general: [
          `${
            error.response.data.description || "Error fetching support requests"
          }`,
        ],
      });
    }
    return Err({
      general: ["Error fetching support requests"],
    });
  }
};

export const updateSupportRequestStatus = async (
  id: number,
  data: IUpdateSupportRequestStatus
): Promise<Result<ISupportRequest, GenericErrors>> => {
  try {
    const { data: response } = await supportApi.put(
      `admin/support-requests/${id}/status`,
      data,
      {
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
        },
      }
    );
    return Ok(response);
  } catch (error: unknown) {
    if (axios.isAxiosError(error) && error.response) {
      return Err({
        general: [
          `${error.response.data.description || "Error updating status"}`,
        ],
      });
    }
    return Err({
      general: ["Error updating status"],
    });
  }
};

export const salesReplyToSupportRequest = async (
  supportRequestId: number,
  data: Omit<ICreateSupportRequestReply, "supportRequestId" | "isFromCustomer">
): Promise<Result<ISupportRequestReply, GenericErrors>> => {
  try {
    // Automatically set isFromCustomer to false for sales replies
    const payload = {
      ...data,
      isFromCustomer: false,
    };

    const { data: response } = await supportApi.post(
      `admin/support-requests/${supportRequestId}/replies`,
      payload,
      {
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
        },
      }
    );
    return Ok(response);
  } catch (error: unknown) {
    if (axios.isAxiosError(error) && error.response) {
      return Err({
        general: [`${error.response.data.description || "Error adding reply"}`],
      });
    }
    return Err({
      general: ["Error adding reply"],
    });
  }
};

// Backward compatibility - alias for salesReply
export const adminReplyToSupportRequest = salesReplyToSupportRequest;

export const getSystemSupportStats = async (): Promise<
  Result<ISystemSupportStats, GenericErrors>
> => {
  try {
    const { data } = await supportApi.get("admin/support-requests/stats", {
      withCredentials: true,
      headers: {
        "Content-Type": "application/json",
      },
    });
    return Ok(data);
  } catch (error: unknown) {
    if (axios.isAxiosError(error) && error.response) {
      return Err({
        general: [
          `${error.response.data.description || "Error fetching system stats"}`,
        ],
      });
    }
    return Err({
      general: ["Error fetching system stats"],
    });
  }
};

export const getRecentSupportRequests = async (
  days: number = 7
): Promise<Result<ISupportRequest[], GenericErrors>> => {
  try {
    const { data } = await supportApi.get("admin/support-requests/recent", {
      params: { days },
      withCredentials: true,
      headers: {
        "Content-Type": "application/json",
      },
    });
    return Ok(data || []);
  } catch (error: unknown) {
    if (axios.isAxiosError(error) && error.response) {
      return Err({
        general: [
          `${
            error.response.data.description || "Error fetching recent requests"
          }`,
        ],
      });
    }
    return Err({
      general: ["Error fetching recent requests"],
    });
  }
};
