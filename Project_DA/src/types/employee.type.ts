import type { Option } from "@hqoss/monads";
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
import type { GenericErrors } from "./error.type";
import {
    pageAbleDecoder,
    sortDecoder,
    type ICommonPageAble,
} from "./common.type";
import type { IScheduleGuard } from "./calendar.type";
import type { IAssignedZones } from "./controlPoint.type";
export interface IEmployeeDetail extends ICreateRegisteredPerson {
    id: number;
    faceId: string | null;
    faceImageHash: string | null;
    registerDate: Date;
    createdAt: Date;
    updatedAt: Date;
    isRegistered: boolean;
    faceImageUrl: string | null;
    controlPoints: IControlPoint[] | null;
}

export interface IListEmployee {
    data: IEmployeeDetail[];
    totalPage: number;
}
export interface IControlPoint {
    id: number;
    name: string;
    location: string;
    description: string;
    customerPackageID: number | null;
}

export const ControlPointDecoder: Decoder<IControlPoint> = object({
    id: number,
    name: string,
    location: string,
    description: string,
    customerPackageID: nullable(number),
});

export interface IEmployeeManagerSlice {
    employees: IEmployeeDetail[];
    employeeCreated: Option<IEmployeeDetail>;
    employeeUpdate: Option<IEmployeeDetail>;
    dataRuleByPerson: IGetRuleByPerson[];
    isLoading: boolean;
    error: Option<GenericErrors>;
    message: string;
    searchKeyword: string;
    pagination: IPagination;
    importJobId: string | null;
}

export interface IPagination {
    page: number;
    pageSize: number;
    totalPages: number;
    totalItems: number;
}
export interface IEmployeeDetailSlice {
    dataEmployeeDetail: IEmployeeDetail;
    dataScheduleGuard: IScheduleGuard;
    dataAssignedZones: IAssignedZones;
    isFullGrantAccess: boolean;
    selectedEmployee: number;
    isLoading: boolean;
    error: Option<GenericErrors>;
}

export interface IEmployeeListBE extends ICommonPageAble {
    content: IEmployeeDetail[];
}

export const employeeDetailDecoder: Decoder<IEmployeeDetail> = object({
    id: number,
    faceId: nullable(string),
    faceImageHash: nullable(string),
    registerDate: iso8601,
    fullName: string,
    identifierCode: string,
    role: string,
    faceImageUrl: nullable(string),
    isActive: boolean,
    createdAt: iso8601,
    updatedAt: iso8601,
    phone: string,
    isRegistered: boolean,
    controlPoints: nullable(array(ControlPointDecoder)),
});

export const employeeListBEDecoder: Decoder<IEmployeeListBE> = object({
    content: array(employeeDetailDecoder),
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

export const employeeListDecoder: Decoder<IListEmployee> = object({
    data: array(employeeDetailDecoder),
    totalPage: number,
});

export interface IPramFetchAll {
    customerPackageId: string;
    page?: number;
    size?: number;
}

export type TPram = Omit<IPramFetchAll, "customerPackageId">;
export interface IEmployeeProfileSections {
    name: string;
    url: string;
}

export interface IModelValidateDetailEmployee extends ICreateRegisteredPerson {
    phone: string;
    idPerson?: number;
    customerPackageID?: number;
}

export interface IControlPointIdsObject {
    controlPointId: number;
    controlPointName?: string;
    ruleIds: number[];
}
export interface ICreateRegisteredPerson {
    controlPointIds?: IControlPointIdsObject[];
    identifierCode: string;
    fullName: string;
    role: string;
    faceImageFile?: File | null;
    faceImageUrl?: string;
    isActive: boolean;
    phone: string;
    email?: string;
}

export interface IEmployeeUpdate {
    person: IModelValidateDetailEmployee;
}

export interface IDataResponseAddNewEmployee {
    registeredPerson: IEmployeeDetail;
    accessErrorMessage: string | null;
}

export const dataResponseAddNewEmployeeDecoder: Decoder<IDataResponseAddNewEmployee> =
    object({
        registeredPerson: employeeDetailDecoder,
        accessErrorMessage: nullable(string),
    });

export interface IUpdateEmployee extends ICreateRegisteredPerson {
    customerPackageID: number;
}

export interface IImportEmployee {
    file: File;
    customerPackageId: string;
}

export interface IGuardParam {
    guardId: string;
    customerPackageId: string;
}

export interface IUserProfileDTO {
    id: string;
    username: string;
    fullName: string;
    email: string;
    isActive: boolean;
    emailVerified: boolean;
    createdAt: string;
    updatedAt: string;
    personId: {
        id: number;
        fullName: string;
        identifierCode: string;
        phone: string;
        role: {
            id: number;
            roleName: string;
        };
        isActive: boolean;
    };
}

export interface IGetRuleByPerson {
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
    createdAt: string;
    updatedAt: string;
}

export const getRuleByPersonDecoder: Decoder<IGetRuleByPerson> = object({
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
    createdAt: string,
    updatedAt: string,
});
