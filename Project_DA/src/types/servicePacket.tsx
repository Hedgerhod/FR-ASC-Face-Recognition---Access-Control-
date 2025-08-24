import type { ReactElement, ReactNode } from "react";
import { type IGroupedPackage } from "./common.type";
import type { Option } from "@hqoss/monads";
import type { GenericErrors } from "./error.type";
import {
    array,
    iso8601,
    number,
    object,
    string,
    type Decoder,
    boolean,
    nullable,
    optional,
} from "decoders";
import type { IPagination } from "./employee.type";
export interface IPlans {
    name: string;
    price: string;
    capacity: string;
    features: string[];
    action: string;
    highlight: boolean;
    icon: ReactElement;
    popular?: boolean;
    discount?: string;
}

export interface IPackageManageSlice {
    listPackage: IGroupedPackage[];
    listPackagePurchased: IDataChildrenBERegisterPackage[];
    customerPackageInfo: IDataChildrenBERegisterPackage;
    paymentInfo: IPayment;
    isLoading: boolean;
    message: string;
    error: Option<GenericErrors>;
    listDiscount: IContentDataDiscount[];
    pagination: IPagination;
    isShowListOption: boolean;
}

export interface IPackageDetailManagerSlice {
    packageServiceByCustomerPackageId: IDataChildrenBERegisterPackage;
    dataSuccessDeactivate: IDataConfirmDeactivateService;
    dataInfoUpdatePackage: IDataUpdatePackage;
    dataInfoRenewPackage: IRenewPackage;
    isLoading: boolean;
    message: string;
    error: Option<GenericErrors>;
}
export interface IFormZoneFe {
    locationName: string;
    area: string;
}

export interface IBERegisterPackage {
    statusCode: number;
    timestamp: Date;
    message: string;
    success: boolean;
    description?: string;
    data?: IDataChildrenBERegisterPackage;
}
export interface IBEListRegisterPackage {
    statusCode: number;
    timestamp: Date;
    message: string;
    success: boolean;
    description?: string;
    data?: IDataChildrenBERegisterPackage[];
}

export interface IDataChildrenBERegisterPackage {
    id: number;
    customerId: number;
    customerName: string;
    packageId: number;
    packageName: string;
    locationName: string;
    startDate: string;
    endDate: string;
    maxUsers: number;
    maxFacesScansPerMonth: number;
    usedFacesScans: number;
    area: string;
    fee: number;
    status: string;
    createdAt: Date;
    updatedAt: Date;
    discountCodeId: number | null;
    discountCodeName: string | null;
}

export const DataChildrenBERegisterPackageDecoder: Decoder<IDataChildrenBERegisterPackage> =
    object({
        id: number,
        customerId: number,
        customerName: string,
        packageId: number,
        packageName: string,
        locationName: string,
        startDate: string,
        endDate: string,
        maxUsers: number,
        maxFacesScansPerMonth: number,
        usedFacesScans: number,
        area: string,
        fee: number,
        status: string,
        createdAt: iso8601,
        updatedAt: iso8601,
        discountCodeId: nullable(number),
        discountCodeName: nullable(string),
    });

export const DataBERegisterPackage: Decoder<IBERegisterPackage> = object({
    statusCode: number,
    timestamp: iso8601,
    message: string,
    success: boolean,
    description: optional(string),
    data: optional(DataChildrenBERegisterPackageDecoder),
});

export const DataBEListRegisterPackage: Decoder<IBEListRegisterPackage> =
    object({
        statusCode: number,
        timestamp: iso8601,
        message: string,
        success: boolean,
        description: optional(string),
        data: optional(array(DataChildrenBERegisterPackageDecoder)),
    });
export interface IFERegisterPackage {
    packageId: number;
    locationName: string;
    area: string;
    discountCodeId: number | null;
}

export interface IDiscountCodeBE {
    content: IContentDataDiscount[];
    pageNo: number;
    pageSize: number;
    totalElements: number;
    totalPages: number;
    last: boolean;
}

