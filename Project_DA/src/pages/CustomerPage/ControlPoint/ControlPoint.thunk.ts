import {
    fetchAllControlPointService,
    handleCreateControlPointService,
    handleGetAllControlPointServiceByCustomerPackageId,
    handleUpdateControlPointService,
    handleDeleteControlPointService,
    handleSearchControlPointsByNameService,
    handleDeleteControlPointRuleService,
    handleGetAllControlPointServiceUnassignedByCustomerPackageId,
} from "@/service/customer/controlPoint.service";
import type { IBEData, IGetDataBe } from "@/types/common.type";
import type {
    IBEControlPointFromAPI,
    IControlPointsByCustomerPackageId,
    IDataBEAllControlPoint,
    IFormNewControlPoint,
} from "@/types/controlPoint.type";
import type { GenericErrors } from "@/types/error.type";
import type { Result } from "@hqoss/monads";
import { createAsyncThunk } from "@reduxjs/toolkit";

export const createControlPointThunk = createAsyncThunk<
    Result<IBEData<IBEControlPointFromAPI>, GenericErrors>,
    IFormNewControlPoint
>("createControlPoint", async (dataForm: IFormNewControlPoint) => {
    return await handleCreateControlPointService(dataForm);
});

export const updateControlPointThunk = createAsyncThunk<
    Result<IBEData<IBEControlPointFromAPI>, GenericErrors>,
    { id: number; data: IFormNewControlPoint }
>("updateControlPoint", async ({ id, data }) => {
    return await handleUpdateControlPointService(id, data);
});

export const deleteControlPointThunk = createAsyncThunk<
    Result<IBEData<{ message: string }>, GenericErrors>,
    number
>("deleteControlPoint", async (controlPointId: number) => {
    return await handleDeleteControlPointService(controlPointId);
});

export const fetchAllControlPointThunk = createAsyncThunk<
    Result<IBEData<IDataBEAllControlPoint>, GenericErrors>
>("fetchAllControlPoint", async () => {
    return await fetchAllControlPointService();
});

export const fetchAllControlPointByCustomerPackageThunk = createAsyncThunk<
    Result<IGetDataBe<IControlPointsByCustomerPackageId>, GenericErrors>,
    number
>(
    "fetchAllControlPointByCustomerPackage",
    async (customerPackageId: number) => {
        return await handleGetAllControlPointServiceByCustomerPackageId(
            customerPackageId
        );
    }
);

export const handleGetAllControlPointServiceUnassignedByCustomerPackageIdThunk =
    createAsyncThunk<
        Result<IGetDataBe<IBEControlPointFromAPI[]>, GenericErrors>,
        number
    >(
        "fetchAllControlPointUnassignedByCustomerPackage",
        async (customerPackageId: number) => {
            return await handleGetAllControlPointServiceUnassignedByCustomerPackageId(
                customerPackageId
            );
        }
    );

export const searchControlPointsByNameThunk = createAsyncThunk<
    Result<IGetDataBe<IControlPointsByCustomerPackageId>, GenericErrors>,
    { customerPackageId: number; name: string; page?: number; size?: number }
>(
    "searchControlPointsByName",
    async ({ customerPackageId, name, page = 0, size = 10 }) => {
        return await handleSearchControlPointsByNameService(
            customerPackageId,
            name,
            page,
            size
        );
    }
);

export const handleDeleteControlPointRuleThunk = createAsyncThunk<
    Result<IBEData<string>, GenericErrors>,
    number
>("deleteControlPointRule", async (controlPointRuleId: number) => {
    return await handleDeleteControlPointRuleService(controlPointRuleId);
});
