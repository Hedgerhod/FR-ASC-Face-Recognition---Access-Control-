import {
  array,
  boolean,
  number,
  object,
  string,
  nullable,
  type Decoder,
} from "decoders";

// Import specific types from servicePacket to avoid conflicts
import type {
  IDataChildrenBERegisterPackage,
  IAllPayment,
  ICancelRenewPackage,
  IConfirmRenewPackage,
  IDataCancelPayment,
  IDataConfirmDeactivateService,
  IDataConfirmUpdatePackageService,
  IDataDeactivateQuote,
  IDataUpdatePackage,
  IDiscountCodeBE,
  IFERegisterPackage,
  IRenewPackage,
  IServicePackagePurchased,
  IUpdateCustomerPackageRequest,
  IUpdateCustomerPackageResponse,
} from "./servicePacket";

export {
  IDataChildrenBERegisterPackage,
  IAllPayment,
  ICancelRenewPackage,
  IConfirmRenewPackage,
  IDataCancelPayment,
  IDataConfirmDeactivateService,
  IDataConfirmUpdatePackageService,
  IDataDeactivateQuote,
  IDataUpdatePackage,
  IDiscountCodeBE,
  IFERegisterPackage,
  IRenewPackage,
  IServicePackagePurchased,
  IUpdateCustomerPackageRequest,
  IUpdateCustomerPackageResponse,
};

export interface IContentPackage {
  packageTypeId: number;
  packageName: string;
  maxUsers: number;
  maxFacesScansPerMonth: number;
  options: IOptionPackageChildren[];
}
export interface IOptionPackageChildren {
  id: number;
  durationMonths: number;
  fee: number;
  status: string;
}
export const optionPackageChildrenDecoder: Decoder<IOptionPackageChildren> =
  object({
    id: number,
    durationMonths: number,
    fee: number,
    status: string,
  });

export const contentPackageDecoder: Decoder<IContentPackage> = object({
  packageTypeId: number,
  packageName: string,
  maxUsers: number,
  maxFacesScansPerMonth: number,
  options: array(optionPackageChildrenDecoder),
});

export interface IDataPackages {
  content: IContentPackage[];
}

export const dataPackagesDecoder: Decoder<IDataPackages> = object({
  content: array(contentPackageDecoder),
});

// Package history types for seller view
export interface IPackageHistoryItem {
  id: number;
  changeType: string;
  oldValue: string | null;
  newValue: string | null;
  changedAt: string;
  changedByUserId: string | null;
  changedByFullName: string | null;
}

export const packageHistoryItemDecoder: Decoder<IPackageHistoryItem> = object({
  id: number,
  changeType: string,
  oldValue: nullable(string),
  newValue: nullable(string),
  changedAt: string,
  changedByUserId: nullable(string),
  changedByFullName: nullable(string),
});

export const packageHistoryListDecoder: Decoder<IPackageHistoryItem[]> = array(
  packageHistoryItemDecoder
);

// Paginated package history response
export interface IPackageHistoryPage {
  content: IPackageHistoryItem[];
  pageNo: number;
  pageSize: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

export const packageHistoryPageDecoder: Decoder<IPackageHistoryPage> = object({
  content: array(packageHistoryItemDecoder),
  pageNo: number,
  pageSize: number,
  totalElements: number,
  totalPages: number,
  last: boolean,
});
