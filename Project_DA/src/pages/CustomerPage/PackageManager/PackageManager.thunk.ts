import {
    handleCancelDeactivateServicePackage,
    handleCancelRenewServicePackage,
    handleCancelUpdateServicePackage,
    handleConfirmDeactivateServicePackage,
    handleConfirmRenewServicePackage,
    handleConfirmUpdateServicePackage,
    handleDeactivateServicePackageService,
    handleGetPackageServiceByCustomerPackageIdService,
    handleRenewServicePackage,
    handleUpdatePackageService,
} from "@/service/Package/package.service";
import type { IBEData } from "@/types/common.type";
import type { GenericErrors } from "@/types/error.type";
import type {
    ICancelRenewPackage,
    ICancelUpdatePackage,
    IConfirmRenewPackage,
    IDataBEUpdate,
    IDataChildrenBERegisterPackage,
    IDataConfirmDeactivateService,
    IDataConfirmUpdatePackageService,
    IDataDeactivateQuote,
    IDataUpdatePackage,
    IFEDeactivateServicePackage,
    IRenewPackage,
} from "@/types/servicePacket";
import type { Result } from "@hqoss/monads";
import { createAsyncThunk } from "@reduxjs/toolkit";

export const handleGetPackageServiceByCustomerPackageIdThunk = createAsyncThunk<
    Result<IBEData<IDataChildrenBERegisterPackage>, GenericErrors>,
    string
>("getPackageServiceByPackageId", async (customerPackageId: string) => {
    return await handleGetPackageServiceByCustomerPackageIdService(
        customerPackageId
    );
});

export const handleDeactivateServicePackageThunk = createAsyncThunk<
    Result<IBEData<IDataDeactivateQuote>, GenericErrors>,
    IFEDeactivateServicePackage
>(
    "deactivateServicePackage",
    async ({
        customerPackageId,
        cancellationReason,
        additionalNotes,
    }: IFEDeactivateServicePackage) => {
        return await handleDeactivateServicePackageService(
            customerPackageId,
            cancellationReason,
            additionalNotes
        );
    }
);

export const handleConfirmDeactivateServicePackageThunk = createAsyncThunk<
    Result<IBEData<IDataConfirmDeactivateService>, GenericErrors>,
    string
>("confirmDeactivate", async (token_cancel: string) => {
    return await handleConfirmDeactivateServicePackage(token_cancel);
});

export const handleCancelDeactivateServicePackageThunk = createAsyncThunk<
    Result<IBEData<IDataConfirmDeactivateService>, GenericErrors>,
    string
>("cancelDeactivate", async (token_cancel: string) => {
    return await handleCancelDeactivateServicePackage(token_cancel);
});

export const handleUpdatePackageThunk = createAsyncThunk<
    Result<IBEData<IDataUpdatePackage>, GenericErrors>,
    IDataBEUpdate
>(
    "updatePackage",
    async ({ customerPackageId, newPackageId }: IDataBEUpdate) => {
        return await handleUpdatePackageService(
            customerPackageId,
            newPackageId
        );
    }
);

export const handleConfirmUpdateServicePackageThunk = createAsyncThunk<
    Result<IBEData<IDataConfirmUpdatePackageService>, GenericErrors>,
    string
>("confirmUpdate", async (token_cancel: string) => {
    return await handleConfirmUpdateServicePackage(token_cancel);
});

export const handleCancelUpdateServicePackageThunk = createAsyncThunk<
    Result<IBEData<ICancelUpdatePackage>, GenericErrors>,
    string
>("cancelUpdate", async (token_cancel: string) => {
    return await handleCancelUpdateServicePackage(token_cancel);
});

export const handleRenewPackageThunk = createAsyncThunk<
    Result<IBEData<IRenewPackage>, GenericErrors>,
    string
>("renewPackage", async (customerPackageId: string) => {
    return await handleRenewServicePackage(customerPackageId);
});

export const handleCancelRenewServicePackageThunk = createAsyncThunk<
    Result<IBEData<ICancelRenewPackage>, GenericErrors>,
    string
>("cancelRenew", async (token_cancel: string) => {
    return await handleCancelRenewServicePackage(token_cancel);
});

export const handleConfirmRenewServicePackageThunk = createAsyncThunk<
    Result<IBEData<IConfirmRenewPackage>, GenericErrors>,
    string
>("updateRenew", async (token_update: string) => {
    return await handleConfirmRenewServicePackage(token_update);
});
