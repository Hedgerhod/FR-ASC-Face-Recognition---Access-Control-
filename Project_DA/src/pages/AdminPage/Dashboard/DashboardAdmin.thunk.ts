import {
    getAverageRetention,
    getPopularPackages,
    getRevenueByPackage,
    getTotalRevenue,
} from "@/service/Admin/dashboard.service";
import type { IBEData } from "@/types/common.type";
import type {
    IAverageRetention,
    IPopularPackagesAdmin,
    ITotalRevenue,
} from "@/types/dashboard.type";
import type { GenericErrors } from "@/types/error.type";
import type { Result } from "@hqoss/monads";
import { createAsyncThunk } from "@reduxjs/toolkit";

export const getPopularPackagesThunk = createAsyncThunk<
    Result<IBEData<IPopularPackagesAdmin>, GenericErrors>
>("getPopularPackages", async () => await getPopularPackages());

export const getAverageRetentionThunk = createAsyncThunk<
    Result<IBEData<IAverageRetention[]>, GenericErrors>
>("getAverageRetention", async () => await getAverageRetention());

export const getTotalRevenueThunk = createAsyncThunk<
    Result<IBEData<ITotalRevenue>, GenericErrors>
>("getTotalRevenue", async () => await getTotalRevenue());

export const getRevenueByPackageThunk = createAsyncThunk<
    Result<IBEData<ITotalRevenue>, GenericErrors>,
    number
>(
    "getRevenueByPackage",
    async (packageTypeId: number) => await getRevenueByPackage(packageTypeId)
);
