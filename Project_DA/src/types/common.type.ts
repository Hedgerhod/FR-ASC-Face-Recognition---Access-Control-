import {
    object,
    string,
    boolean,
    type Decoder,
    number,
    iso8601,
    array,
    optional,
} from "decoders";

export const withApiResponse = <T>(
    dataDecoder: Decoder<T>
): Decoder<{
    data?: T;
    message: string;
    success: boolean;
}> =>
    object({
        data: dataDecoder,
        message: string,
        success: boolean,
    }) as Decoder<{ data: T; message: string; success: boolean }>;

export interface IInputElement {
    label: string;
    value: string;
    type: string;
    classNameElement?: string;
    unEdit: boolean;
}

export interface IErrors<T = string> {
    [key: string]: T;
}
export interface IFilter<T = string | number | number[]> {
    [key: string]: T;
}

export const enum EActive {
    ACTIVE = "Active",
    INACTIVE = "InActive",
}
export const enum EOptionChoiceInputOrSelect {
    INPUT = "input",
    SELECT = "select",
}
export interface ISort {
    empty: boolean;
    sorted: boolean;
    unsorted: boolean;
}
export const sortDecoder: Decoder<ISort> = object({
    empty: boolean,
    sorted: boolean,
    unsorted: boolean,
});

export interface IPageAble {
    pageNumber: number;
    pageSize: number;
    sort: ISort[];
    offset: number;
    unpaged: boolean;
    paged: boolean;
}

export const pageAbleDecoder: Decoder<IPageAble> = object({
    pageNumber: number,
    pageSize: number,
    sort: array(sortDecoder),
    offset: number,
    unpaged: boolean,
    paged: boolean,
});

export interface IGetDataBe<T> {
    data?: T;
    message: string;
    success: boolean;
}

export interface IPagination {
    page?: number;
    size?: number;
}
export interface IFilterEmployee extends IPagination {
    fullName: string;
    customerPackageId: string;
}

export interface IDataPackage {
    id: number;
    packageName: string;
    maxUsers: number;
    durationMonths: number;
    fee: number;
    status: string;
    createdAt?: Date;
    updatedAt?: Date;
}

export const dataPackageDecoder: Decoder<IDataPackage> = object({
    id: number,
    packageName: string,
    maxUsers: number,
    durationMonths: number,
    fee: number,
    status: string,
    createdAt: optional(iso8601),
    updatedAt: optional(iso8601),
});
export interface IDataListPackage {
    content: IDataPackage[];
    pageNo: number;
    pageSize: number;
    totalElements: number;
    totalPages: number;
    last: boolean;
}
export const dataListPackageDecoder: Decoder<IDataListPackage> = object({
    content: array(dataPackageDecoder),
    pageNo: number,
    pageSize: number,
    totalElements: number,
    totalPages: number,
    last: boolean,
});

// Decoder đơn giản hơn cho test
export const simplePackageResponseDecoder: Decoder<{
    statusCode: number;
    timestamp: string;
    message: string;
    success: boolean;
    data: {
        content: IDataPackage[];
        pageNo: number;
        pageSize: number;
        totalElements: number;
        totalPages: number;
        last: boolean;
    };
}> = object({
    statusCode: number,
    timestamp: string,
    message: string,
    success: boolean,
    data: object({
        content: array(dataPackageDecoder),
        pageNo: number,
        pageSize: number,
        totalElements: number,
        totalPages: number,
        last: boolean,
    }),
});

export interface ICommonPageAble {
    empty: boolean;
    first: boolean;
    last: boolean;
    number: number;
    numberOfElements: number;
    pageable: IPageAble;
    size: number;
    sort: ISort[];
    totalElements: number;
    totalPages: number;
}

export const commonPageAbleDecoder: Decoder<ICommonPageAble> = object({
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

export interface IBEData<T> {
    statusCode: number;
    timestamp: Date;
    message: string;
    success: boolean;
    data: T;
}
export interface IBEDataV3<T> {
    message: string;
    success: boolean;
    data: T;
}
export const withApiResponseNewV3 = <T>(
    dataDecoder: Decoder<T>
): Decoder<{
    message: string;
    success: boolean;
    data: T;
}> =>
    object({
        message: string,
        success: boolean,
        data: dataDecoder,
    }) as Decoder<{
        message: string;
        success: boolean;
        data: T;
    }>;

export const withApiResponseNewV2 = <T>(
    dataDecoder: Decoder<T>
): Decoder<{
    data: T;
    statusCode: number;
    timestamp: Date;
    message: string;
    success: boolean;
}> =>
    object({
        data: dataDecoder,
        statusCode: number,
        timestamp: iso8601,
        message: string,
        success: boolean,
    }) as Decoder<{
        data: T;
        statusCode: number;
        timestamp: Date;
        message: string;
        success: boolean;
    }>;

// Type cho grouped packages API
export interface IPackageOption {
    id: number;
    durationMonths: number;
    fee: number;
    status: string;
}

export interface IGroupedPackage {
    packageTypeId: number;
    packageName: string;
    maxUsers: number;
    maxFacesScansPerMonth: number;
    options: IPackageOption[];
}

export interface IGroupedPackageResponse {
    content: IGroupedPackage[];
    pageNo: number;
    pageSize: number;
    totalElements: number;
    totalPages: number;
    last: boolean;
}

// Decoder cho grouped packages
export const packageOptionDecoder: Decoder<IPackageOption> = object({
    id: number,
    durationMonths: number,
    fee: number,
    status: string,
});

export const groupedPackageDecoder: Decoder<IGroupedPackage> = object({
    packageTypeId: number,
    packageName: string,
    maxUsers: number,
    maxFacesScansPerMonth: number,
    options: array(packageOptionDecoder),
});

export const groupedPackageResponseDecoder: Decoder<IGroupedPackageResponse> =
    object({
        content: array(groupedPackageDecoder),
        pageNo: number,
        pageSize: number,
        totalElements: number,
        totalPages: number,
        last: boolean,
    });

export const groupedPackageApiResponseDecoder: Decoder<{
    statusCode: number;
    timestamp: string;
    message: string;
    success: boolean;
    data: IGroupedPackageResponse;
}> = object({
    statusCode: number,
    timestamp: string,
    message: string,
    success: boolean,
    data: groupedPackageResponseDecoder,
});

export enum STATUS_CODE {
    "OK" = 200,
    "NOT_FOUND" = 401,
    "CREATE" = 201,
}

export interface IBEDataV4 {
    type: string;
    statusCode: number;
    timestamp: string;
    message: string;
    success: boolean;
    description: string;
}

export const DecoderBEDataV4: Decoder<IBEDataV4> = object({
    type: string,
    statusCode: number,
    timestamp: string,
    message: string,
    success: boolean,
    description: string,
});
