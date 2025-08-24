import {
    initDashBoardHome,
    initDataDailyTrend,
    initDataPeakHours,
    initTopControlPoints,
} from "@/data/accessControl.data";
import type {
    IDataDailyTrends,
    IDataPeakHours,
    IDataStatisticDashboard,
} from "@/types/dashboard.type";
import type { GenericErrors } from "@/types/error.type";
import { None, Some, type Option } from "@hqoss/monads";
import { createSlice } from "@reduxjs/toolkit";
import {
    getDailyTrendsThunk,
    getPeakHoursThunk,
    getStatisticsDashboardThunk,
    getTopControlPointDashboardThunk,
} from "./Dashboard.thunk";
import type { RootState } from "@/store/store";

export interface IDashBoardSlice {
    statisticsDashBoard: IDataStatisticDashboard;
    topControlPoints: Record<string, number>;
    dataDailyTrends: IDataDailyTrends;
    dataPeakHours: IDataPeakHours;
    isLoading: boolean;
    message: string;
    error: Option<GenericErrors>;
}
const initialState: IDashBoardSlice = {
    statisticsDashBoard: initDashBoardHome,
    topControlPoints: initTopControlPoints,
    dataDailyTrends: initDataDailyTrend,
    dataPeakHours: initDataPeakHours,
    isLoading: false,
    message: "",
    error: None,
};

const dashboard = createSlice({
    name: "dashboard",
    initialState,
    reducers: {
        initializeDashboard: () => initialState,
    },
    extraReducers: (builder) => {
        builder.addCase(getStatisticsDashboardThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(
            getStatisticsDashboardThunk.fulfilled,
            (state, action) => {
                state.isLoading = false;
                action.payload.match({
                    ok: (data) => {
                        state.statisticsDashBoard = data.data;
                    },
                    err: (error) => {
                        state.error = Some(error);
                    },
                });
            }
        );
        builder.addCase(getStatisticsDashboardThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(getTopControlPointDashboardThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(
            getTopControlPointDashboardThunk.fulfilled,
            (state, action) => {
                state.isLoading = false;
                action.payload.match({
                    ok: (data) => {
                        state.topControlPoints = data.data.topControlPoints;
                    },
                    err: (error) => {
                        state.error = Some(error);
                    },
                });
            }
        );
        builder.addCase(getTopControlPointDashboardThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(getDailyTrendsThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(getDailyTrendsThunk.fulfilled, (state, action) => {
            state.isLoading = false;
            action.payload.match({
                ok: (data) => {
                    state.dataDailyTrends = data.data;
                },
                err: (error) => {
                    state.error = Some(error);
                },
            });
        });
        builder.addCase(getDailyTrendsThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(getPeakHoursThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(getPeakHoursThunk.fulfilled, (state, action) => {
            state.isLoading = false;
            action.payload.match({
                ok: (data) => {
                    state.dataPeakHours = data.data;
                },
                err: (error) => {
                    state.error = Some(error);
                },
            });
        });
        builder.addCase(getPeakHoursThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
    },
});

export const SelectStatisticsDashboard = (state: RootState) => {
    return state.dashboard.statisticsDashBoard;
};

export const SelectTopControlPoints = (state: RootState) => {
    return state.dashboard.topControlPoints;
};

export const SelectDataDailyTrends = (state: RootState) => {
    return state.dashboard.dataDailyTrends;
};

export const SelectDataPeakHours = (state: RootState) => {
    return state.dashboard.dataPeakHours;
};

export const { initializeDashboard } = dashboard.actions;
export default dashboard.reducer;
