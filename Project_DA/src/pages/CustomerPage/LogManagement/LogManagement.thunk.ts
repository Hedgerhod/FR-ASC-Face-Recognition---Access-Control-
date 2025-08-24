import {
    handleFilterPersonAccessLog,
    handleGetAccessibleControlPoint,
    handleGetAllAccessControlByPersonService,
    handleGetAllAccessControlService,
    handleGetStatisticsLogService,
} from "@/service/customer/accessControl.service";
import {
    type IAccessLogByPersonId,
    type IDataBEAccessControl,
    type IFilterDataAccessLog,
    type ISummaryAccessLog,
} from "@/types/accessControl.type";
import type { IBEData } from "@/types/common.type";
import type { IFormNewControlPoint } from "@/types/controlPoint.type";
import type { GenericErrors } from "@/types/error.type";
import type { Result } from "@hqoss/monads";
import { createAsyncThunk } from "@reduxjs/toolkit";

export const fetchAllAccessLogByCustomerPackageIdThunk = createAsyncThunk<
    Result<IBEData<IDataBEAccessControl>, GenericErrors>,
    number
>("accessLogByCustomerPackageId", async (customerPackageId: number) => {
    return await handleGetAllAccessControlService(customerPackageId);
});

export const fetchAllStatisticsLogThunk = createAsyncThunk<
    Result<IBEData<ISummaryAccessLog>, GenericErrors>,
    string
>("statisticsLog", async (customerPackageId) => {
    return await handleGetStatisticsLogService(customerPackageId);
});

export const filterFetchAllAccessLogThunk = createAsyncThunk<
    Result<IBEData<IDataBEAccessControl>, GenericErrors>,
    Partial<IFilterDataAccessLog>
>(
    "filterAllAccessLog",
    async (filterElement: Partial<IFilterDataAccessLog>) => {
        return await handleFilterPersonAccessLog(filterElement);
    }
);

export const handleGetAllAccessControlByPersonThunk = createAsyncThunk<
    Result<IBEData<IDataBEAccessControl>, GenericErrors>,
    IAccessLogByPersonId
>(
    "getControlPointByPersonId",
    async ({ personId, page = 0, size = 5 }: IAccessLogByPersonId) => {
        return await handleGetAllAccessControlByPersonService(
            personId,
            page,
            size
        );
    }
);

export const handleGetAccessibleControlPointThunk = createAsyncThunk<
    Result<IBEData<IFormNewControlPoint[]>, GenericErrors>,
    string
>("getAccessibleControlPoint", async (personId: string) => {
    return await handleGetAccessibleControlPoint(personId);
});
