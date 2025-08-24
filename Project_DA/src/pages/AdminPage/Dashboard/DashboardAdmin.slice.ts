import {
    initDataAverageRetention,
    initDataPopularPackages,
} from "@/data/accessControl.data";
import type { IAverageRetention, IPackageType } from "@/types/dashboard.type";
import type { GenericErrors } from "@/types/error.type";
import { None, Some, type Option } from "@hqoss/monads";
import { createSlice } from "@reduxjs/toolkit";
import {
    getAverageRetentionThunk,
    getPopularPackagesThunk,
    getRevenueByPackageThunk,
    getTotalRevenueThunk,
} from "./DashboardAdmin.thunk";
import type { RootState } from "@/store/store";

export interface IDashBoardAdminSlice {
    dataPopularPackages: IPackageType[];
    dataAverageRetention: IAverageRetention[];
    dataTotalRevenue: number;
    dataRevenueByPackage: number;
    isLoading: boolean;
    message: string;
    error: Option<GenericErrors>;
}
const initialState: IDashBoardAdminSlice = {
    dataPopularPackages: initDataPopularPackages,
    dataAverageRetention: initDataAverageRetention,
    dataTotalRevenue: 0,
    dataRevenueByPackage: 0,
    isLoading: false,
    message: "",
    error: None,
};

const dashboardAdmin = createSlice({
    name: "dashboardAdmin",
    initialState,
    reducers: {
        initializeDashboardAdmin: () => initialState,
    },
    extraReducers: (builder) => {
        builder.addCase(getPopularPackagesThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(getPopularPackagesThunk.fulfilled, (state, action) => {
            state.isLoading = false;
            action.payload.match({
                ok: (data) => {
                    state.dataPopularPackages = data.data.packageTypes;
                },
                err: (error) => {
                    state.error = Some(error);
                },
            });
        });
        builder.addCase(getPopularPackagesThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(getAverageRetentionThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(getAverageRetentionThunk.fulfilled, (state, action) => {
            state.isLoading = false;
            action.payload.match({
                ok: (data) => {
                    state.dataAverageRetention = data.data;
                },
                err: (error) => {
                    state.error = Some(error);
                },
            });
        });
        builder.addCase(getAverageRetentionThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(getTotalRevenueThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(getTotalRevenueThunk.fulfilled, (state, action) => {
            state.isLoading = false;
            action.payload.match({
                ok: (data) => {
                    state.dataTotalRevenue = data.data.totalRevenue;
                },
                err: (error) => {
                    state.error = Some(error);
                },
            });
        });
        builder.addCase(getTotalRevenueThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(getRevenueByPackageThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(getRevenueByPackageThunk.fulfilled, (state, action) => {
            state.isLoading = false;
            action.payload.match({
                ok: (data) => {
                    state.dataRevenueByPackage = data.data.totalRevenue;
                },
                err: (error) => {
                    state.error = Some(error);
                },
            });
        });
        builder.addCase(getRevenueByPackageThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
    },
});

export const selectPopularPackages = (state: RootState) =>
    state.dashboardAdmin.dataPopularPackages;
export const selectAverageRetention = (state: RootState) =>
    state.dashboardAdmin.dataAverageRetention;
export const selectTotalRevenue = (state: RootState) =>
    state.dashboardAdmin.dataTotalRevenue;
export const selectDataRevenueByPackage = (state: RootState) =>
    state.dashboardAdmin.dataRevenueByPackage;
export const selectLoading = (state: RootState) =>
    state.dashboardAdmin.isLoading;
export const { initializeDashboardAdmin } = dashboardAdmin.actions;
export default dashboardAdmin.reducer;
