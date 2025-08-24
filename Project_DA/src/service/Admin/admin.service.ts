import { createServiceAxios } from "@/utils/axiosInstance";
import type {
  IUserListResponse,
  ISalerCredentials,
  IRegisterSalerResponse,
  IActivateDeactivateResponse,
} from "@/types/admin.type";

const userService = createServiceAxios("userService");

interface GetUserListParams {
  page: number;
  size: number;
  search?: string;
  fullName?: string;
  companyName?: string;
  representativeName?: string;
  email?: string;
  phone?: string;
  roleName?: string;
  isActive?: boolean;
  sortBy?: string;
  sortDir?: string;
}

export const adminServiceAPI = {
  // Get user list
  getUserList: async (
    params: GetUserListParams
  ): Promise<IUserListResponse> => {
    const response = await userService.get("/users", { params });
    return response.data;
  },

  // Export excel user list
  exportExcelUserList: async (): Promise<Blob> => {
    const response = await userService.get("/users/export-excel", {
      responseType: "blob",
    });
    return response.data;
  },

  // Register Saler
  registerSaler: async (
    data: ISalerCredentials
  ): Promise<IRegisterSalerResponse> => {
    const response = await userService.post("/admin/registerSaler", data, {
      headers: { "Content-Type": "application/json" },
    });
    return response.data;
  },

  // Activate User
  activateUser: async (id: string): Promise<IActivateDeactivateResponse> => {
    const response = await userService.put(`/admin/users/${id}/activate`);
    return response.data;
  },

  // Deactivate User
  deactivateUser: async (id: string): Promise<IActivateDeactivateResponse> => {
    const response = await userService.put(`/admin/users/${id}/deactivate`);
    return response.data;
  },
};
