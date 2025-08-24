import type { IEmployeeDetailSlice } from "@/types/employee.type";
import { createSlice } from "@reduxjs/toolkit";
import { None, Some } from "@hqoss/monads";
import type { RootState } from "@/store/store";
import {
    defaultAssignedZones,
    defaultEmployeeDetail,
    defaultSchedulesGuard,
} from "@/data/employee.data";
import {
    fetchEmployeeById,
    handleCancelGrantFullAccessThunk,
    handleCheckIsGrantFullRightsAccessThunk,
    handleGetDetailAssignedZonesThunk,
    handleGetScheduleGuardThunk,
    handleGrantFullRightsAccessThunk,
} from "./EmployeeDetail.thunk";

const initialState: IEmployeeDetailSlice = {
    dataEmployeeDetail: defaultEmployeeDetail,
    dataScheduleGuard: defaultSchedulesGuard,
    dataAssignedZones: defaultAssignedZones,
    isFullGrantAccess: false,
    selectedEmployee: 0,
    isLoading: false,
    error: None,
};
const employeeDetail = createSlice({
    name: "employeeDetail",
    initialState,
    reducers: {
        initializeEmployeeDetail: () => initialState,
    },
    extraReducers: (builder) => {
        builder.addCase(fetchEmployeeById.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(fetchEmployeeById.fulfilled, (state, action) => {
            state.isLoading = false;
            action.payload.match({
                ok: (data) => {
                    state.dataEmployeeDetail = data;
                    state.error = None;
                },
                err: (error) => {
                    state.error = Some(error);
                },
            });
        });
        builder.addCase(fetchEmployeeById.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api"] });
        });
        builder.addCase(handleGetScheduleGuardThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(
            handleGetScheduleGuardThunk.fulfilled,
            (state, action) => {
                state.isLoading = false;
                action.payload.match({
                    ok: (data) => {
                        state.dataScheduleGuard = data.data;
                        state.error = None;
                    },
                    err: (error) => {
                        state.error = Some(error);
                    },
                });
            }
        );
        builder.addCase(handleGetScheduleGuardThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api"] });
        });
        builder.addCase(handleGrantFullRightsAccessThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(
            handleGrantFullRightsAccessThunk.fulfilled,
            (state, action) => {
                state.isLoading = false;
                action.payload.match({
                    ok: (data) => {
                        console.log(data);
                        state.error = None;
                    },
                    err: (error) => {
                        state.error = Some(error);
                    },
                });
            }
        );
        builder.addCase(handleGrantFullRightsAccessThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api"] });
        });
        builder.addCase(
            handleCheckIsGrantFullRightsAccessThunk.pending,
            (state) => {
                state.isLoading = true;
                state.error = None;
            }
        );
        builder.addCase(
            handleCheckIsGrantFullRightsAccessThunk.fulfilled,
            (state, action) => {
                state.isLoading = false;
                action.payload.match({
                    ok: (data) => {
                        state.isFullGrantAccess = Boolean(data.data);
                        state.error = None;
                    },
                    err: (error) => {
                        state.error = Some(error);
                    },
                });
            }
        );
        builder.addCase(
            handleCheckIsGrantFullRightsAccessThunk.rejected,
            (state) => {
                state.isLoading = false;
                state.error = Some({ general: ["Error call Api"] });
            }
        );
        builder.addCase(handleCancelGrantFullAccessThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(
            handleCancelGrantFullAccessThunk.fulfilled,
            (state, action) => {
                state.isLoading = false;
                action.payload.match({
                    ok: (data) => {
                        console.log(data);
                        state.error = None;
                    },
                    err: (error) => {
                        state.error = Some(error);
                    },
                });
            }
        );
        builder.addCase(handleCancelGrantFullAccessThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api"] });
        });
        builder.addCase(handleGetDetailAssignedZonesThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(
            handleGetDetailAssignedZonesThunk.fulfilled,
            (state, action) => {
                state.isLoading = false;
                action.payload.match({
                    ok: (data) => {
                        state.dataAssignedZones = data.data;
                        state.error = None;
                    },
                    err: (error) => {
                        state.error = Some(error);
                    },
                });
            }
        );
        builder.addCase(handleGetDetailAssignedZonesThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api"] });
        });
    },
});

export const selectEmployeeDetail = (state: RootState) =>
    state.employeeDetail.dataEmployeeDetail;
export const selectScheduleGuard = (state: RootState) =>
    state.employeeDetail.dataScheduleGuard;
export const selectIsFullGrantAccess = (state: RootState) =>
    state.employeeDetail.isFullGrantAccess;
export const selectLoading = (state: RootState) =>
    state.employeeDetail.isLoading;
export const selectError = (state: RootState) => state.employeeDetail.error;
export const selectAssignedZones = (state: RootState) =>
    state.employeeDetail.dataAssignedZones;

export const { initializeEmployeeDetail } = employeeDetail.actions;
export default employeeDetail.reducer;
