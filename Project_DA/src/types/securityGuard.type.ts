import type { Option } from "@hqoss/monads";
import {
    array,
    boolean,
    nullable,
    number,
    object,
    string,
    type Decoder,
} from "decoders";
import type { IBECreateControlPoint } from "./controlPoint.type";
import type { GenericErrors } from "./error.type";

export interface ISecurityGuardDTO {
  customerId: number;
  companyName: string;
  representativeName: string;
  email: string;
  phone: string;
  address: string;
  isActive: boolean;
  createdAt: string;
  parentCustomerId: number;
  parentCompanyName: string;
  userId: string;
  username: string;
  fullName: string;
  emailVerified: boolean;
  assignedControlPointId?: number | null;
  assignedControlPointName?: string | null;
  assignedControlPointLocation?: string | null;
  password?: string | null;
}

export const securityGuardDTODecoder: Decoder<ISecurityGuardDTO> = object({
  customerId: number,
  companyName: string,
  representativeName: string,
  email: string,
  phone: string,
  address: string,
  isActive: boolean,
  createdAt: string,
  parentCustomerId: number,
  parentCompanyName: string,
  userId: string,
  username: string,
  fullName: string,
  emailVerified: boolean,
  assignedControlPointId: nullable(number),
  assignedControlPointName: nullable(string),
  assignedControlPointLocation: nullable(string),
  password: nullable(string),
});

export interface ISecurityGuardResponse {
  customerId: number;
  companyName: string;
  representativeName: string;
  email: string;
  phone: string;
  address: string;
  isActive: boolean;
  createdAt: string;
  parentCustomerId: number;
  parentCompanyName: string;
  userId: string;
  username: string;
  fullName: string;
  emailVerified: boolean;
  assignedControlPoint?: IBECreateControlPoint | null;
  password?: string | null;
}

export const securityGuardResponseDecoder: Decoder<ISecurityGuardResponse> =
  object({
    customerId: number,
    companyName: string,
    representativeName: string,
    email: string,
    phone: string,
    address: string,
    isActive: boolean,
    createdAt: string,
    parentCustomerId: number,
    parentCompanyName: string,
    userId: string,
    username: string,
    fullName: string,
    emailVerified: boolean,
    assignedControlPoint: nullable(
      object({
        id: number,
        name: string,
        location: string,
        description: string,
        customerPackageID: nullable(number),
        securityGuardUserId: nullable(string),
        securityGuardUsername: nullable(string),
      })
    ),
    password: nullable(string),
  });

export interface IChangePasswordRequest {
  newPassword: string;
}

export interface IAccessCheckResponse {
  hasAccess: boolean;
}

export const accessCheckResponseDecoder: Decoder<IAccessCheckResponse> = object(
  {
    hasAccess: boolean,
  }
);

// New interface for SecurityGuardInfoDTO from access-management-service
export interface ISecurityGuardInfoDTO {
  id: number;
  fullName: string;
  identifierCode: string;
  phone: string;
  email: string;
  isActive: boolean;
  registerDate: string;
  createdAt: string;
  updatedAt: string;
  hasAccount: boolean;
  username: string;
  managedControlPoints: IBECreateControlPoint[];
  currentControlPointName: string | null;
  currentControlPointId: number | null;
  customerPackageId: number;
  customerPackageName: string;
  faceImageUrl: string | null;
  faceId: string | null;
}

export const securityGuardInfoDTODecoder: Decoder<ISecurityGuardInfoDTO> =
  object({
    id: number,
    fullName: string,
    identifierCode: string,
    phone: string,
    email: string,
    isActive: boolean,
    registerDate: string,
    createdAt: string,
    updatedAt: string,
    hasAccount: boolean,
    username: string,
    managedControlPoints: array(
      object({
        id: number,
        name: string,
        location: string,
        description: string,
        customerPackageID: nullable(number),
        securityGuardUserId: nullable(string),
        securityGuardUsername: nullable(string),
      })
    ),
    currentControlPointName: nullable(string),
    currentControlPointId: nullable(number),
    customerPackageId: number,
    customerPackageName: string,
    faceImageUrl: nullable(string),
    faceId: nullable(string),
  });

export interface ISecurityGuardSlice {
  securityGuards: ISecurityGuardInfoDTO[]; // Changed to use new type
  selectedSecurityGuard: Option<ISecurityGuardResponse>;
  isLoading: boolean;
  error: Option<GenericErrors>;
  message: string;
}

export interface ISecurityGuardManagementProps {
  customerPackageId: string;
}

export interface ISecurityGuardLoginLog {
  id: number;
  guardPersonId: number;
  guardName: string;
  guardEmail: string;
  guardPhone: string;
  controlPointId: number | null;
  controlPointName: string | null;
  controlPointLocation: string | null;
  loginTime: string;
  loginAction: string; // LOGIN, LOGOUT, etc.
  loginStatus: string; // SUCCESS, FAILED, etc.
  ipAddress: string | null;
  userAgent: string | null;
  remarks: string | null;
  createdAt: string;
}

export const securityGuardLoginLogDecoder: Decoder<ISecurityGuardLoginLog> = object({
  id: number,
  guardPersonId: number,
  guardName: string,
  guardEmail: string,
  guardPhone: string,
  controlPointId: nullable(number),
  controlPointName: nullable(string),
  controlPointLocation: nullable(string),
  loginTime: string,
  loginAction: string,
  loginStatus: string,
  ipAddress: nullable(string),
  userAgent: nullable(string),
  remarks: nullable(string),
  createdAt: string,
});

export interface ISecurityGuardLoginLogFilters {
  search?: string;
  guardPersonId?: number;
  controlPointId?: number;
  loginAction?: string;
  loginStatus?: string;
  startDate?: string;
  endDate?: string;
  page?: number;
  size?: number;
  sortBy?: string;
  sortDirection?: string;
  preservePage?: boolean; // When true, don't reset page to 0 when filters are applied
}
