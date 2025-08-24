import {
  STATUS_CODE,
  withApiResponseNewV2,
  type IBEData,
} from "@/types/common.type";
import {
  averageRetentionDecoder,
  popularPackagesAdminDecoder,
  totalRevenueDecoder,
  type IAverageRetention,
  type IPopularPackagesAdmin,
  type ITotalRevenue,
} from "@/types/dashboard.type";
import type { GenericErrors } from "@/types/error.type";
import { createServiceAxios } from "@/utils/axiosInstance";
import { Err, Ok, type Result } from "@hqoss/monads";
import { array } from "decoders";

const paymentApi = createServiceAxios("payment");

export const getPopularPackages = async (): Promise<
  Result<IBEData<IPopularPackagesAdmin>, GenericErrors>
> => {
  try {
    const { data } = await paymentApi.get("statistics/admin-popular-packages", {
      withCredentials: true,
    });
    if (data.statusCode != STATUS_CODE.OK) {
      return Err({ general: [data.message] });
    }
    const decoders = withApiResponseNewV2(popularPackagesAdminDecoder).verify(
      data
    );
    return Ok(decoders);
  } catch {
    return Err({ general: ["Error service"] });
  }
};

export const getAverageRetention = async (): Promise<
  Result<IBEData<IAverageRetention[]>, GenericErrors>
> => {
  try {
    const { data } = await paymentApi.get(
      "statistics/admin-average-retention",
      {
        withCredentials: true,
      }
    );
    if (data.statusCode != STATUS_CODE.OK) {
      return Err({ general: [data.message] });
    }
    const decoders = withApiResponseNewV2(
      array(averageRetentionDecoder)
    ).verify(data);
    return Ok(decoders);
  } catch {
    return Err({ general: ["Error service"] });
  }
};

export const getTotalRevenue = async (): Promise<
  Result<IBEData<ITotalRevenue>, GenericErrors>
> => {
  try {
    const { data } = await paymentApi.get("statistics/admin-total-revenue", {
      withCredentials: true,
    });
    if (data.statusCode != STATUS_CODE.OK) {
      return Err({ general: [data.message] });
    }
    const decoders = withApiResponseNewV2(totalRevenueDecoder).verify(data);
    return Ok(decoders);
  } catch {
    return Err({ general: ["Error service"] });
  }
};

export const getRevenueByPackage = async (
  packageTypeId: number
): Promise<Result<IBEData<ITotalRevenue>, GenericErrors>> => {
  try {
    const { data } = await paymentApi.get(
      `statistics/admin-revenue-by-package-type?packageTypeId=${packageTypeId}`,
      {
        withCredentials: true,
      }
    );
    if (data.statusCode != STATUS_CODE.OK) {
      return Err({ general: [data.message] });
    }
    const decoders = withApiResponseNewV2(totalRevenueDecoder).verify(data);
    return Ok(decoders);
  } catch {
    return Err({ general: ["Error service"] });
  }
};