export interface IContentDataDiscount {
    id: number;
    code: string;
    description: string;
    discountType: string;
    discountValue: number;
    maxUsage: number | null;
    usedCount: number;
    expiryDate: string | null;
    isActive: boolean;
    createdAt: string;
    updatedAt: string;
}

export const ContentDataDiscountDecoder: Decoder<IContentDataDiscount> = object(
    {
        id: number,
        code: string,
        description: string,
        discountType: string,
        discountValue: number,
        maxUsage: nullable(number),
        usedCount: number,
        expiryDate: nullable(string),
        isActive: boolean,
        createdAt: string,
        updatedAt: string,
    }
);

export const DiscountCodeBEDecoder: Decoder<IDiscountCodeBE> = object({
    content: array(ContentDataDiscountDecoder),
    pageNo: number,
    pageSize: number,
    totalElements: number,
    totalPages: number,
    last: boolean,
});

export interface IElementField {
    icon: ReactElement;
    label: string;
    value: string | number | ReactElement;
    isShow?: boolean;
}

export interface IMetaData {
    totalAmount: number | null;
    feeAmount: number | null;
    createTime: Date;
    payerId: number | null;
    description: string;
    paymentMethod: string | null;
    updateTime: string | null;
    state: string | null;
    receiptId: number | null;
}
export const MetaDataDecoder: Decoder<IMetaData> = object({
    totalAmount: nullable(number),
    feeAmount: nullable(number),
    createTime: iso8601,
    payerId: nullable(number),
    description: string,
    paymentMethod: nullable(string),
    updateTime: nullable(string),
    state: nullable(string),
    receiptId: nullable(number),
});
export interface IPayment {
    success: boolean;
    paymentId: string;
    approvalUrl: string;
    status: string;
    transactionId: string | null;
    amount: number;
    currency: string;
    errorMessage: string | null;
    method: string | null;
    intent: string | null;
    metadata: IMetaData;
}

export const PaymentDecoder: Decoder<IPayment> = object({
    success: boolean,
    paymentId: string,
    approvalUrl: string,
    status: string,
    transactionId: nullable(string),
    amount: number,
    currency: string,
    errorMessage: nullable(string),
    method: nullable(string),
    intent: nullable(string),
    metadata: MetaDataDecoder,
});
export interface IAllPayment {
    payment: IPayment;
    customerPackage: IDataChildrenBERegisterPackage;
}

export const AllDataPaymentDecoder: Decoder<IAllPayment> = object({
    payment: PaymentDecoder,
    customerPackage: DataChildrenBERegisterPackageDecoder,
});

export interface IDataCancelPayment {
    message: string;
    reason: string;
    paymentId: string;
    status: string;
    cancelledAt: Date;
}
export const DataCancelPayment: Decoder<IDataCancelPayment> = object({
    message: string,
    reason: string,
    paymentId: string,
    status: string,
    cancelledAt: iso8601,
});

export interface IServicePackagePurchased {
    content: IDataChildrenBERegisterPackage[];
    pageNo: number;
    pageSize: number;
    totalElements: number;
    totalPages: number;
    last: boolean;
}

export const ServicePackagePurchasedDecoder: Decoder<IServicePackagePurchased> =
    object({
        content: array(DataChildrenBERegisterPackageDecoder),
        pageNo: number,
        pageSize: number,
        totalElements: number,
        totalPages: number,
        last: boolean,
    });

export interface IStepDeactivate {
    id: number;
    title: string;
}

export interface IReasonsDeactivate {
    id: string;
    label: string;
    description: string;
}

export interface IDataDeactivateQuote {
    customerPackageId: number;
    packageName: string;
    originalFee: number;
    startDate: string;
    endDate: string;
    currentDate: string;
    totalDays: number;
    usedDays: number;
    remainingDays: number;
    dailyRate: number;
    remainingValue: number;
    refundPercentage: number;
    refundAmount: number;
    operationalCost: number;
    finalRefundAmount: number;
    eligibleForRefund: boolean;
    refundEligibilityReason: string;
    cancellationToken: string;
    tokenExpiresAt: string;
    message: string;
}

