import {
    handleCancelGrantFullAccess,
    handleCheckIsGrantFullRightsAccess,
    handleGetScheduleGuard,
    handleGrantFullRightsAccess,
} from "@/service/customer/accessControl.service";
import { getEmployeeRegisteredPersonById } from "@/service/customer/employee.service";
import type { IScheduleGuard } from "@/types/calendar.type";
import type { IBEData } from "@/types/common.type";
import type { IEmployeeDetail, IGuardParam } from "@/types/employee.type";
import type { GenericErrors } from "@/types/error.type";
import type { Result } from "@hqoss/monads";
import { createAsyncThunk } from "@reduxjs/toolkit";
import type { IFormDataGrantFull } from "./Calendar/GrantFullRightsModel";
import type { IAssignedZones } from "@/types/controlPoint.type";
import { handleGetDetailAssignedZones } from "@/service/customer/controlPoint.service";

export const fetchEmployeeById = createAsyncThunk<
    Result<IEmployeeDetail, GenericErrors>,
    number
>("getEmployeeById", async (employeeId: number) => {
    return await getEmployeeRegisteredPersonById(employeeId);
});

export const handleGetScheduleGuardThunk = createAsyncThunk<
    Result<IBEData<IScheduleGuard>, GenericErrors>,
    number
>("getScheduleGuard", async (employeeId: number) => {
    return await handleGetScheduleGuard(employeeId);
});

export const handleGrantFullRightsAccessThunk = createAsyncThunk<
    Result<IBEData<string>, GenericErrors>,
    IFormDataGrantFull
>("grantFullRightsAccess", async (dataForm: IFormDataGrantFull) => {
    return await handleGrantFullRightsAccess(dataForm);
});

export const handleCheckIsGrantFullRightsAccessThunk = createAsyncThunk<
    Result<IBEData<boolean>, GenericErrors>,
    IGuardParam
>(
    "checkIsGrantFullRightsAccess",
    async ({ guardId, customerPackageId }: IGuardParam) => {
        return await handleCheckIsGrantFullRightsAccess(
            guardId,
            customerPackageId
        );
    }
);

export const handleCancelGrantFullAccessThunk = createAsyncThunk<
    Result<IBEData<string>, GenericErrors>,
    IGuardParam
>(
    "handleCancelGrantFullAccess",
    async ({ guardId, customerPackageId }: IGuardParam) => {
        return await handleCancelGrantFullAccess(guardId, customerPackageId);
    }
);

export const handleGetDetailAssignedZonesThunk = createAsyncThunk<
    Result<IBEData<IAssignedZones>, GenericErrors>,
    { idControlPoint: number; personId: number }
>("getDetailAssignedZones", async ({ idControlPoint, personId }) => {
    return await handleGetDetailAssignedZones(idControlPoint, personId);
});
