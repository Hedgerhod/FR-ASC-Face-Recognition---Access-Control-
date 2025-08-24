import type { IPackageManageSlice } from "@/types/servicePacket";
import { None, Some } from "@hqoss/monads";
import { createSlice } from "@reduxjs/toolkit";
import {
    fetchAllPackageThunk,
    handleCancelPaymentThunk,
    handleFetchDiscountPackageThunk,
    handleGetAllPurchasedPackageServiceThunk,
    handleRegisterPackageThunk,
} from "./ServicePlans.thunk";
import type { RootState } from "@/store/store";
import {
    InitDataChildrenBERegisterPackage,
    InitDataPayment,
} from "@/data/employee.data";

const initialState: IPackageManageSlice = {
    listPackage: [],
    listPackagePurchased: [],
    customerPackageInfo: InitDataChildrenBERegisterPackage,
    paymentInfo: InitDataPayment,
    listDiscount: [],
    isLoading: false,
    message: "",
    error: None,
    pagination: {
        page: 1,
        pageSize: 10,
        totalPages: 0,
        totalItems: 0,
    },
    isShowListOption: false,
};

const servicePackageManagement = createSlice({
    name: "package",
    initialState,
    reducers: {
        initializePackage: () => initialState,
    },
    extraReducers(builder) {
        builder.addCase(fetchAllPackageThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(fetchAllPackageThunk.fulfilled, (state, action) => {
            state.isLoading = false;
            action.payload.match({
                ok: (list) => {
                    state.listPackage = list.data!.content;
                    state.error = None;
                },
                err: (error) => {
                    state.listPackage = [];
                    state.error = Some(error);
                },
            });
        });
        builder.addCase(fetchAllPackageThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(handleRegisterPackageThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(
            handleRegisterPackageThunk.fulfilled,
            (state, action) => {
                state.isLoading = false;
                action.payload.match({
                    ok: (_data) => {
                        state.customerPackageInfo = _data.data.customerPackage;
                        state.paymentInfo = _data.data.payment;
                        state.error = None;
                    },
                    err: (error) => {
                        state.error = Some(error);
                    },
                });
            }
        );
        builder.addCase(handleRegisterPackageThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(handleFetchDiscountPackageThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(
            handleFetchDiscountPackageThunk.fulfilled,
            (state, action) => {
                state.isLoading = false;
                action.payload.match({
                    ok: (data) => {
                        state.listDiscount = data.data!.content;
                        state.error = None;
                    },
                    err: (error) => {
                        state.error = Some(error);
                    },
                });
            }
        );
        builder.addCase(handleFetchDiscountPackageThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(
            handleGetAllPurchasedPackageServiceThunk.pending,
            (state) => {
                state.isLoading = true;
                state.error = None;
            }
        );
        builder.addCase(
            handleGetAllPurchasedPackageServiceThunk.fulfilled,
            (state, action) => {
                state.isLoading = false;

                action.payload.match({
                    ok: (list) => {
                        state.listPackagePurchased = list.data!.content;
                        state.pagination.totalPages = list.data!.totalPages;
                        state.pagination.pageSize = list.data!.pageSize;
                        state.pagination.totalItems = list.data!.totalElements;
                        state.error = None;
                    },
                    err: (error) => {
                        state.error = Some(error);
                    },
                });
            }
        );
        builder.addCase(
            handleGetAllPurchasedPackageServiceThunk.rejected,
            (state) => {
                state.isLoading = false;
                state.error = Some({ general: ["Error call Api slice"] });
            }
        );
        builder.addCase(handleCancelPaymentThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(handleCancelPaymentThunk.fulfilled, (state, action) => {
            state.isLoading = false;
            action.payload.match({
                ok: () => {
                    state.error = None;
                },
                err: (error) => {
                    state.error = Some(error);
                },
            });
        });
        builder.addCase(handleCancelPaymentThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
    },
});

export const selectListPackage = (state: RootState) =>
    state.servicePlans.listPackage;
export const selectListDiscount = (state: RootState) =>
    state.servicePlans.listDiscount;
export const selectListPackagePurchased = (state: RootState) =>
    state.servicePlans.listPackagePurchased;
export const selectPaymentInfo = (state: RootState) =>
    state.servicePlans.paymentInfo;
export const selectCustomerPackageInfo = (state: RootState) =>
    state.servicePlans.customerPackageInfo;
export const selectLoading = (state: RootState) => state.servicePlans.isLoading;
export const selectPagination = (state: RootState) =>
    state.servicePlans.pagination;
export const { initializePackage } = servicePackageManagement.actions;
export default servicePackageManagement.reducer;