export const DataDeactivateQuoteDecoder: Decoder<IDataDeactivateQuote> = object(
    {
        customerPackageId: number,
        packageName: string,
        originalFee: number,
        startDate: string,
        endDate: string,
        currentDate: string,
        totalDays: number,
        usedDays: number,
        remainingDays: number,
        dailyRate: number,
        remainingValue: number,
        refundPercentage: number,
        refundAmount: number,
        operationalCost: number,
        finalRefundAmount: number,
        eligibleForRefund: boolean,
        refundEligibilityReason: string,
        cancellationToken: string,
        tokenExpiresAt: string,
        message: string,
    }
);

export interface IFEDeactivateServicePackage {
    customerPackageId: string;
    cancellationReason: string;
    additionalNotes: string;
}

export interface IDataConfirmDeactivateService {
    customerPackageId: number;
    packageName: string;
    status: string;
    cancellationDate: string;
    refundAmount: number | null;
    refundMethod: string | null;
    refundProcessingTime: string | null;
    cancellationReason: string;
    cancellationId: string | null;
    message: string;
}

export const DataConfirmDeactivateServiceDecoder: Decoder<IDataConfirmDeactivateService> =
    object({
        customerPackageId: number,
        packageName: string,
        status: string,
        cancellationDate: string,
        refundAmount: nullable(number),
        refundMethod: nullable(string),
        refundProcessingTime: nullable(string),
        cancellationReason: string,
        cancellationId: nullable(string),
        message: string,
    });

export enum E_STATUS_PACKAGE {
    Active = "ACTIVE",
    Canceling = "CANCELING",
    Canceled = "CANCELED",
    Upgrading = "UPGRADING",
}

export interface IDataUpdatePackage {
    customerPackageId: number;
    currentPackageName: string;
    currentMaxUsers: number;
    currentEndDate: string;
    currentPackageFee: number;
    currentDurationMonths: number;
    newPackageName: string;
    newMaxUsers: number;
    newPackageFee: number;
    newDurationMonths: number;
    newEndDate: string;
    durationChanged: boolean;
    remainingValue: number;
    upgradeAmount: number;
    finalAmount: number;
    upgradeToken: string;
    tokenExpiresIn: number;
    discountCodeName: string | null;
    discountAmount: number;
    notes: string;
}

export const DataUpdatePackageDecoder: Decoder<IDataUpdatePackage> = object({
    customerPackageId: number,
    currentPackageName: string,
    currentMaxUsers: number,
    currentEndDate: string,
    currentPackageFee: number,
    currentDurationMonths: number,
    newPackageName: string,
    newMaxUsers: number,
    newPackageFee: number,
    newDurationMonths: number,
    newEndDate: string,
    durationChanged: boolean,
    remainingValue: number,
    upgradeAmount: number,
    finalAmount: number,
    upgradeToken: string,
    tokenExpiresIn: number,
    discountCodeName: nullable(string),
    discountAmount: number,
    notes: string,
});

export interface IDataBEUpdate {
    customerPackageId: number;
    newPackageId: number;
}

export const InitDataInfoDataUpdateServicePackage: IDataUpdatePackage = {
    customerPackageId: 93,
    currentPackageName: "Normal",
    currentMaxUsers: 20,
    currentEndDate: "2025-08-13",
    currentPackageFee: 80000.0,
    currentDurationMonths: 1,
    newPackageName: "Premium",
    newMaxUsers: 100,
    newPackageFee: 550000.0,
    newDurationMonths: 3,
    newEndDate: "2025-10-13",
    durationChanged: true,
    remainingValue: 80000.0,
    upgradeAmount: 550000.0,
    finalAmount: 470000.0,
    upgradeToken: "UPG_88159329882600_4719A01E",
    tokenExpiresIn: 1800,
    discountCodeName: null,
    discountAmount: 0,
    notes: "Package duration will be extended from 1 to 3 months. Your new package will be valid until 2025-10-13 (calculated from start date + 3 months). Upgrade amount is calculated proportionally for the remaining time in the new package.",
};

export interface IPackageComparison {
    icon: ReactNode;
    label: string;
    oldValue: string;
    newValue: string;
}

