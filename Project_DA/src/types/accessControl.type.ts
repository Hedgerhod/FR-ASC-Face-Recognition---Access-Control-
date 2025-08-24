import {
    array,
    boolean,
    iso8601,
    nullable,
    number,
    object,
    string,
    type Decoder,
} from "decoders";
import {
    pageAbleDecoder,
    sortDecoder,
    type ICommonPageAble,
    type IPagination,
} from "./common.type";
import type { Option } from "@hqoss/monads";
import type { GenericErrors } from "./error.type";
import type { IFormNewControlPoint } from "./controlPoint.type";

export interface IAccessLogDetail {
    id: number;
    registeredPersonId: number;
    personName: string;
    controlPointId: number;
    controlPointName: string;
    accessTime: Date;
    accessResult: string;
    accessDirection: string;
    createdAt: Date;
    updatedAt: Date;
}

export const AccessLogDetailDecoder: Decoder<IAccessLogDetail> = object({
    id: number,
    registeredPersonId: number,
    personName: string,
    controlPointId: number,
    controlPointName: string,
    accessTime: iso8601,
    accessResult: string,
    accessDirection: string,
    createdAt: iso8601,
    updatedAt: iso8601,
});

export interface IDataBEAccessControl extends ICommonPageAble {
    content: IAccessLogDetail[];
}
export const dataBeAccessControl: Decoder<IDataBEAccessControl> = object({
    content: array(AccessLogDetailDecoder),
    empty: boolean,
    first: boolean,
    last: boolean,
    number: number,
    numberOfElements: number,
    pageable: pageAbleDecoder,
    size: number,
    sort: array(sortDecoder),
    totalElements: number,
    totalPages: number,
});

export interface IPaginationAcc {
    page: number;
    pageSize: number;
    totalPages: number;
    totalItems: number;
}
export interface IInitialStateSlice {
    dataAccessLog: IAccessLogDetail[];
    dataAccessLogByPersonId: IAccessLogDetail[];
    dataAccessibleControlPoint: IFormNewControlPoint[];
    staticLog: ISummaryAccessLog;
    isLoading: boolean;
    pagination: IPaginationAcc;
    error: Option<GenericErrors>;
}

export interface ISummaryAccessLog {
    totalLogs: number;
    grantedLogs: number;
    deniedLogs: number;
    activeToday: number;
    checkInLogs: number;
    checkOutLogs: number;
}

export const summaryAccessLogDecoder: Decoder<ISummaryAccessLog> = object({
    totalLogs: number,
    grantedLogs: number,
    deniedLogs: number,
    activeToday: number,
    checkInLogs: number,
    checkOutLogs: number,
});

export interface IFilterDataAccessLog {
    customerPackageId: number;
    personId: number;
    controlPointId: number;
    accessResult: string;
    startTime: string;
    accessDirection: string;
    endTime: string;
    personName: string;
    page: number;
    size: number;
}

export interface IAccessLogByPersonId extends IPagination {
    personId: string;
}

export enum EAccessDirection {
    CHECK_IN = "CHECK_IN",
    CHECK_OUT = "CHECK_OUT",
}
