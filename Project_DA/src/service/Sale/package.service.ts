import {
  groupedPackageApiResponseDecoder,
  withApiResponse,
  type IGetDataBe,
  type IGroupedPackageResponse,
} from "@/types/common.type";
import type { GenericErrors } from "@/types/error.type";
import {
  DataBEListRegisterPackage,
  DataBERegisterPackage,
  DiscountCodeBEDecoder,
  type IBEListRegisterPackage,
  type IBERegisterPackage,
  type IDiscountCodeBE,
} from "@/types/servicePacket";
import { createServiceAxios } from "@/utils/axiosInstance";
import { Err, Ok, type Result } from "@hqoss/monads";

const packageApi = createServiceAxios("package");

export const handleCreatePackageService = async (
  packageName: string,
  time: number,
  maxUsers: number,
  fee: number
): Promise<Result<IBERegisterPackage, GenericErrors>> => {
  const payload = {
    packageName,
    time,
    maxUsers,
    fee,
  };
  try {
    const { data } = await packageApi.post(`packages/create`, payload, {
      withCredentials: true,
      headers: {
        "Content-Type": "application/json",
      },
    });

    const decoders = DataBERegisterPackage.verify(data);

    // If success is false, return error regardless of statusCode
    if (!decoders.success) {
      return Err({
        general: [
          decoders.description || decoders.message || "Create package failed",
        ],
      });
    }

    // Check if statusCode starts with 2 (success)
    if (String(decoders.statusCode)[0] !== "2") {
      return Err({ general: [decoders.message || "Create package failed"] });
    }

    return Ok(decoders);
  } catch (error) {
    return Err({
      general: ["Failed to connect to service"],
    });
  }
};

export const handleGetPackageService = async (
  page: number,
  size: number
): Promise<Result<IGetDataBe<IGroupedPackageResponse>, GenericErrors>> => {
  try {
    const { data } = await packageApi.get(
      `packages/grouped?page=${page}&size=${size}`,
      {
        withCredentials: true,
      }
    );

    // Sử dụng decoder cho grouped packages
    const decoded = groupedPackageApiResponseDecoder.verify(data);
    if (!decoded.success) {
      return Err({ general: [decoded.message || "Failed to fetch packages"] });
    }

    // Chuyển đổi sang format mong muốn
    const convertedData = {
      data: decoded.data,
      message: decoded.message,
      success: decoded.success,
    };
    return Ok(convertedData);
  } catch (error) {
    return Err({
      general: ["Failed to connect to service"],
    });
  }
};

export const handleRegisterPackageService = async (
  packageId: number,
  locationName: string,
  area: string
): Promise<Result<IBERegisterPackage, GenericErrors>> => {
  const payload = {
    packageId,
    locationName,
    area,
  };
  try {
    const { data } = await packageApi.post(`packages/register`, payload, {
      withCredentials: true,
      headers: {
        "Content-Type": "application/json",
      },
    });

    const decoders = DataBERegisterPackage.verify(data);

    // If success is false, return error regardless of statusCode
    if (!decoders.success) {
      return Err({
        general: [
          decoders.description || decoders.message || "Register package failed",
        ],
      });
    }

    // Check if statusCode starts with 2 (success)
    if (String(decoders.statusCode)[0] !== "2") {
      return Err({ general: [decoders.message || "Register package failed"] });
    }

    return Ok(decoders);
  } catch (error) {
    return Err({
      general: ["Failed to connect to service"],
    });
  }
};

export const fetchAllDiscountCodes = async (): Promise<
  Result<IGetDataBe<IDiscountCodeBE>, GenericErrors>
> => {
  try {
    const { data } = await packageApi.get(`discount-codes`, {
      withCredentials: true,
    });
    const decoders = withApiResponse(DiscountCodeBEDecoder).verify(data);

    // If success is false, return error
    if (!decoders.success) {
      return Err({
        general: [decoders.message || "Failed to fetch discount codes"],
      });
    }

    return Ok(decoders);
  } catch (error) {
    return Err({
      general: ["Failed to connect to service"],
    });
  }
};

export const fetchAllPurchasedPackageService = async (): Promise<
  Result<IBEListRegisterPackage, GenericErrors>
> => {
  try {
    const { data } = await packageApi.get("packages/my-valid-packages", {
      withCredentials: true,
    });

    // The API returns a wrapper object with data field containing the actual response
    const responseData = data.data;
    const decoders = DataBEListRegisterPackage.verify({
      statusCode: data.statusCode,
      timestamp: data.timestamp,
      message: data.message,
      success: data.success,
      description: data.description,
      data: responseData?.content || [], // Extract the content array from the data field
    });

    // If success is false, return error regardless of statusCode
    if (!decoders.success) {
      return Err({
        general: [
          decoders.description ||
            decoders.message ||
            "Failed to fetch packages",
        ],
      });
    }

    // Check if statusCode starts with 2 (success)
    if (String(decoders.statusCode)[0] !== "2") {
      return Err({ general: [decoders.message || "Failed to fetch packages"] });
    }

    return Ok(decoders);
  } catch (error) {
    return Err({
      general: ["Failed to connect to service"],
    });
  }
};