export interface IMetaDataUpdatePackageService {
    totalAmount: number | null;
    feeAmount: number | null;
    createTime: Date;
    payerId: string | null;
    description: string;
    paymentMethod: string | null;
    updateTime: string | null;
    state: string | null;
    receiptId: string | null;
}
export const MetaDataUpdatePackageServiceDecoder: Decoder<IMetaDataUpdatePackageService> =
    object({
        totalAmount: nullable(number),
        feeAmount: nullable(number),
        createTime: iso8601,
        payerId: nullable(string),
        description: string,
        paymentMethod: nullable(string),
        updateTime: nullable(string),
        state: nullable(string),
        receiptId: nullable(string),
    });
export interface IDataConfirmUpdatePackageService {
    success: boolean;
    paymentId: string;
    approvalUrl: string;
    status: string;
    transactionId: number | null;
    amount: number;
    currency: string;
    errorMessage: string | null;
    method: string | null;
    intent: string | null;
    metadata: IMetaDataUpdatePackageService;
}

export const DataConfirmUpdatePackageServiceDecoder: Decoder<IDataConfirmUpdatePackageService> =
    object({
        success: boolean,
        paymentId: string,
        approvalUrl: string,
        status: string,
        transactionId: nullable(number),
        amount: number,
        currency: string,
        errorMessage: nullable(string),
        method: nullable(string),
        intent: nullable(string),
        metadata: MetaDataUpdatePackageServiceDecoder,
    });

export interface ICancelUpdatePackage {
    customerPackageId: number;
    newPackageId: number;
    status: string;
    message: string;
    cancelDate: Date;
    reason: string | null;
    originalUpgradeToken: string;
}

export const DataCancelUpdatePackageDecoder: Decoder<ICancelUpdatePackage> =
    object({
        customerPackageId: number,
        newPackageId: number,
        status: string,
        message: string,
        cancelDate: iso8601,
        reason: nullable(string),
        originalUpgradeToken: string,
    });

export interface IRenewPackageChange {
    oldDurationMonths: string | null;
    newDurationMonths: number | null;
    durationChanged: boolean | null;
    oldFee: number;
    newFee: number;
    feeChanged: boolean;
    oldMaxUsers: number;
    newMaxUsers: number;
    maxUsersChanged: boolean;
    oldPackageName: string | null;
    newPackageName: string | null;
    packageNameChanged: boolean | null;
    hasChanges: boolean;
    changeDescription: string;
}

export const RenewPackageChangeDecoder: Decoder<IRenewPackageChange> = object({
    oldDurationMonths: nullable(string),
    newDurationMonths: nullable(number),
    durationChanged: nullable(boolean),
    oldFee: number,
    newFee: number,
    feeChanged: boolean,
    oldMaxUsers: number,
    newMaxUsers: number,
    maxUsersChanged: boolean,
    oldPackageName: nullable(string),
    newPackageName: nullable(string),
    packageNameChanged: nullable(boolean),
    hasChanges: boolean,
    changeDescription: string,
});
export interface IRenewPackage {
    customerPackageId: number;
    packageName: string;
    maxUsers: number;
    currentEndDate: string;
    packageFee: number;
    currentDurationMonths: number;
    renewalDurationMonths: number;
    newEndDate: string;
    renewalAmount: number;
    finalAmount: number;
    renewalToken: string;
    tokenExpiresIn: number;
    discountCodeName: string | null;
    discountAmount: number;
    packageChanges: IRenewPackageChange | null;
    notes: string;
}

export const RenewPackageDecoder: Decoder<IRenewPackage> = object({
    customerPackageId: number,
    packageName: string,
    maxUsers: number,
    currentEndDate: string,
    packageFee: number,
    currentDurationMonths: number,
    renewalDurationMonths: number,
    newEndDate: string,
    renewalAmount: number,
    finalAmount: number,
    renewalToken: string,
    tokenExpiresIn: number,
    discountCodeName: nullable(string),
    discountAmount: number,
    packageChanges: nullable(RenewPackageChangeDecoder),
    notes: string,
});

