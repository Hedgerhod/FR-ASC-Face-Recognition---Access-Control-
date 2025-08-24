import {
  STATUS_CODE,
  withApiResponseNewV2,
  type IBEData,
} from "@/types/common.type";
import type { GenericErrors } from "@/types/error.type";
import {
  dataPackagesDecoder,
  type IDataPackages,
  packageHistoryPageDecoder,
  type IPackageHistoryPage,
  type IDataChildrenBERegisterPackage,
  type IAllPayment,
  type ICancelRenewPackage,
  type IConfirmRenewPackage,
  type IDataCancelPayment,
  type IDataConfirmDeactivateService,
  type IDataConfirmUpdatePackageService,
  type IDataDeactivateQuote,
  type IDataUpdatePackage,
  type IDiscountCodeBE,
  type IFERegisterPackage,
  type IRenewPackage,
  type IServicePackagePurchased,
  type IUpdateCustomerPackageRequest,
  type IUpdateCustomerPackageResponse,
} from "@/types/package.type";
import {
  AllDataPaymentDecoder,
  CancelRenewPackageDecoder,
  ConfirmRenewPackage,
  DataCancelPayment,
  DataCancelUpdatePackageDecoder,
  DataChildrenBERegisterPackageDecoder,
  DataConfirmDeactivateServiceDecoder,
  DataConfirmUpdatePackageServiceDecoder,
  DataDeactivateQuoteDecoder,
  DataUpdatePackageDecoder,
  DiscountCodeBEDecoder,
  RenewPackageDecoder,
  ServicePackagePurchasedDecoder,
  UpdateCustomerPackageResponseDecoder,
  type ICancelUpdatePackage,
} from "@/types/servicePacket";
import { createServiceAxios } from "@/utils/axiosInstance";
import { Err, Ok, type Result } from "@hqoss/monads";

const packageApi = createServiceAxios("package");
const paymentApi = createServiceAxios("payment");

export const handleGetPackageService = async (
  page: number,
  size: number
): Promise<Result<IBEData<IDataPackages>, GenericErrors>> => {
  try {
    const { data } = await packageApi.get(
      `packages/grouped?page=${page}&size=${size}`,
      {
        withCredentials: true,
      }
    );
    const decoders = withApiResponseNewV2(dataPackagesDecoder).verify(data);
    if (!decoders.success) {
      return Err({ general: ["Data service not found"] });
    }
    return Ok(decoders);
  } catch {
    return Err({
      general: ["Err not support Service"],
    });
  }
};

export const handleRegisterPackageService = async (
  packageId: number,
  locationName: string,
  area: string,
  discountCodeId: number
): Promise<Result<IBEData<IAllPayment>, GenericErrors>> => {
  const payload: IFERegisterPackage = {
    packageId,
    locationName,
    area,
    discountCodeId,
  };
  try {
    const { data } = await packageApi.post(
      `packages/registerWithPayment`,
      payload,
      {
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
        },
      }
    );

    const decoders = withApiResponseNewV2(AllDataPaymentDecoder).verify(data);
    if (decoders.statusCode != STATUS_CODE.CREATE) {
      return Err({ general: [decoders.message] });
    }
    return Ok(decoders);
  } catch {
    return Err({
      general: ["Err not support Service"],
    });
  }
};

export const fetchAllDiscountCodes = async (): Promise<
  Result<IBEData<IDiscountCodeBE>, GenericErrors>
> => {
  try {
    const { data } = await packageApi.get(`discount-codes`, {
      withCredentials: true,
    });
    const decoders = withApiResponseNewV2(DiscountCodeBEDecoder).verify(data);
    if (!decoders.success) {
      return Err({ general: ["Data service not found"] });
    }
    return Ok(decoders);
  } catch (error) {
    return Err({
      general: ["Err not support Service"],
    });
  }
};

export const fetchAllPurchasedPackageService = async (
  page: number,
  size: number
): Promise<Result<IBEData<IServicePackagePurchased>, GenericErrors>> => {
  try {
    const { data } = await packageApi.get(
      `packages/my-valid-packages?page=${page}&size=${size}`,
      {
        withCredentials: true,
      }
    );
    const decoders = withApiResponseNewV2(
      ServicePackagePurchasedDecoder
    ).verify(data);
    if (!decoders.success) {
      return Err({
        general: ["Data service not found"],
      });
    }
    return Ok(decoders);
  } catch {
    return Err({
      general: ["Err not support Service"],
    });
  }
};

