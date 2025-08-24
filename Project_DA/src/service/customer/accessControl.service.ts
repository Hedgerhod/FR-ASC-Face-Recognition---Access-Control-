import type { IFormDataGrantFull } from "@/pages/CustomerPage/EmployeeDetail/Calendar/GrantFullRightsModel";
import {
    dataBeAccessControl,
    summaryAccessLogDecoder,
    type IDataBEAccessControl,
    type IFilterDataAccessLog,
    type ISummaryAccessLog,
} from "@/types/accessControl.type";
import {
    scheduleGuardDecoder,
    type IScheduleGuard,
} from "@/types/calendar.type";
import {
    STATUS_CODE,
    withApiResponseNewV2,
    type IBEData,
} from "@/types/common.type";
import {
    dataCreateControlPointDecoder,
    type IFormNewControlPoint,
} from "@/types/controlPoint.type";
import type { GenericErrors } from "@/types/error.type";
import { createServiceAxios } from "@/utils/axiosInstance";
import { getUrlMultiFilter } from "@/utils/utils";
import { Err, Ok, type Result } from "@hqoss/monads";
import { array, boolean, string } from "decoders";

const accessControlApi = createServiceAxios("accessLog");
const customerApi = createServiceAxios("customer");

export const handleGetAllAccessControlService = async (
    customerPackageId: number
): Promise<Result<IBEData<IDataBEAccessControl>, GenericErrors>> => {
    try {
        const { data } = await accessControlApi.get(
            `access-logs?customerPackageId=${customerPackageId}&size=100`,
            {
                withCredentials: true,
            }
        );

        const decoder = withApiResponseNewV2(dataBeAccessControl).verify(data);
        if (decoder.statusCode != STATUS_CODE.OK) {
            return Err({ general: [decoder.message] });
        }

        return Ok(decoder);
    } catch {
        return Err({ generic: ["Error Service"] });
    }
};

export const handleGetAllAccessControlByPersonService = async (
    personId: string,
    page: number,
    size: number
): Promise<Result<IBEData<IDataBEAccessControl>, GenericErrors>> => {
    try {
        const { data } = await accessControlApi.get(
            `access-logs/by-person/${personId}?page=${page}&size=${size}`,
            {
                withCredentials: true,
            }
        );
        const decoder = withApiResponseNewV2(dataBeAccessControl).verify(data);
        if (decoder.statusCode != STATUS_CODE.OK) {
            return Err({ general: [decoder.message] });
        }
        return Ok(decoder);
    } catch {
        return Err({ generic: ["Error Service"] });
    }
};

export const handleGetStatisticsLogService = async (
    customerPackageId: string
): Promise<Result<IBEData<ISummaryAccessLog>, GenericErrors>> => {
    try {
        const { data } = await accessControlApi.get(
            `access-logs/summary/${customerPackageId}`,
            {
                withCredentials: true,
            }
        );

        const decoder = withApiResponseNewV2(summaryAccessLogDecoder).verify(
            data
        );
        if (decoder.statusCode != STATUS_CODE.OK) {
            return Err({ general: [decoder.message] });
        }
        return Ok(decoder);
    } catch {
        return Err({ generic: ["Error Service"] });
    }
};

export const handleFilterPersonAccessLog = async (
    filterElement: Partial<IFilterDataAccessLog>
): Promise<Result<IBEData<IDataBEAccessControl>, GenericErrors>> => {
    try {
        const { data } = await accessControlApi.get(
            `access-logs/search?${getUrlMultiFilter(filterElement)}`,
            { withCredentials: true }
        );
        const decoder = withApiResponseNewV2(dataBeAccessControl).verify(data);
        if (decoder.statusCode != STATUS_CODE.OK) {
            return Err({ general: [decoder.message] });
        }
        return Ok(decoder);
    } catch (error: unknown) {
        console.error(error);
        return Err({ generic: ["Error Service"] });
    }
};