export const InitDataRenewServicePackage: IRenewPackage = {
    customerPackageId: 95,
    packageName: "Normal",
    maxUsers: 20,
    currentEndDate: "2025-07-20",
    packageFee: 85000.0,
    currentDurationMonths: 1,
    renewalDurationMonths: 1,
    newEndDate: "2025-08-20",
    renewalAmount: 85000.0,
    finalAmount: 85000.0,
    renewalToken: "REN_43440015810900_9D69192A",
    tokenExpiresIn: 1800,
    discountCodeName: null,
    discountAmount: 0,
    packageChanges: {
        oldDurationMonths: null,
        newDurationMonths: null,
        durationChanged: null,
        oldFee: 80000.0,
        newFee: 85000.0,
        feeChanged: true,
        oldMaxUsers: 20,
        newMaxUsers: 20,
        maxUsersChanged: false,
        oldPackageName: null,
        newPackageName: null,
        packageNameChanged: null,
        hasChanges: true,
        changeDescription:
            "Package fee changed from 80000.00 to 85000.00. Package configuration (duration, etc.) may have been updated since registration.",
    },
    notes: "Renewal for same package (Normal) for 1 months. New end date: 2025-08-20. IMPORTANT: Package configuration has changed since your registration. No discount applied.",
};

export interface ICancelRenewPackage {
    customerPackageId: number;
    packageName: string | null;
    action: string;
    success: boolean;
    message: string;
    oldEndDate: string | null;
    newEndDate: string | null;
    renewalDurationMonths: string | null;
    amountPaid: string | null;
    discountCodeName: string | null;
    discountAmount: string | null;
    transactionId: string | null;
    notes: string | null;
}

export const CancelRenewPackageDecoder: Decoder<ICancelRenewPackage> = object({
    customerPackageId: number,
    packageName: nullable(string),
    action: string,
    success: boolean,
    message: string,
    oldEndDate: nullable(string),
    newEndDate: nullable(string),
    renewalDurationMonths: nullable(string),
    amountPaid: nullable(string),
    discountCodeName: nullable(string),
    discountAmount: nullable(string),
    transactionId: nullable(string),
    notes: nullable(string),
});

export interface IConfirmRenewPackage {
    success: boolean;
    paymentId: string;
    approvalUrl: string;
    status: string;
    transactionId: string | null;
    amount: number;
    currency: string;
    errorMessage: string | null;
    method: string | null;
    intent: string | null;
    metadata: IMetaDataUpdatePackageService;
}

export const ConfirmRenewPackage: Decoder<IConfirmRenewPackage> = object({
    success: boolean,
    paymentId: string,
    approvalUrl: string,
    status: string,
    transactionId: nullable(string),
    amount: number,
    currency: string,
    errorMessage: nullable(string),
    method: nullable(string),
    intent: nullable(string),
    metadata: MetaDataUpdatePackageServiceDecoder,
});

// Update Customer Package Types
export interface IUpdateCustomerPackageRequest {
    locationName?: string;
    area?: string;
}

export interface IUpdateCustomerPackageResponse {
    id: number;
    customerId: number;
    customerName: string;
    packageId: number;
    packageName: string;
    locationName: string;
    startDate: string;
    endDate: string;
    maxUsers: number;
    maxFacesScansPerMonth: number;
    usedFacesScans: number;
    area: string;
    fee: number;
    status: string;
    createdAt: Date;
    updatedAt: Date;
    discountCodeId: number | null;
    discountCodeName: string | null;
}

export const UpdateCustomerPackageResponseDecoder: Decoder<IUpdateCustomerPackageResponse> =
    object({
        id: number,
        customerId: number,
        customerName: string,
        packageId: number,
        packageName: string,
        locationName: string,
        startDate: string,
        endDate: string,
        maxUsers: number,
        maxFacesScansPerMonth: number,
        usedFacesScans: number,
        area: string,
        fee: number,
        status: string,
        createdAt: iso8601,
        updatedAt: iso8601,
        discountCodeId: nullable(number),
        discountCodeName: nullable(string),
    });