export const handleCancelPaymentService = async (
  paymentId: string
): Promise<Result<IBEData<IDataCancelPayment>, GenericErrors>> => {
  try {
    const { data } = await paymentApi.get(
      `payments/cancel?paymentId=${paymentId}`,
      { withCredentials: true }
    );
    const decoder = withApiResponseNewV2(DataCancelPayment).verify(data);
    if (decoder.statusCode !== STATUS_CODE.OK) {
      return Err({ general: [decoder.message] });
    }
    return Ok(data);
  } catch {
    return Err({
      general: ["Err not support Service"],
    });
  }
};

export const handleGetPackageServiceByCustomerPackageIdService = async (
  customerPackageId: string
): Promise<Result<IBEData<IDataChildrenBERegisterPackage>, GenericErrors>> => {
  try {
    const { data } = await packageApi.get(
      `customer-package/${customerPackageId}`,
      {
        withCredentials: true,
      }
    );
    if (data.statusCode != STATUS_CODE.OK) {
      return Err({ general: [data.message] });
    }
    const decoder = withApiResponseNewV2(
      DataChildrenBERegisterPackageDecoder
    ).verify(data);
    return Ok(decoder);
  } catch {
    return Err({
      general: ["Err not support Service"],
    });
  }
};

export const handleDeactivateServicePackageService = async (
  customerPackageId: string,
  cancellationReason: string,
  additionalNotes: string
): Promise<Result<IBEData<IDataDeactivateQuote>, GenericErrors>> => {
  try {
    const { data } = await packageApi.post(
      "packages/cancellation/quote",
      { customerPackageId, cancellationReason, additionalNotes },
      {
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
        },
      }
    );
    if (data.statusCode != STATUS_CODE.OK) {
      return Err({ general: [data.message] });
    }
    const decoder = withApiResponseNewV2(DataDeactivateQuoteDecoder).verify(
      data
    );
    return Ok(decoder);
  } catch {
    return Err({
      general: ["Err not support Service"],
    });
  }
};

export const handleConfirmDeactivateServicePackage = async (
  token_cancel: string
): Promise<Result<IBEData<IDataConfirmDeactivateService>, GenericErrors>> => {
  try {
    const { data } = await packageApi.post(
      `packages/cancellation/confirm/${token_cancel}`,
      {
        withCredentials: true,
      }
    );
    if (data.statusCode != STATUS_CODE.OK) {
      return Err({ general: [data.message] });
    }
    const decoder = withApiResponseNewV2(
      DataConfirmDeactivateServiceDecoder
    ).verify(data);
    return Ok(decoder);
  } catch {
    return Err({
      general: ["Err not support Service"],
    });
  }
};

export const handleCancelDeactivateServicePackage = async (
  token_cancel: string
): Promise<Result<IBEData<IDataConfirmDeactivateService>, GenericErrors>> => {
  try {
    const { data } = await packageApi.post(
      `packages/cancellation/cancel/${token_cancel}`,
      {
        withCredentials: true,
      }
    );
    if (data.statusCode != STATUS_CODE.OK) {
      return Err({ general: [data.message] });
    }
    const decoder = withApiResponseNewV2(
      DataConfirmDeactivateServiceDecoder
    ).verify(data);

    return Ok(decoder);
  } catch {
    return Err({
      general: ["Err not support Service"],
    });
  }
};

export const handleUpdatePackageService = async (
  customerPackageId: number,
  newPackageId: number
): Promise<Result<IBEData<IDataUpdatePackage>, GenericErrors>> => {
  try {
    const { data } = await packageApi.post(
      "packages/upgrade/quote",
      { customerPackageId, newPackageId },
      {
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
        },
      }
    );
    if (data.statusCode != STATUS_CODE.OK) {
      return Err({
        general: [data.message],
      });
    }
    const decoder = withApiResponseNewV2(DataUpdatePackageDecoder).verify(data);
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

export const handleConfirmUpdateServicePackage = async (
  token_update: string
): Promise<
  Result<IBEData<IDataConfirmUpdatePackageService>, GenericErrors>
> => {
  try {
    const { data } = await packageApi.post(
      `packages/upgrade/payment/${token_update}`,
      {
        withCredentials: true,
      }
    );
    if (data.statusCode != STATUS_CODE.OK) {
      return Err({ general: [data.message] });
    }
    const decoder = withApiResponseNewV2(
      DataConfirmUpdatePackageServiceDecoder
    ).verify(data);
    return Ok(decoder);
  } catch {
    return Err({
      general: ["Err not support Service"],
    });
  }
};

export const handleCancelUpdateServicePackage = async (
  token_cancel: string
): Promise<Result<IBEData<ICancelUpdatePackage>, GenericErrors>> => {
  try {
    const { data } = await packageApi.post(
      `packages/upgrade/cancel/${token_cancel}`,
      {
        withCredentials: true,
      }
    );
    if (data.statusCode != STATUS_CODE.OK) {
      return Err({ general: [data.message] });
    }
    const decoder = withApiResponseNewV2(DataCancelUpdatePackageDecoder).verify(
      data
    );

    return Ok(decoder);
  } catch {
    return Err({
      general: ["Err not support Service"],
    });
  }
};

export const handleRenewServicePackage = async (
  customerPackageId: string
): Promise<Result<IBEData<IRenewPackage>, GenericErrors>> => {
  try {
    const { data } = await packageApi.post(
      `package-renewal/quote`,
      {
        customerPackageId,
      },
      {
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
        },
      }
    );
    if (data.statusCode != STATUS_CODE.OK) {
      return Err({ general: [data.message] });
    }
    const decoder = withApiResponseNewV2(RenewPackageDecoder).verify(data);
    return Ok(decoder);
  } catch (error) {
    return Err({
      general: ["Err not support Service"],
    });
  }
};

