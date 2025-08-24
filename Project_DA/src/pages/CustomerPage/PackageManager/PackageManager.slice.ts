import {
    InitDataChildrenBERegisterPackage,
    initDataSuccessDeactivate,
} from "@/data/employee.data";
import {
    InitDataInfoDataUpdateServicePackage,
    InitDataRenewServicePackage,
    type IPackageDetailManagerSlice,
} from "@/types/servicePacket";
import { None, Some } from "@hqoss/monads";
import { createSlice } from "@reduxjs/toolkit";
import {
    handleCancelDeactivateServicePackageThunk,
    handleCancelRenewServicePackageThunk,
    handleCancelUpdateServicePackageThunk,
    handleConfirmDeactivateServicePackageThunk,
    handleConfirmRenewServicePackageThunk,
    handleConfirmUpdateServicePackageThunk,
    handleDeactivateServicePackageThunk,
    handleGetPackageServiceByCustomerPackageIdThunk,
    handleRenewPackageThunk,
    handleUpdatePackageThunk,
} from "./PackageManager.thunk";
import type { RootState } from "@/store/store";

const initialState: IPackageDetailManagerSlice = {
    packageServiceByCustomerPackageId: InitDataChildrenBERegisterPackage,
    dataSuccessDeactivate: initDataSuccessDeactivate,
    dataInfoUpdatePackage: InitDataInfoDataUpdateServicePackage,
    dataInfoRenewPackage: InitDataRenewServicePackage,
    isLoading: false,
    message: "",
    error: None,
};

