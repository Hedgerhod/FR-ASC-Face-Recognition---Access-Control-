import {
    getDailyTrends,
    getPeakHours,
    getStatisticsDashboard,
    getTopControlPointDashboard,
} from "@/service/customer/dashboard.service";
import type { IBEData } from "@/types/common.type";
import type {
    IDataDailyTrends,
    IDataPeakHours,
    IDataStatisticDashboard,
    IDataTopControlPoints,
    IFilterDashboard,
} from "@/types/dashboard.type";
import type { GenericErrors } from "@/types/error.type";
import type { Result } from "@hqoss/monads";
import { createAsyncThunk } from "@reduxjs/toolkit";

export const getStatisticsDashboardThunk = createAsyncThunk<
    Result<IBEData<IDataStatisticDashboard>, GenericErrors>,
    Partial<IFilterDashboard>
>(
    "getStaticDashboard",
    async (filterElement: Partial<IFilterDashboard>) =>
        await getStatisticsDashboard(filterElement)
);

export const getTopControlPointDashboardThunk = createAsyncThunk<
    Result<IBEData<IDataTopControlPoints>, GenericErrors>,
    Partial<IFilterDashboard>
>(
    "getTopControlPoint",
    async (filterElement: Partial<IFilterDashboard>) =>
        await getTopControlPointDashboard(filterElement)
);

export const getDailyTrendsThunk = createAsyncThunk<
    Result<IBEData<IDataDailyTrends>, GenericErrors>,
    Partial<IFilterDashboard>
>(
    "getDailyTrends",
    async (filterElement: Partial<IFilterDashboard>) =>
        await getDailyTrends(filterElement)
);

export const getPeakHoursThunk = createAsyncThunk<
    Result<IBEData<IDataPeakHours>, GenericErrors>,
    Partial<IFilterDashboard>
>(
    "getPeakHours",
    async (filterElement: Partial<IFilterDashboard>) =>
        await getPeakHours(filterElement)
);
