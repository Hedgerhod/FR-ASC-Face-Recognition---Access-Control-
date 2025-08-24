import {
  STATUS_CODE,
  withApiResponse,
  withApiResponseNewV2,
  type IBEData,
  type IGetDataBe,
} from "@/types/common.type";
import {
  assignedZonesDecoder,
  controlPointFromAPIDecoder,
  ControlPointsByCustomerPackageIdDecoder,
  dataAllControlPontDecoder,
  dataCreateControlPointDecoder,
  ruleByControlPointDecoder,
  type IAssignedZones,
  type IBEControlPointFromAPI,
  type IControlPointsByCustomerPackageId,
  type IDataBEAllControlPoint,
  type IFormNewControlPoint,
  type IRuleByControlPoint,
} from "@/types/controlPoint.type";
import type { GenericErrors } from "@/types/error.type";
import { createServiceAxios } from "@/utils/axiosInstance";
import { Err, Ok, type Result } from "@hqoss/monads";
import { array, object, string } from "decoders";

const controlPointApi = createServiceAxios("controlPoint");
export { controlPointApi };

export const handleCreateControlPointService = async (
  dataForm: IFormNewControlPoint
): Promise<Result<IBEData<IBEControlPointFromAPI>, GenericErrors>> => {
  try {
    const { data } = await controlPointApi.post("control-points", dataForm, {
      withCredentials: true,
      headers: {
        "Content-Type": "application/json",
      },
    });

    // Check if success is false, return error regardless of statusCode
    if (!data.success) {
      return Err({
        general: [data.message || "Create control point failed"],
      });
    }

    // Check if statusCode starts with 2 (success)
    if (String(data.statusCode)[0] !== "2") {
      return Err({
        general: [data.message || "Create control point failed"],
      });
    }

    try {
      const decoder = withApiResponseNewV2(controlPointFromAPIDecoder).verify(
        data
      );
      return Ok(decoder);
    } catch {
      return Err({
        general: ["Failed to parse response data"],
      });
    }
  } catch {
    return Err({
      general: ["Failed to connect to service"],
    });
  }
};

export const handleUpdateControlPointService = async (
  id: number,
  dataForm: IFormNewControlPoint
): Promise<Result<IBEData<IBEControlPointFromAPI>, GenericErrors>> => {
  try {
    const { data } = await controlPointApi.put(
      `control-points/${id}`,
      dataForm,
      {
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
        },
      }
    );

    // Check if success is false, return error regardless of statusCode
    if (!data.success) {
      return Err({
        general: [data.message || "Update control point failed"],
      });
    }

    // Check if statusCode starts with 2 (success)
    if (String(data.statusCode)[0] !== "2") {
      return Err({
        general: [data.message || "Update control point failed"],
      });
    }

    try {
      const decoder = withApiResponseNewV2(controlPointFromAPIDecoder).verify(
        data
      );
      return Ok(decoder);
    } catch {
      return Err({
        general: ["Failed to parse response data"],
      });
    }
  } catch {
    return Err({
      general: ["Failed to connect to service"],
    });
  }
};

export const fetchAllControlPointService = async (): Promise<
  Result<IBEData<IDataBEAllControlPoint>, GenericErrors>
> => {
  try {
    const { data } = await controlPointApi.get("control-points", {
      withCredentials: true,
    });
    const decoder = withApiResponseNewV2(dataAllControlPontDecoder).verify(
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
      general: ["Err not support Service"],
    });
  }
};

export const handleGetAllControlPointServiceByCustomerPackageId = async (
  customerPackageId: number
): Promise<
  Result<IGetDataBe<IControlPointsByCustomerPackageId>, GenericErrors>
> => {
  try {
    const { data } = await controlPointApi.get(
      `control-points/by-customer-package?customerPackageId=${customerPackageId}&page=0&size=20`,
      {
        withCredentials: true,
      }
    );
    const decoder = withApiResponse(
      ControlPointsByCustomerPackageIdDecoder
    ).verify(data);

    if (!decoder.success) {
      return Err({
        general: [data.message],
      });
    }
    return Ok(decoder);
  } catch {
    return Err({
      general: ["Err not support Service"],
    });
  }
};

export const handleGetAllControlPointServiceUnassignedByCustomerPackageId =
  async (
    customerPackageId: number
  ): Promise<Result<IGetDataBe<IBEControlPointFromAPI[]>, GenericErrors>> => {
    try {
      const { data } = await controlPointApi.get(
        `control-points/by-customer-package/unassigned?customerPackageId=${customerPackageId}`,
        {
          withCredentials: true,
        }
      );
      const decoder = withApiResponse(array(controlPointFromAPIDecoder)).verify(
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
        general: ["Err not support Service"],
      });
    }
  };

export const handleGetAllRuleByControlPointIdService = async (
  controlPointId: number
): Promise<Result<IBEData<IRuleByControlPoint[]>, GenericErrors>> => {
  try {
    const { data } = await controlPointApi.get(
      `control-point-rules/active/by-control-point/${controlPointId}`,
      {
        withCredentials: true,
      }
    );

    const decoder = withApiResponseNewV2(
      array(ruleByControlPointDecoder)
    ).verify(data);
    if (decoder.statusCode != STATUS_CODE.OK) {
      return Err({ general: [decoder.message] });
    }
    return Ok(decoder);
  } catch {
    return Err({
      general: ["Err not support Service"],
    });
  }
};