const packageDetailManager = createSlice({
    name: "packageDetail",
    initialState,
    reducers: {
        initializePackageDetail: () => initialState,
    },
    extraReducers(builder) {
        builder.addCase(
            handleGetPackageServiceByCustomerPackageIdThunk.pending,
            (state) => {
                state.isLoading = true;
                state.error = None;
            }
        );
        builder.addCase(
            handleGetPackageServiceByCustomerPackageIdThunk.fulfilled,
            (state, action) => {
                state.isLoading = false;
                action.payload.match({
                    ok: (list) => {
                        state.packageServiceByCustomerPackageId = list.data!;
                        state.error = None;
                    },
                    err: (error) => {
                        state.error = Some(error);
                    },
                });
            }
        );
        builder.addCase(
            handleGetPackageServiceByCustomerPackageIdThunk.rejected,
            (state) => {
                state.isLoading = false;
                state.error = Some({ general: ["Error call Api slice"] });
            }
        );
        builder.addCase(
            handleDeactivateServicePackageThunk.pending,
            (state) => {
                state.isLoading = true;
                state.error = None;
            }
        );
        builder.addCase(
            handleDeactivateServicePackageThunk.fulfilled,
            (state) => {
                state.isLoading = false;
            }
        );
        builder.addCase(
            handleDeactivateServicePackageThunk.rejected,
            (state) => {
                state.isLoading = false;
                state.error = Some({ general: ["Error call Api slice"] });
            }
        );
        builder.addCase(
            handleConfirmDeactivateServicePackageThunk.pending,
            (state) => {
                state.isLoading = true;
                state.error = None;
            }
        );
        builder.addCase(
            handleConfirmDeactivateServicePackageThunk.fulfilled,
            (state, action) => {
                state.isLoading = false;
                action.payload.match({
                    ok: (data) => {
                        state.dataSuccessDeactivate = data.data;
                        state.message = data.message;
                        state.error = None;
                    },
                    err: (err) => {
                        state.error = Some(err);
                    },
                });
            }
        );
        builder.addCase(
            handleConfirmDeactivateServicePackageThunk.rejected,
            (state) => {
                state.isLoading = false;
                state.error = Some({ general: ["Error call Api slice"] });
            }
        );
        builder.addCase(
            handleCancelDeactivateServicePackageThunk.pending,
            (state) => {
                state.isLoading = true;
                state.error = None;
            }
        );
        builder.addCase(
            handleCancelDeactivateServicePackageThunk.fulfilled,
            (state) => {
                state.isLoading = false;
            }
        );
        builder.addCase(
            handleCancelDeactivateServicePackageThunk.rejected,
            (state) => {
                state.isLoading = false;
                state.error = Some({ general: ["Error call Api slice"] });
            }
        );
        builder.addCase(handleUpdatePackageThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(handleUpdatePackageThunk.fulfilled, (state, action) => {
            state.isLoading = false;
            action.payload.match({
                ok: (value) => {
                    state.dataInfoUpdatePackage = value.data;
                },
                err: (error) => {
                    state.error = Some(error);
                },
            });
        });
        builder.addCase(handleUpdatePackageThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(
            handleConfirmUpdateServicePackageThunk.pending,
            (state) => {
                state.isLoading = true;
                state.error = None;
            }
        );
        builder.addCase(
            handleConfirmUpdateServicePackageThunk.fulfilled,
            (state) => {
                state.isLoading = false;
            }
        );
        builder.addCase(
            handleConfirmUpdateServicePackageThunk.rejected,
            (state) => {
                state.isLoading = false;
                state.error = Some({ general: ["Error call Api slice"] });
            }
        );
        builder.addCase(
            handleCancelUpdateServicePackageThunk.pending,
            (state) => {
                state.isLoading = true;
                state.error = None;
            }
        );
        builder.addCase(
            handleCancelUpdateServicePackageThunk.fulfilled,
            (state) => {
                state.isLoading = false;
            }
        );
        builder.addCase(
            handleCancelUpdateServicePackageThunk.rejected,
            (state) => {
                state.isLoading = false;
                state.error = Some({ general: ["Error call Api slice"] });
            }
        );
        builder.addCase(handleRenewPackageThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(handleRenewPackageThunk.fulfilled, (state, action) => {
            state.isLoading = false;
            action.payload.match({
                ok: (list) => {
                    state.dataInfoRenewPackage = list.data!;
                    state.error = None;
                },
                err: (error) => {
                    state.error = Some(error);
                },
            });
        });
        builder.addCase(handleRenewPackageThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(
            handleCancelRenewServicePackageThunk.pending,
            (state) => {
                state.isLoading = true;
                state.error = None;
            }
        );
        builder.addCase(
            handleCancelRenewServicePackageThunk.fulfilled,
            (state) => {
                state.isLoading = false;
            }
        );
        builder.addCase(
            handleCancelRenewServicePackageThunk.rejected,
            (state) => {
                state.isLoading = false;
                state.error = Some({ general: ["Error call Api slice"] });
            }
        );
        builder.addCase(
            handleConfirmRenewServicePackageThunk.pending,
            (state) => {
                state.isLoading = true;
                state.error = None;
            }
        );
        builder.addCase(
            handleConfirmRenewServicePackageThunk.fulfilled,
            (state) => {
                state.isLoading = false;
            }
        );
        builder.addCase(
            handleConfirmRenewServicePackageThunk.rejected,
            (state) => {
                state.isLoading = false;
                state.error = Some({ general: ["Error call Api slice"] });
            }
        );
    },
});

export const selectPackageService = (state: RootState) =>
    state.packageDetailManager.packageServiceByCustomerPackageId;
export const selectLoading = (state: RootState) =>
    state.packageDetailManager.isLoading;
export const selectMessage = (state: RootState) =>
    state.packageDetailManager.message;
export const selectDataSuccessDeactivate = (state: RootState) =>
    state.packageDetailManager.dataSuccessDeactivate;
export const selectInfoDataUpdate = (state: RootState) =>
    state.packageDetailManager.dataInfoUpdatePackage;
export const selectInfoDataRenew = (state: RootState) =>
    state.packageDetailManager.dataInfoRenewPackage;

export const { initializePackageDetail } = packageDetailManager.actions;
export default packageDetailManager.reducer;