export const handleCancelRenewServicePackage = async (
  token_cancel: string
): Promise<Result<IBEData<ICancelRenewPackage>, GenericErrors>> => {
  try {
    const { data } = await packageApi.post(
      `package-renewal/cancel/${token_cancel}`,
      {
        withCredentials: true,
      }
    );
    if (data.statusCode != STATUS_CODE.OK) {
      return Err({ general: [data.message] });
    }
    const decoder = withApiResponseNewV2(CancelRenewPackageDecoder).verify(
      data
    );
    return Ok(decoder);
  } catch {
    return Err({
      general: ["Err not support Service"],
    });
  }
};

export const handleConfirmRenewServicePackage = async (
  token_update: string
): Promise<Result<IBEData<IConfirmRenewPackage>, GenericErrors>> => {
  try {
    const { data } = await packageApi.post(
      `package-renewal/payment/${token_update}`,
      {
        withCredentials: true,
      }
    );
    if (data.statusCode != STATUS_CODE.OK) {
      return Err({ general: [data.message] });
    }
    const decoder = withApiResponseNewV2(ConfirmRenewPackage).verify(data);
    return Ok(decoder);
  } catch {
    return Err({
      general: ["Err not support Service"],
    });
  }
};

export const handleRenewPackageService = async (
  customerPackageId: string
): Promise<Result<IBEData<IConfirmRenewPackage>, GenericErrors>> => {
  try {
    const { data } = await packageApi.post(
      `packages/renew`,
      { customerPackageId: Number(customerPackageId) },
      {
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
        },
      }
    );
    if (data.statusCode != STATUS_CODE.OK) {
      return Err({
        general: [data.message],
      });
    }
    const decoder = withApiResponseNewV2(ConfirmRenewPackage).verify(data);
    return Ok(decoder);
  } catch {
    return Err({
      general: ["Err not support Service"],
    });
  }
};

// Fetch package change history (for seller) with pagination
export const fetchPackageHistory = async (
  packageId: number,
  page: number = 0,
  size: number = 5
): Promise<Result<IBEData<IPackageHistoryPage>, GenericErrors>> => {
  try {
    const { data } = await packageApi.get(
      `packages/${packageId}/history?page=${page}&size=${size}`,
      {
        withCredentials: true,
      }
    );
    const decoded = withApiResponseNewV2(packageHistoryPageDecoder).verify(
      data
    );
    if (!decoded.success) {
      return Err({ general: ["Failed to load package history"] });
    }
    return Ok(decoded);
  } catch {
    return Err({ general: ["Failed to fetch package history"] });
  }
};

// Update Customer Package Service
export const handleUpdateCustomerPackageService = async (
  customerPackageId: number,
  updateRequest: IUpdateCustomerPackageRequest
): Promise<Result<IBEData<IUpdateCustomerPackageResponse>, GenericErrors>> => {
  try {
    const { data } = await packageApi.put(
      `customer-package/${customerPackageId}`,
      updateRequest,
      {
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
        },
      }
    );

    if (data.statusCode !== STATUS_CODE.OK) {
      return Err({
        general: [data.message || "Failed to update customer package"],
      });
    }

    const decoder = withApiResponseNewV2(
      UpdateCustomerPackageResponseDecoder
    ).verify(data);
    if (!decoder.success) {
      return Err({
        general: [data.message || "Failed to decode response"],
      });
    }

    return Ok(decoder);
  } catch (error: unknown) {
    console.error("Update customer package error:", error);
    return Err({
      general: ["Failed to connect to service"],
    });
  }
};