export const handleGetAccessibleControlPoint = async (
    personId: string
): Promise<Result<IBEData<IFormNewControlPoint[]>, GenericErrors>> => {
    try {
        const { data } = await customerApi.get(
            `registered-persons/${personId}/accessible-control-points`,
            { withCredentials: true }
        );
        const decoder = withApiResponseNewV2(
            array(dataCreateControlPointDecoder)
        ).verify(data);
        if (decoder.statusCode != STATUS_CODE.OK) {
            return Err({ general: [decoder.message] });
        }
        return Ok(decoder);
    } catch (error: unknown) {
        console.error(error);
        return Err({ generic: ["Error Service"] });
    }
};

export const handleGetScheduleGuard = async (
    personId: number
): Promise<Result<IBEData<IScheduleGuard>, GenericErrors>> => {
    try {
        const { data } = await customerApi.get(
            `guard-schedules/guard/${personId}`,
            {
                withCredentials: true,
            }
        );
        const decoder = withApiResponseNewV2(scheduleGuardDecoder).verify(data);
        if (decoder.statusCode != STATUS_CODE.OK) {
            return Err({ general: [decoder.message] });
        }
        return Ok(decoder);
    } catch (error: unknown) {
        console.error(error);
        return Err({ generic: ["Error Service"] });
    }
};

export const handleGrantFullRightsAccess = async (
    dataForm: IFormDataGrantFull
): Promise<Result<IBEData<string>, GenericErrors>> => {
    try {
        const { data } = await customerApi.post(
            `guard-schedules/full-access/grant`,
            dataForm,
            {
                withCredentials: true,
                headers: {
                    "Content-Type": "application/json",
                },
            }
        );
        const decoder = withApiResponseNewV2(string).verify(data);
        if (decoder.statusCode != STATUS_CODE.OK) {
            return Err({ general: [decoder.message] });
        }
        return Ok(decoder);
    } catch (error: unknown) {
        console.error(error);
        return Err({ generic: ["Error Service"] });
    }
};

export const handleCheckIsGrantFullRightsAccess = async (
    guardId: string,
    customerPackageId: string
): Promise<Result<IBEData<boolean>, GenericErrors>> => {
    try {
        const { data } = await customerApi.get(
            `guard-schedules/full-access/check?guardId=${guardId}&customerPackageId=${customerPackageId}`,
            {
                withCredentials: true,
            }
        );
        const decoder = withApiResponseNewV2(boolean).verify(data);
        if (decoder.statusCode != STATUS_CODE.OK) {
            return Err({ general: [decoder.message] });
        }
        return Ok(decoder);
    } catch (error: unknown) {
        console.error(error);
        return Err({ generic: ["Error Service"] });
    }
};

export const handleCancelGrantFullAccess = async (
    guardId: string,
    customerPackageId: string
): Promise<Result<IBEData<string>, GenericErrors>> => {
    try {
        const { data } = await customerApi.post(
            `guard-schedules/full-access/revoke?guardId=${guardId}&customerPackageId=${customerPackageId}`,
            {
                withCredentials: true,
            }
        );
        const decoder = withApiResponseNewV2(string).verify(data);
        if (decoder.statusCode != STATUS_CODE.OK) {
            return Err({ general: [decoder.message] });
        }
        return Ok(decoder);
    } catch (error: unknown) {
        console.error(error);
        return Err({ generic: ["Error Service"] });
    }
};

// Export access logs service
export const exportAccessLogsService = async (
    customerPackageId: number,
    filter?: Partial<IFilterDataAccessLog>
): Promise<Result<Blob, GenericErrors>> => {
    try {
        const params = new URLSearchParams();
        params.append("customerPackageId", customerPackageId.toString());

        if (filter) {
            if (filter.personName)
                params.append("personName", filter.personName);
            if (filter.controlPointId)
                params.append(
                    "controlPointId",
                    filter.controlPointId.toString()
                );
            if (filter.accessResult)
                params.append("accessResult", filter.accessResult);
            if (filter.accessDirection)
                params.append("accessDirection", filter.accessDirection);
            if (filter.startTime) params.append("startTime", filter.startTime);
            if (filter.endTime) params.append("endTime", filter.endTime);
        }

        const { data } = await accessControlApi.get(
            `excel/export/search?${params.toString()}`,
            {
                responseType: "blob",
                withCredentials: true,
            }
        );

        return Ok(data);
    } catch (error) {
        console.error("Export error:", error);
        return Err({ generic: ["Error exporting access logs"] });
    }
};
