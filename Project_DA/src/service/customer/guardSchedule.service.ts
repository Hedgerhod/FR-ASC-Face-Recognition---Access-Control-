import { createServiceAxios } from "@/utils/axiosInstance";
import type {
  IGuardScheduleResponse,
  ISecurityGuardsResponse,
  ICreateGuardScheduleRequest,
} from "@/types/guardSchedule.type";
import { Err, Ok, type Result } from "@hqoss/monads";
import type { GenericErrors } from "@/types/error.type";
import type { AxiosError } from "axios";

const accessManagementApi = createServiceAxios("accessManagement");

export const fetchGuardSchedulesByControlPoint = async (
  controlPointId: number,
  effectiveFrom?: string,
  effectiveTo?: string
): Promise<Result<IGuardScheduleResponse, GenericErrors>> => {
  try {
    let url = `guard-schedules/control-point/${controlPointId}`;
    const params = new URLSearchParams();

    if (effectiveFrom) {
      params.append("effectiveFrom", effectiveFrom);
    }
    if (effectiveTo) {
      params.append("effectiveTo", effectiveTo);
    }

    if (params.toString()) {
      url += `?${params.toString()}`;
    }

    const { data } = await accessManagementApi.get(url, {
      withCredentials: true,
    });
    return Ok(data);
  } catch (error: unknown) {
    const axiosError = error as AxiosError;
    const errorData = axiosError.response?.data as { message?: string };
    return Err({
      general: [errorData?.message || "Error fetching guard schedules"],
    });
  }
};

export const fetchSecurityGuards = async (
  customerPackageId: number
): Promise<Result<ISecurityGuardsResponse, GenericErrors>> => {
  try {
    const { data } = await accessManagementApi.get(
      `registered-persons/security-guards?customerPackageId=${customerPackageId}`,
      {
        withCredentials: true,
      }
    );
    return Ok(data);
  } catch (error: unknown) {
    const axiosError = error as AxiosError;
    const errorData = axiosError.response?.data as { message?: string };
    return Err({
      general: [errorData?.message || "Error fetching security guards"],
    });
  }
};

export const createGuardSchedule = async (
  scheduleData: ICreateGuardScheduleRequest
): Promise<
  Result<
    {
      success: boolean;
      message: string;
      statusCode?: number;
      description?: string;
    },
    GenericErrors
  >
> => {
  try {
    const { data } = await accessManagementApi.post(
      `guard-schedules`,
      scheduleData,
      {
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
        },
      }
    );
    if (
      typeof data.statusCode !== "undefined" &&
      String(data.statusCode)[0] !== "2"
    ) {
      return Err({
        general: [data.description || data.message || "Tạo lịch thất bại"],
      });
    }
    return Ok(data);
  } catch (error: unknown) {
    const axiosError = error as AxiosError;
    const errorData = axiosError.response?.data as {
      message?: string;
      description?: string;
    };
    return Err({
      general: [
        errorData?.description ||
          errorData?.message ||
          "Error creating guard schedule",
      ],
    });
  }
};

export const deleteGuardSchedule = async (
  scheduleId: string
): Promise<Result<{ success: boolean; message: string }, GenericErrors>> => {
  try {
    const { data } = await accessManagementApi.delete(
      `guard-schedules/${scheduleId}`,
      {
        withCredentials: true,
      }
    );
    return Ok(data);
  } catch (error: unknown) {
    const axiosError = error as AxiosError;
    const errorData = axiosError.response?.data as { message?: string };
    return Err({
      general: [errorData?.message || "Error deleting guard schedule"],
    });
  }
};