export const handleCreatePackageWithTypeService = async (
  packageName: string,
  maxUsers: number,
  maxFacesScansPerMonth: number,
  durationMonths: number[],
  fees: number[]
): Promise<Result<IBERegisterPackage, GenericErrors>> => {
  const payload = {
    packageName,
    maxUsers,
    maxFacesScansPerMonth,
    durationMonths,
    fees,
  };
  try {
    const { data } = await packageApi.post(
      `packages/create-with-type`,
      payload,
      {
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
        },
      }
    );

    const decoders = DataBERegisterPackage.verify(data);

    // If success is false, return error regardless of statusCode
    if (!decoders.success) {
      return Err({
        general: [
          decoders.description || decoders.message || "Create package failed",
        ],
      });
    }

    // Check if statusCode starts with 2 (success)
    if (String(decoders.statusCode)[0] !== "2") {
      return Err({ general: [decoders.message || "Create package failed"] });
    }

    return Ok(decoders);
  } catch (error) {
    return Err({
      general: ["Failed to connect to service"],
    });
  }
};

export const handleActivatePackageService = async (
  packageId: number
): Promise<Result<IBERegisterPackage, GenericErrors>> => {
  try {
    const { data } = await packageApi.post(
      `packages/${packageId}/activate`,
      {},
      {
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
        },
      }
    );
    if (String(data.statusCode)[0] !== "2") {
      return Err({
        general: [
          data.description || data.message || "Activate package failed",
        ],
      });
    }
    return Ok(data);
  } catch (error) {
    return Err({
      general: ["Failed to connect to service"],
    });
  }
};

export const handleDeactivatePackageService = async (
  packageId: number
): Promise<Result<IBERegisterPackage, GenericErrors>> => {
  try {
    const { data } = await packageApi.post(
      `packages/${packageId}/deactivate`,
      {},
      {
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
        },
      }
    );
    if (String(data.statusCode)[0] !== "2") {
      return Err({
        general: [
          data.description || data.message || "Deactivate package failed",
        ],
      });
    }
    return Ok(data);
  } catch (error) {
    return Err({
      general: ["Failed to connect to service"],
    });
  }
};

export const handleUpdatePackageTypeService = async (
  packageTypeId: number,
  updateData: {
    packageName?: string;
    maxUsers?: number;
    maxFacesScansPerMonth?: number;
    packages?: Array<{
      id?: number; // Optional for new packages
      durationMonths: number;
      fee: number;
      status: string;
    }>;
  }
): Promise<Result<IBERegisterPackage, GenericErrors>> => {
  try {
    // Transform the data to match the backend DTO
    const transformedData = {
      id: packageTypeId, // Required by PackageTypeWithPackagesUpdateDTO
      packageName: updateData.packageName,
      maxUsers: updateData.maxUsers,
      maxFacesScansPerMonth: updateData.maxFacesScansPerMonth,
      packages:
        updateData.packages?.map((pkg) => ({
          ...(pkg.id !== undefined && { id: pkg.id }), // Only include id if it exists
          durationMonths: pkg.durationMonths,
          fee: pkg.fee.toString(), // Convert to string for BigDecimal
          status: pkg.status,
        })) || [],
    };

    const { data } = await packageApi.post(
      `packages/types/${packageTypeId}/update`,
      transformedData,
      {
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
          "X-User-Id": localStorage.getItem("userId") || "",
        },
      }
    );

    // Try to decode with DataBERegisterPackage first
    try {
      const decoders = DataBERegisterPackage.verify(data);

      // If success is false, return error regardless of statusCode
      if (!decoders.success) {
        return Err({
          general: [
            decoders.description ||
              decoders.message ||
              "Update package type failed",
          ],
        });
      }

      // Check if statusCode starts with 2 (success)
      if (String(decoders.statusCode)[0] !== "2") {
        return Err({
          general: [decoders.message || "Update package type failed"],
        });
      }

      return Ok(decoders);
    } catch (decoderError) {
      // If decoder fails, check if it's a success response with different structure
      if (data && data.success && String(data.statusCode)[0] === "2") {
        // Return a success response even if decoder fails
        return Ok({
          statusCode: data.statusCode,
          timestamp: new Date(),
          message: data.message || "Package type updated successfully",
          success: true,
          description: data.description,
        });
      }

      return Err({
        general: ["Failed to parse response data"],
      });
    }
  } catch (error) {
    return Err({
      general: ["Failed to connect to service"],
    });
  }
};