export const handleDeleteControlPointService = async (
  controlPointId: number
): Promise<Result<IBEData<{ message: string }>, GenericErrors>> => {
  try {
    const { data } = await controlPointApi.delete(
      `control-points/${controlPointId}`,
      {
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
        },
      }
    );

    // Check if success is false, return error regardless of statusCode
    if (!data.success) {
      return Err({
        general: [data.message || "Delete control point failed"],
      });
    }

    // Check if statusCode starts with 2 (success)
    if (String(data.statusCode)[0] !== "2") {
      return Err({
        general: [data.message || "Delete control point failed"],
      });
    }

    try {
      // Try to decode with the expected structure first
      const decoder = withApiResponseNewV2(object({ message: string })).verify(
        data
      );
      return Ok(decoder);
    } catch {
      // If decoder fails but API indicates success, return a fallback response
      if (data && data.success && String(data.statusCode)[0] === "2") {
        return Ok({
          statusCode: data.statusCode,
          timestamp: new Date(),
          message: data.message || "Control point deleted successfully",
          success: true,
          description: data.description,
          data: {
            message: data.message || "Control point deleted successfully",
          },
        });
      }
      return Err({
        general: ["Failed to parse response data"],
      });
    }
  } catch {
    return Err({
      general: ["Failed to connect to service"],
    });
  }
};

/**
 * Fetch all control points for filter dropdown (no pagination limit)
 */
export const fetchAllControlPointsForFilterService = async (
  customerPackageId: number
): Promise<Result<IBEData<IBEControlPointFromAPI[]>, GenericErrors>> => {
  try {
    const { data } = await controlPointApi.get(
      `control-points/by-customer-package?customerPackageId=${customerPackageId}&page=0&size=1000`,
      {
        withCredentials: true,
      }
    );

    if (data.success && data.data?.content) {
      return Ok({
        statusCode: data.statusCode || 200,
        timestamp: new Date(),
        message: data.message || "Control points retrieved for filter",
        success: true,
        data: data.data.content, // Return only the content array
      });
    } else {
      return Err({
        general: [data.message || "Failed to fetch control points for filter"],
      });
    }
  } catch (error: unknown) {
    const errorMessage =
      error instanceof Error
        ? error.message
        : "Error fetching control points for filter";
    return Err({
      general: [errorMessage],
    });
  }
};

/**
 * Search control points by name within a customer package
 */
export const handleSearchControlPointsByNameService = async (
  customerPackageId: number,
  name: string,
  page: number = 0,
  size: number = 10
): Promise<
  Result<IGetDataBe<IControlPointsByCustomerPackageId>, GenericErrors>
> => {
  try {
    const searchUrl = `control-points/search?name=${encodeURIComponent(
      name
    )}&customerPackageId=${customerPackageId}&page=${page}&size=${size}`;

    const { data } = await controlPointApi.get(searchUrl, {
      withCredentials: true,
    });

    if (!data.success) {
      return Err({
        general: [data.message || "Search control points failed"],
      });
    }

    // Transform the PageResponse to match expected format
    const transformedData = {
      statusCode: data.statusCode,
      timestamp: data.timestamp,
      message: data.message,
      success: data.success,
      data: {
        content: data.data.content,
        totalPages: data.data.totalPages,
        totalElements: data.data.totalElements,
        size: data.data.size,
        number: data.data.number,
        pageNo: data.data.number || 0,
        pageSize: data.data.size || 10,
        last: data.data.last || data.data.number >= data.data.totalPages - 1,
      },
    };

    const decoder = withApiResponseNewV2(
      ControlPointsByCustomerPackageIdDecoder
    ).verify(transformedData);

    if (!decoder.success) {
      return Err({
        general: [data.message || "Failed to parse search results"],
      });
    }

    return Ok(decoder);
  } catch (error: unknown) {
    const errorMessage =
      error instanceof Error ? error.message : "Error searching control points";
    return Err({
      general: [errorMessage],
    });
  }
};

export const handleDeleteControlPointRuleService = async (
  controlPointRuleId: number
): Promise<Result<IBEData<string>, GenericErrors>> => {
  try {
    const { data } = await controlPointApi.delete(
      `control-point-rules/${controlPointRuleId}`,
      {
        withCredentials: true,
      }
    );
    if (data.statusCode != STATUS_CODE.OK) {
      return Err({
        general: [data.message || "Delete control point failed"],
      });
    }

    const decoder = withApiResponseNewV2(string).verify(data);
    return Ok(decoder);
  } catch {
    return Err({
      general: ["Failed to connect to service"],
    });
  }
};

export const handleGetDetailAssignedZones = async (
  idControlPoint: number,
  personId: number
): Promise<Result<IBEData<IAssignedZones>, GenericErrors>> => {
  try {
    const { data } = await controlPointApi.get(
      `control-points/${idControlPoint}/with-rules?registeredId=${personId}`,
      {
        withCredentials: true,
      }
    );
    const decoder = withApiResponseNewV2(assignedZonesDecoder).verify(data);
    if (decoder.statusCode != STATUS_CODE.OK) {
      return Err({ general: [decoder.message] });
    }
    return Ok(decoder);
  } catch (error: unknown) {
    console.error(error);
    return Err({ generic: ["Error Service"] });
  }
};
