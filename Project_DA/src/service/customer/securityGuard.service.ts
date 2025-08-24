import { withApiResponseNewV2, type IBEData } from "@/types/common.type";
import {
  controlPointFromAPIDecoder,
  type IBEControlPointFromAPI,
} from "@/types/controlPoint.type";
import type { GenericErrors } from "@/types/error.type";
import {
  accessCheckResponseDecoder,
  securityGuardDTODecoder,
  securityGuardResponseDecoder,
  type IAccessCheckResponse,
  type IChangePasswordRequest,
  type ISecurityGuardDTO,
  type ISecurityGuardInfoDTO,
  type ISecurityGuardLoginLog,
  type ISecurityGuardLoginLogFilters,
  type ISecurityGuardResponse,
} from "@/types/securityGuard.type";
import { createServiceAxios } from "@/utils/axiosInstance";
import { Err, Ok, type Result } from "@hqoss/monads";
import { array } from "decoders";

const securityGuardApi = createServiceAxios("controlPoint");
const accessManagementApi = createServiceAxios("accessManagement");

/**
 * Helper function to determine if page should be reset when filters are applied
 * @param hasFilters - Whether any search/filter criteria is applied
 * @param currentPage - The current page number
 * @param preservePage - Whether to preserve the current page even when filters are applied
 * @returns The page number to use (0 if reset needed, otherwise currentPage)
 */
const getPageForFilters = (
  hasFilters: boolean,
  currentPage: number,
  preservePage: boolean = false
): number => {
  return hasFilters && !preservePage ? 0 : currentPage;
};

export const fetchSecurityGuardsFromAccessManagementService = async (
  customerPackageId?: number,
  page: number = 0,
  size: number = 10
): Promise<
  Result<
    IBEData<{
      content: ISecurityGuardInfoDTO[];
      currentPage: number;
      totalElements: number;
      totalPages: number;
      pageSize: number;
      hasNext: boolean;
      hasPrevious: boolean;
    }>,
    GenericErrors
  >
> => {
  try {
    const params: Record<string, string | number> = { page, size };
    if (customerPackageId) {
      params.customerPackageId = customerPackageId;
    }

    const { data } = await accessManagementApi.get(
      `registered-persons/security-guards`,
      {
        params,
        withCredentials: true,
      }
    );

    // Transform the response to match the expected format
    // Backend returns: { success, message, data: { content, pageNo, pageSize, totalElements, totalPages, last } }
    const transformedData = {
      content: data.data?.content || [],
      currentPage: data.data?.pageNo || 0,
      totalElements: data.data?.totalElements || 0,
      totalPages: data.data?.totalPages || 0,
      pageSize: data.data?.pageSize || size,
      hasNext: !data.data?.last || false,
      hasPrevious: (data.data?.pageNo || 0) > 0,
    };

    return Ok({
      statusCode: data.statusCode || 200,
      timestamp: new Date(),
      success: true,
      data: transformedData,
      message: data.message || "Security guards retrieved successfully",
    });
  } catch (error: unknown) {
    const errorMessage =
      error instanceof Error ? error.message : "Error fetching security guards";
    return Err({
      general: [errorMessage],
    });
  }
};

export const fetchSecurityGuardsByParentCustomerService = async (
  parentCustomerId: number
): Promise<Result<IBEData<ISecurityGuardDTO[]>, GenericErrors>> => {
  try {
    const { data } = await securityGuardApi.get(
      `security-guards/parent/${parentCustomerId}`,
      {
        withCredentials: true,
      }
    );
    const decoder = withApiResponseNewV2(array(securityGuardDTODecoder)).verify(
      data
    );
    if (!decoder.success) {
      return Err({
        general: [data.message],
      });
    }
    return Ok(decoder);
  } catch {
    return Err({
      general: ["Error fetching security guards"],
    });
  }
};

export const fetchSecurityGuardsByCustomerUserIdService = async (
  userId: string
): Promise<Result<IBEData<ISecurityGuardDTO[]>, GenericErrors>> => {
  try {
    const { data } = await securityGuardApi.get(
      `security-guards/by-customer-user/${userId}`,
      {
        withCredentials: true,
      }
    );
    const decoder = withApiResponseNewV2(array(securityGuardDTODecoder)).verify(
      data
    );
    if (!decoder.success) {
      return Err({
        general: [data.message],
      });
    }
    return Ok(decoder);
  } catch {
    return Err({
      general: ["Error fetching security guards by customer user ID"],
    });
  }
};

