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
} from "./common.type";

export interface IFormNewControlPoint {
    name: string;
    location: string;
    description: string;
    customerPackageID: number | null;
}

export interface IBECreateControlPoint extends IFormNewControlPoint {
    id: number;
    securityGuardUserId?: string | null;
    securityGuardUsername?: string | null;
    securityGuardPassword?: string | null;
}

// Interface cho API response thực tế (không có security guard info)
export interface IBEControlPointFromAPI {
    id: number;
    name: string;
    location: string;
    description: string;
    customerPackageID: number;
}

export const dataCreateControlPointDecoder: Decoder<IBECreateControlPoint> =
    object({
        id: number,
        name: string,
        location: string,
        description: string,
        customerPackageID: nullable(number),
    });

// Decoder cho API response thực tế
export const controlPointFromAPIDecoder: Decoder<IBEControlPointFromAPI> =
    object({
        id: number,
        name: string,
        location: string,
        description: string,
        customerPackageID: number,
    });

export interface IDataBEAllControlPoint extends ICommonPageAble {
    content: IFormNewControlPoint[];
}
export const dataAllControlPontDecoder: Decoder<IDataBEAllControlPoint> =
    object({
        content: array(dataCreateControlPointDecoder),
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

export interface IControlPointsByCustomerPackageId {
    content: IBEControlPointFromAPI[];
    pageNo: number;
    pageSize: number;
    totalElements: number;
    totalPages: number;
    last: boolean;
}

export const ControlPointsByCustomerPackageIdDecoder: Decoder<IControlPointsByCustomerPackageId> =
    object({
        content: array(controlPointFromAPIDecoder),
        pageNo: number,
        pageSize: number,
        totalElements: number,
        totalPages: number,
        last: boolean,
    });

export interface IRuleByControlPoint {
    id: number;
    controlPointId: number;
    ruleType: string;
    ruleDetails: string;
    startDate: string | null;
    endDate: string | null;
    startTime: string | null;
    endTime: string | null;
    daysOfWeek: string | null;
    isActive: boolean;
    createdAt: Date;
    updatedAt: Date;
}
export interface IRuleGetFE {
    id: number;
    ruleType: string;
    ruleDetails: string;
}

export const ruleByControlPointDecoder: Decoder<IRuleByControlPoint> = object({
    id: number,
    controlPointId: number,
    ruleType: string,
    ruleDetails: string,
    startDate: nullable(string),
    endDate: nullable(string),
    startTime: nullable(string),
    endTime: nullable(string),
    daysOfWeek: nullable(string),
    isActive: boolean,
    createdAt: iso8601,
    updatedAt: iso8601,
});

// Access Direction enum for face scan
export enum AccessDirection {
    CHECK_IN = "CHECK_IN",
    CHECK_OUT = "CHECK_OUT",
}

// Interface for face scan request
export interface IControlPointFaceScanRequest {
    faceImageFile: File | Blob;
    controlPointId: number;
    accessDirection: AccessDirection;
}

export interface IAssignedZones {
    controlPoint: IBEControlPointFromAPI;
    rules: IRuleByControlPoint[];
}
export const assignedZonesDecoder: Decoder<IAssignedZones> = object({
    controlPoint: controlPointFromAPIDecoder,
    rules: array(ruleByControlPointDecoder),
});
