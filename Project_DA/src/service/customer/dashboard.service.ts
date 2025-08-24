import {
  STATUS_CODE,
  withApiResponseNewV2,
  type IBEData,
} from "@/types/common.type";
import {
  dataDailyTrendsDecoder,
  dataPeakHoursDecoder,
  dataStatisticDashboardDecoder,
  dataTopControlPointsDecoder,
  type IDataDailyTrends,
  type IDataPeakHours,
  type IDataStatisticDashboard,
  type IDataTopControlPoints,
  type IFilterDashboard,
} from "@/types/dashboard.type";
import type { GenericErrors } from "@/types/error.type";
import { createServiceAxios } from "@/utils/axiosInstance";
import { getUrlMultiFilter } from "@/utils/utils";
import { Err, Ok, type Result } from "@hqoss/monads";

const accessLogApi = createServiceAxios("accessLog");

export const getStatisticsDashboard = async (
  filterElement: Partial<IFilterDashboard>
): Promise<Result<IBEData<IDataStatisticDashboard>, GenericErrors>> => {
  try {
    const { data } = await accessLogApi.get(
      `statistics/success-rate?${getUrlMultiFilter(filterElement)}`,
      {
        withCredentials: true,
      }
    );
    if (data.statusCode != STATUS_CODE.OK) {
      return Err({ general: [data.message] });
    }
    const decoders = withApiResponseNewV2(dataStatisticDashboardDecoder).verify(
      data
    );
    return Ok(decoders);
  } catch {
    return Err({ general: ["Error service"] });
  }
};

export const getTopControlPointDashboard = async (
  filterElement: Partial<IFilterDashboard>
): Promise<Result<IBEData<IDataTopControlPoints>, GenericErrors>> => {
  try {
    const { data } = await accessLogApi.get(
      `statistics/top-control-points?${getUrlMultiFilter(filterElement)}`,
      {
        withCredentials: true,
      }
    );
    if (data.statusCode != STATUS_CODE.OK) {
      return Err({ general: [data.message] });
    }
    const decoders = withApiResponseNewV2(dataTopControlPointsDecoder).verify(
      data
    );
    return Ok(decoders);
  } catch {
    return Err({ general: ["Error service"] });
  }
};

export const getDailyTrends = async (
  filterElement: Partial<IFilterDashboard>
): Promise<Result<IBEData<IDataDailyTrends>, GenericErrors>> => {
  try {
    const { data } = await accessLogApi.get(
      `statistics/access-summary?${getUrlMultiFilter(filterElement)}`,
      {
        withCredentials: true,
      }
    );
    if (data.statusCode != STATUS_CODE.OK) {
      return Err({ general: [data.message] });
    }
    const decoders = withApiResponseNewV2(dataDailyTrendsDecoder).verify(data);
    return Ok(decoders);
  } catch {
    return Err({ general: ["Error service"] });
  }
};

export const getPeakHours = async (
  filterElement: Partial<IFilterDashboard>
): Promise<Result<IBEData<IDataPeakHours>, GenericErrors>> => {
  try {
    const { data } = await accessLogApi.get(
      `statistics/peak-hours?${getUrlMultiFilter(filterElement)}`,
      {
        withCredentials: true,
      }
    );
    if (data.statusCode != STATUS_CODE.OK) {
      return Err({ general: [data.message] });
    }
    const decoders = withApiResponseNewV2(dataPeakHoursDecoder).verify(data);
    return Ok(decoders);
  } catch {
    return Err({ general: ["Error service"] });
  }
};