export const fetchSecurityGuardsByCustomerUserIdPaginatedService = async (
  userId: string,
  page: number = 0,
  size: number = 10,
  search: string = "",
  preservePage: boolean = false
): Promise<
  Result<
    IBEData<{
      content: ISecurityGuardDTO[];
      currentPage: number;
      totalElements: number;
      totalPages: number;
      pageSize: number;
      hasNext: boolean;
      hasPrevious: boolean;
      searchTerm: string;
    }>,
    GenericErrors
  >
> => {
  try {
    // Reset page to 0 if search is applied (unless explicitly preserving page)
    const currentPage = getPageForFilters(!!search, page, preservePage);

    const params = new URLSearchParams({
      page: currentPage.toString(),
      size: size.toString(),
      search: search,
    });

    const { data } = await securityGuardApi.get(
      `security-guards/by-customer-user/${userId}/paginated?${params}`,
      {
        withCredentials: true,
      }
    );

    // Since backend returns the structure directly in data
    if (data.success) {
      return Ok({
        statusCode: data.statusCode || 200,
        timestamp: new Date(),
        message: data.message,
        success: true,
        data: data.data,
      });
    } else {
      return Err({
        general: [data.message || "Failed to fetch paginated security guards"],
      });
    }
  } catch {
    return Err({
      general: ["Error fetching paginated security guards"],
    });
  }
};

export const fetchSecurityGuardsByCustomerPackageIdPaginatedService = async (
  customerPackageId: string,
  page: number = 0,
  size: number = 10,
  search: string = "",
  preservePage: boolean = false
): Promise<
  Result<
    IBEData<{
      content: ISecurityGuardDTO[];
      currentPage: number;
      totalElements: number;
      totalPages: number;
      pageSize: number;
      hasNext: boolean;
      hasPrevious: boolean;
      searchTerm: string;
    }>,
    GenericErrors
  >
> => {
  try {
    // Reset page to 0 if search is applied (unless explicitly preserving page)
    const currentPage = getPageForFilters(!!search, page, preservePage);

    const params = new URLSearchParams({
      page: currentPage.toString(),
      size: size.toString(),
      search: search,
    });

    const { data } = await securityGuardApi.get(
      `security-guards/by-customer-package/${customerPackageId}/paginated?${params}`,
      {
        withCredentials: true,
      }
    );

    // Since backend returns the structure directly in data
    if (data.success) {
      return Ok({
        statusCode: data.statusCode || 200,
        timestamp: new Date(),
        message: data.message,
        success: true,
        data: data.data,
      });
    } else {
      return Err({
        general: [data.message || "Failed to fetch paginated security guards"],
      });
    }
  } catch {
    return Err({
      general: ["Error fetching paginated security guards"],
    });
  }
};

export const fetchSecurityGuardDetailService = async (
  userId: string
): Promise<Result<IBEData<ISecurityGuardResponse>, GenericErrors>> => {
  try {
    const { data } = await securityGuardApi.get(`security-guards/${userId}`, {
      withCredentials: true,
    });
    const decoder = withApiResponseNewV2(securityGuardResponseDecoder).verify(
      data
    );
    if (!decoder.success) {
      return Err({
        general: [data.message],
      });
    }
    return Ok(decoder);
  } catch {
    return Err({
      general: ["Error fetching security guard detail"],
    });
  }
};

export const toggleSecurityGuardStatusService = async (
  customerId: number,
  isActive: boolean
): Promise<Result<IBEData<null>, GenericErrors>> => {
  try {
    const { data } = await securityGuardApi.put(
      `security-guards/${customerId}/toggle-status?isActive=${isActive}`,
      {},
      {
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
        },
      }
    );

    // Backend trả về format: { statusCode, message, success, data: null }
    if (data.success) {
      return Ok({
        statusCode: data.statusCode || 200,
        timestamp: new Date(),
        message: data.message,
        success: true,
        data: null,
      });
    } else {
      return Err({
        general: [data.message || "Failed to toggle status"],
      });
    }
  } catch {
    return Err({
      general: ["Error toggling security guard status"],
    });
  }
};

