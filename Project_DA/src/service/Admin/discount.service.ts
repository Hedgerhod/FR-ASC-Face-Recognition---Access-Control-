import { createServiceAxios } from "@/utils/axiosInstance";
import type {
  DiscountCodeCreateDTO,
  DiscountCodeUpdateDTO,
  DiscountCodeResponseDTO,
  DiscountCodePagination,
} from "@/types/discount.type";

const discountApi = createServiceAxios("package");

export const discountService = {
  // Get all discount codes with pagination
  getAllDiscountCodes: async (
    page: number = 0,
    size: number = 10
  ): Promise<DiscountCodePagination> => {
    const response = await discountApi.get(
      `discount-codes?page=${page}&size=${size}`,
      {
        withCredentials: true,
      }
    );

    const data = response.data;

    // Check if success is false, return error regardless of statusCode
    if (!data.success) {
      throw new Error(
        data.description || data.message || "Failed to fetch discount codes"
      );
    }

    // Check if statusCode starts with 2 (success)
    if (String(data.statusCode)[0] !== "2") {
      throw new Error(
        data.description || data.message || "Failed to fetch discount codes"
      );
    }

    return data.data;
  },

  // Get discount code by ID
  getDiscountCodeById: async (id: number): Promise<DiscountCodeResponseDTO> => {
    const response = await discountApi.get(`discount-codes/${id}`, {
      withCredentials: true,
    });

    const data = response.data;

    // Check if success is false, return error regardless of statusCode
    if (!data.success) {
      throw new Error(
        data.description || data.message || "Failed to fetch discount code"
      );
    }

    // Check if statusCode starts with 2 (success)
    if (String(data.statusCode)[0] !== "2") {
      throw new Error(
        data.description || data.message || "Failed to fetch discount code"
      );
    }

    return data.data;
  },

  // Create new discount code
  createDiscountCode: async (
    discountData: DiscountCodeCreateDTO
  ): Promise<DiscountCodeResponseDTO> => {
    const response = await discountApi.post(`discount-codes`, discountData, {
      withCredentials: true,
      headers: {
        "Content-Type": "application/json",
      },
    });

    const data = response.data;

    // Check if success is false, return error regardless of statusCode
    if (!data.success) {
      throw new Error(
        data.description || data.message || "Failed to create discount code"
      );
    }

    // Check if statusCode starts with 2 (success)
    if (String(data.statusCode)[0] !== "2") {
      throw new Error(
        data.description || data.message || "Failed to create discount code"
      );
    }

    return data.data;
  },

  // Update discount code
  updateDiscountCode: async (
    id: number,
    discountData: DiscountCodeUpdateDTO
  ): Promise<DiscountCodeResponseDTO> => {
    const response = await discountApi.put(
      `discount-codes/${id}`,
      discountData,
      {
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
          "X-User-Id": localStorage.getItem("userId") || "",
        },
      }
    );

    const data = response.data;

    // Check if success is false, return error regardless of statusCode
    if (!data.success) {
      throw new Error(
        data.description || data.message || "Failed to update discount code"
      );
    }

    // Check if statusCode starts with 2 (success)
    if (String(data.statusCode)[0] !== "2") {
      throw new Error(
        data.description || data.message || "Failed to update discount code"
      );
    }

    return data.data;
  },

  // Delete discount code
  deleteDiscountCode: async (id: number): Promise<void> => {
    const response = await discountApi.delete(`discount-codes/${id}`, {
      withCredentials: true,
      headers: {
        "X-User-Id": localStorage.getItem("userId") || "",
      },
    });

    const data = response.data;

    // Check if success is false, return error regardless of statusCode
    if (!data.success) {
      throw new Error(
        data.description || data.message || "Failed to delete discount code"
      );
    }

    // Check if statusCode starts with 2 (success)
    if (String(data.statusCode)[0] !== "2") {
      throw new Error(
        data.description || data.message || "Failed to delete discount code"
      );
    }
  },

  // Update discount code status (activate/deactivate)
  updateDiscountCodeStatus: async (
    id: number,
    active: boolean
  ): Promise<DiscountCodeResponseDTO> => {
    const response = await discountApi.patch(
      `discount-codes/${id}/status?active=${active}`,
      null,
      {
        withCredentials: true,
      }
    );

    const data = response.data;

    // Check if success is false, return error regardless of statusCode
    if (!data.success) {
      throw new Error(
        data.description ||
          data.message ||
          "Failed to update discount code status"
      );
    }

    // Check if statusCode starts with 2 (success)
    if (String(data.statusCode)[0] !== "2") {
      throw new Error(
        data.description ||
          data.message ||
          "Failed to update discount code status"
      );
    }

    return data.data;
  },
};
