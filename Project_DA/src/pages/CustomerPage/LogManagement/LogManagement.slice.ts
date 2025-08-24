import {
    initAccessControl,
    initAccessibleControlPoint,
    initStaticAccessLog,
} from "@/data/accessControl.data";
import { None, Some } from "@hqoss/monads";
import { createSlice } from "@reduxjs/toolkit";
import {
    fetchAllAccessLogByCustomerPackageIdThunk,
    fetchAllStatisticsLogThunk,
    filterFetchAllAccessLogThunk,
    handleGetAccessibleControlPointThunk,
    handleGetAllAccessControlByPersonThunk,
} from "./LogManagement.thunk";
import type { IInitialStateSlice } from "@/types/accessControl.type";
import type { RootState } from "@/store/store";

const initialState: IInitialStateSlice = {
    dataAccessLog: [],
    dataAccessLogByPersonId: [],
    dataAccessibleControlPoint: [],
    isLoading: false,
    staticLog: initStaticAccessLog,
    error: None,
    pagination: {
        page: 1,
        pageSize: 10,
        totalPages: 0,
        totalItems: 0,
    },
};

const accessLog = createSlice({
    name: "accessLog",
    initialState,
    reducers: {
        initializeAccessLog: () => initialState,
    },
    extraReducers: (builder) => {
        builder.addCase(
            fetchAllAccessLogByCustomerPackageIdThunk.pending,
            (state) => {
                state.isLoading = true;
                state.error = None;
            }
        );
        builder.addCase(
            fetchAllAccessLogByCustomerPackageIdThunk.fulfilled,
            (state, action) => {
                state.isLoading = false;
                action.payload.match({
                    ok: (list) => {
                        state.dataAccessLog = list.data.content!;
                        state.error = None;
                    },
                    err: (error) => {
                        state.dataAccessLog = [];
                        state.error = Some(error);
                    },
                });
            }
        );
        builder.addCase(
            fetchAllAccessLogByCustomerPackageIdThunk.rejected,
            (state) => {
                state.isLoading = false;
                state.error = Some({ general: ["Error call Api"] });
            }
        );
        builder.addCase(fetchAllStatisticsLogThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(
            fetchAllStatisticsLogThunk.fulfilled,
            (state, action) => {
                state.isLoading = false;
                action.payload.match({
                    ok: (list) => {
                        state.staticLog = list.data;
                        state.error = None;
                    },
                    err: (error) => {
                        state.staticLog = initStaticAccessLog;
                        state.error = Some(error);
                    },
                });
            }
        );
        builder.addCase(fetchAllStatisticsLogThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api"] });
        });
        builder.addCase(filterFetchAllAccessLogThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(
            filterFetchAllAccessLogThunk.fulfilled,
            (state, action) => {
                state.isLoading = false;
                action.payload.match({
                    ok: (list) => {
                        state.dataAccessLog = list.data.content;
                        state.error = None;
                    },
                    err: (error) => {
                        state.dataAccessLog = [];
                        state.error = Some(error);
                    },
                });
            }
        );
        builder.addCase(filterFetchAllAccessLogThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api"] });
        });
        builder.addCase(
            handleGetAllAccessControlByPersonThunk.pending,
            (state) => {
                state.isLoading = true;
                state.error = None;
            }
        );
        builder.addCase(
            handleGetAllAccessControlByPersonThunk.fulfilled,
            (state, action) => {
                state.isLoading = false;
                action.payload.match({
                    ok: (resData) => {
                        state.dataAccessLogByPersonId = resData.data.content;
                        state.pagination.page = resData.data.pageable.pageSize;
                        state.pagination.pageSize =
                            resData.data.pageable.pageSize;
                        state.pagination.totalItems =
                            resData.data.totalElements;
                        state.pagination.totalPages = resData.data.totalPages;

                        state.error = None;
                    },
                    err: (error) => {
                        state.dataAccessLog = [];
                        state.error = Some(error);
                    },
                });
            }
        );
        builder.addCase(
            handleGetAllAccessControlByPersonThunk.rejected,
            (state) => {
                state.isLoading = false;
                state.error = Some({ general: ["Error call Api"] });
            }
        );
        builder.addCase(
            handleGetAccessibleControlPointThunk.pending,
            (state) => {
                state.isLoading = true;
                state.error = None;
            }
        );
        builder.addCase(
            handleGetAccessibleControlPointThunk.fulfilled,
            (state, action) => {
                state.isLoading = false;
                action.payload.match({
                    ok: (resData) => {
                        state.dataAccessibleControlPoint = resData.data;
                        state.error = None;
                    },
                    err: (error) => {
                        state.dataAccessibleControlPoint = [];
                        state.error = Some(error);
                    },
                });
            }
        );
        builder.addCase(
            handleGetAccessibleControlPointThunk.rejected,
            (state) => {
                state.isLoading = false;
                state.error = Some({ general: ["Error call Api"] });
            }
        );
    },
});

export const selectDataAccessLog = (state: RootState) =>
    state.accessLog.dataAccessLog;
export const selectDataAccessLogByPersonId = (state: RootState) =>
    state.accessLog.dataAccessLogByPersonId;
export const selectLoading = (state: RootState) => state.accessLog.isLoading;
export const selectStaticAccessLog = (state: RootState) =>
    state.accessLog.staticLog;
export const selectAccessibleControlPoint = (state: RootState) =>
    state.accessLog.dataAccessibleControlPoint;
export const selectPagination = (state: RootState) => {
    return state.accessLog.pagination;
};
export const { initializeAccessLog } = accessLog.actions;
export default accessLog.reducer;