export const updateSecurityGuardPasswordService = async (
  userId: string,
  passwordData: IChangePasswordRequest
): Promise<Result<IBEData<null>, GenericErrors>> => {
  try {
    const { data } = await securityGuardApi.put(
      `security-guards/by-user/${userId}/password`,
      passwordData,
      {
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
        },
      }
    );

    // Check if the response indicates success
    if (data.success) {
      return Ok({
        statusCode: data.statusCode || 200,
        timestamp: new Date(),
        message: data.message || "Password updated successfully",
        success: true,
        data: null,
      });
    } else {
      return Err({
        general: [data.message || "Failed to update password"],
      });
    }
  } catch (error: unknown) {
    if (error instanceof Error) {
      return Err({
        general: [error.message || "Error updating password"],
      });
    }
    return Err({
      general: ["Error updating password"],
    });
  }
};

export const checkControlPointAccessService = async (
  userId: string,
  controlPointId: number
): Promise<Result<IBEData<IAccessCheckResponse>, GenericErrors>> => {
  try {
    const { data } = await securityGuardApi.get(
      `security-guards/check-access/${userId}/${controlPointId}`,
      {
        withCredentials: true,
      }
    );
    const decoder = withApiResponseNewV2(accessCheckResponseDecoder).verify(
      data
    );
    if (!decoder.success) {
      return Err({
        general: [data.message],
      });
    }
    return Ok(decoder);
  } catch {
    return Err({
      general: ["Error checking access"],
    });
  }
};

export const fetchSecurityGuardControlPointService = async (
  userId: string
): Promise<Result<IBEData<IBEControlPointFromAPI[]>, GenericErrors>> => {
  try {
    const { data } = await securityGuardApi.get(
      `security-guards/by-user/${userId}/control-point`,
      {
        withCredentials: true,
      }
    );
    const decoder = withApiResponseNewV2(
      array(controlPointFromAPIDecoder)
    ).verify(data);
    if (!decoder.success) {
      return Err({
        general: [data.message],
      });
    }
    return Ok(decoder);
  } catch {
    return Err({
      general: ["Error fetching security guard control point"],
    });
  }
};

export const logControlPointAssignmentService = async (
  userId: string,
  controlPointId: number,
  assignmentType: "AUTO_SINGLE" | "MANUAL_SELECTION"
): Promise<Result<IBEData<null>, GenericErrors>> => {
  try {
    const payload = {
      oldControlPointId: null,
      newControlPointId: controlPointId,
      assignmentType: assignmentType,
    };

    const { data } = await securityGuardApi.post(
      `security-guards/by-user/${userId}/control-point-change`,
      payload,
      {
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
        },
      }
    );

    if (data.success) {
      return Ok({
        statusCode: data.statusCode || 200,
        timestamp: new Date(),
        message: data.message || "Control point assignment logged successfully",
        success: true,
        data: null,
      });
    } else {
      return Err({
        general: [data.message || "Failed to log control point assignment"],
      });
    }
  } catch (error: unknown) {
    const errorMessage =
      error instanceof Error
        ? error.message
        : "Error logging control point assignment";
    return Err({
      general: [errorMessage],
    });
  }
};

export const logControlPointChangeService = async (
  userId: string,
  oldControlPointId: number | null,
  newControlPointId: number | null
): Promise<Result<IBEData<null>, GenericErrors>> => {
  try {
    const payload = {
      oldControlPointId: oldControlPointId,
      newControlPointId: newControlPointId,
    };

    const { data } = await securityGuardApi.post(
      `security-guards/by-user/${userId}/control-point-change`,
      payload,
      {
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
        },
      }
    );

    if (data.success) {
      return Ok({
        statusCode: data.statusCode || 200,
        timestamp: new Date(),
        message: data.message || "Control point change logged successfully",
        success: true,
        data: null,
      });
    } else {
      return Err({
        general: [data.message || "Failed to log control point change"],
      });
    }
  } catch (error: unknown) {
    const errorMessage =
      error instanceof Error
        ? error.message
        : "Error logging control point change";
    return Err({
      general: [errorMessage],
    });
  }
};

