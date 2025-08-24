import {
    fetchAllDiscountCodes,
    fetchAllPurchasedPackageService,
    handleCancelPaymentService,
    handleGetPackageService,
    handleRegisterPackageService,
} from "@/service/Package/package.service";
import type { IBEData, IPagination } from "@/types/common.type";
import type { TPram } from "@/types/employee.type";
import type { GenericErrors } from "@/types/error.type";
import type { IDataPackages } from "@/types/package.type";
import type {
    IAllPayment,
    IDataCancelPayment,
    IDiscountCodeBE,
    IFERegisterPackage,
    IServicePackagePurchased,
} from "@/types/servicePacket";
import type { Result } from "@hqoss/monads";
import { createAsyncThunk } from "@reduxjs/toolkit";

export const fetchAllPackageThunk = createAsyncThunk<
    Result<IBEData<IDataPackages>, GenericErrors>,
    IPagination
>("listPackage", async ({ page = 0, size = 5 }: IPagination) => {
    return await handleGetPackageService(page, size);
});

export const handleRegisterPackageThunk = createAsyncThunk<
    Result<IBEData<IAllPayment>, GenericErrors>,
    IFERegisterPackage
>(
    "registerPackage",
    async ({ locationName, area, packageId, discountCodeId }) => {
        return await handleRegisterPackageService(
            packageId,
            locationName,
            area,
            discountCodeId!
        );
    }
);

export const handleFetchDiscountPackageThunk = createAsyncThunk<
    Result<IBEData<IDiscountCodeBE>, GenericErrors>
>("allDiscount", async () => {
    return await fetchAllDiscountCodes();
});

export const handleGetAllPurchasedPackageServiceThunk = createAsyncThunk<
    Result<IBEData<IServicePackagePurchased>, GenericErrors>,
    TPram
>("getAllPackageService", async ({ page = 1, size = 2 }: TPram) => {
    console.log("Page", page);

    return await fetchAllPurchasedPackageService(page, size);
});

export const handleCancelPaymentThunk = createAsyncThunk<
    Result<IBEData<IDataCancelPayment>, GenericErrors>,
    string
>("cancelPayment", async (paymentId: string) => {
    return await handleCancelPaymentService(paymentId);
});
