import { createAsyncThunk } from "@reduxjs/toolkit";
import { adminServiceAPI } from "@/service/Admin/admin.service";
import {
    UserListResponseDecoder,
    RegisterSalerResponseDecoder,
    ActivateDeactivateResponseDecoder,
} from "@/types/admin.type";
import type { ISalerCredentials } from "@/types/admin.type";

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

// Get User List
export const handleGetUserListThunk = createAsyncThunk(
    "admin/getUserList",
    async (params: GetUserListParams) => {
        try {
            const response = await adminServiceAPI.getUserList(params);
            const decodedResponse = UserListResponseDecoder.verify(response);

            if (decodedResponse.success) {
                return { ok: decodedResponse.data } as const;
            } else {
                return { err: { general: [decodedResponse.message] } } as const;
            }
        } catch (error: unknown) {
            if (
                error &&
                typeof error === "object" &&
                "response" in error &&
                error.response &&
                typeof error.response === "object" &&
                "data" in error.response &&
                error.response.data &&
                typeof error.response.data === "object" &&
                "message" in error.response.data
            ) {
                return {
                    err: { general: [error.response.data.message as string] },
                } as const;
            }
            return { err: { general: ["Failed to fetch user list"] } } as const;
        }
    }
);

// Register Saler
export const handleRegisterSalerThunk = createAsyncThunk(
    "admin/registerSaler",
    async (data: ISalerCredentials) => {
        try {
            const response = await adminServiceAPI.registerSaler(data);
            const decodedResponse =
                RegisterSalerResponseDecoder.verify(response);

            if (decodedResponse.success) {
                return { ok: decodedResponse } as const;
            } else {
                return { err: { general: [decodedResponse.message] } } as const;
            }
        } catch (error: unknown) {
            if (
                error &&
                typeof error === "object" &&
                "response" in error &&
                error.response &&
                typeof error.response === "object" &&
                "data" in error.response &&
                error.response.data &&
                typeof error.response.data === "object" &&
                "message" in error.response.data
            ) {
                return {
                    err: { general: [error.response.data.message as string] },
                } as const;
            }
            return { err: { general: ["Failed to register saler"] } } as const;
        }
    }
);

// Activate User
export const handleActivateUserThunk = createAsyncThunk(
    "admin/activateUser",
    async (userId: string) => {
        try {
            const response = await adminServiceAPI.activateUser(userId);
            console.log(
                "API Response for Activate User:",
                JSON.stringify(response, null, 2)
            );
            const decodedResponse =
                ActivateDeactivateResponseDecoder.verify(response);

            if (decodedResponse.success) {
                return {
                    ok: { userId, message: decodedResponse.message },
                } as const;
            } else {
                return { err: { general: [decodedResponse.message] } } as const;
            }
        } catch (error: unknown) {
            if (
                error &&
                typeof error === "object" &&
                "response" in error &&
                error.response &&
                typeof error.response === "object" &&
                "data" in error.response &&
                error.response.data &&
                typeof error.response.data === "object" &&
                "message" in error.response.data
            ) {
                return {
                    err: { general: [error.response.data.message as string] },
                } as const;
            }
            return { err: { general: ["Failed to activate user"] } } as const;
        }
    }
);

// Deactivate User
export const handleDeactivateUserThunk = createAsyncThunk(
    "admin/deactivateUser",
    async (userId: string) => {
        try {
            const response = await adminServiceAPI.deactivateUser(userId);
            console.log(
                "API Response for Deactivate User:",
                JSON.stringify(response, null, 2)
            );
            const decodedResponse =
                ActivateDeactivateResponseDecoder.verify(response);

            if (decodedResponse.success) {
                return {
                    ok: { userId, message: decodedResponse.message },
                } as const;
            } else {
                return { err: { general: [decodedResponse.message] } } as const;
            }
        } catch (error: unknown) {
            if (
                error &&
                typeof error === "object" &&
                "response" in error &&
                error.response &&
                typeof error.response === "object" &&
                "data" in error.response &&
                error.response.data &&
                typeof error.response.data === "object" &&
                "message" in error.response.data
            ) {
                return {
                    err: { general: [error.response.data.message as string] },
                } as const;
            }
            return { err: { general: ["Failed to deactivate user"] } } as const;
        }
    }
);

// Export Excel
export const handleExportExcelThunk = createAsyncThunk(
    "admin/exportExcel",
    async () => {
        try {
            const blob = await adminServiceAPI.exportExcelUserList();

            // Create download link
            const url = window.URL.createObjectURL(blob);
            const link = document.createElement("a");
            link.href = url;
            link.download = `users-${
                new Date().toISOString().split("T")[0]
            }.xlsx`;
            document.body.appendChild(link);
            link.click();
            document.body.removeChild(link);
            window.URL.revokeObjectURL(url);

            return { ok: { message: "Export successful" } } as const;
        } catch {
            return { err: { general: ["Failed to export excel"] } } as const;
        }
    }
);