export const fetchSecurityGuardLoginLogsByCustomerPackageService = async (
  customerPackageId: number,
  filters: ISecurityGuardLoginLogFilters = {}
): Promise<
  Result<
    IBEData<{
      content: ISecurityGuardLoginLog[];
      currentPage: number;
      totalElements: number;
      totalPages: number;
      pageSize: number;
      hasNext: boolean;
      hasPrevious: boolean;
    }>,
    GenericErrors
  >
> => {
  try {
    const params = new URLSearchParams();

    // Check if any filter (other than pagination) is applied
    const hasFilters = !!(
      filters.search ||
      filters.guardPersonId ||
      filters.controlPointId ||
      filters.loginAction ||
      filters.loginStatus ||
      filters.startDate ||
      filters.endDate
    );

    // Reset page to 0 if filters are applied (unless explicitly preserving page)
    const currentPage = getPageForFilters(
      hasFilters,
      filters.page || 0,
      filters.preservePage
    );

    // Add filters to params
    if (filters.search) params.append("search", filters.search);
    if (filters.guardPersonId) {
      params.append("guardPersonId", filters.guardPersonId.toString());
    }
    if (filters.controlPointId)
      params.append("controlPointId", filters.controlPointId.toString());
    if (filters.loginAction) params.append("loginAction", filters.loginAction);
    if (filters.loginStatus) params.append("loginStatus", filters.loginStatus);
    if (filters.startDate) params.append("startDate", filters.startDate);
    if (filters.endDate) params.append("endDate", filters.endDate);

    // Add pagination params
    params.append("page", currentPage.toString());
    params.append("size", (filters.size || 10).toString());
    // Use different parameter names to avoid backend conflicts
    params.append("sortBy", filters.sortBy || "loginTime");
    params.append("sortDirection", filters.sortDirection || "desc");

    const apiUrl = `security-guards/customer-package/${customerPackageId}/login-logs?${params}`;

    const { data } = await securityGuardApi.get(apiUrl, {
      withCredentials: true,
    });

    if (data.success) {
      // Transform the response to match the expected format
      const responseData = data.data;
      const transformedData = {
        content: responseData?.content || [],
        currentPage: responseData?.pageNo || 0,
        totalElements: responseData?.totalElements || 0,
        totalPages: responseData?.totalPages || 0,
        pageSize: responseData?.pageSize || filters.size || 10,
        hasNext: !responseData?.last || false,
        hasPrevious: (responseData?.pageNo || 0) > 0,
      };

      return Ok({
        statusCode: data.statusCode || 200,
        timestamp: new Date(),
        message:
          data.message || "Security guard login logs retrieved successfully",
        success: true,
        data: transformedData,
      });
    } else {
      return Err({
        general: [data.message || "Failed to fetch security guard login logs"],
      });
    }
  } catch (error: unknown) {
    const errorMessage =
      error instanceof Error
        ? error.message
        : "Error fetching security guard login logs";
    return Err({
      general: [errorMessage],
    });
  }
};

/**
 * Fetch all security guards for filter dropdown (no pagination)
 */
export const fetchAllSecurityGuardsForFilterService = async (
  customerPackageId: string
): Promise<Result<IBEData<ISecurityGuardInfoDTO[]>, GenericErrors>> => {
  try {
    // Use a large page size to get all security guards
    const params = new URLSearchParams({
      customerPackageId: customerPackageId,
      page: "0",
      size: "1000", // Large size to get all records
    });

    const { data } = await accessManagementApi.get(
      `registered-persons/security-guards?${params}`,
      {
        withCredentials: true,
      }
    );

    if (data.success && data.data?.content) {
      return Ok({
        statusCode: data.statusCode || 200,
        timestamp: new Date(),
        message: data.message || "Security guards retrieved for filter",
        success: true,
        data: data.data.content, // Return only the content array
      });
    } else {
      return Err({
        general: [data.message || "Failed to fetch security guards for filter"],
      });
    }
  } catch (error: unknown) {
    const errorMessage =
      error instanceof Error
        ? error.message
        : "Error fetching security guards for filter";
    return Err({
      general: [errorMessage],
    });
  }
};
