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
import type { GenericErrors } from "./error.type";

export interface IPage<T> {
  content: T[];
  pageNo: number;
  pageSize: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

export interface IUser {
  userID: string;
  fullName: string | null;
  companyName: string | null;
  representativeName: string | null;
  email: string;
  phone: string | null;
  roleName: string | null;
  createdAt: string | null;
  emailVerified: boolean | null;
  isActive: boolean | null;
}

export interface IUserListResponse {
  success: boolean;
  message: string;
  data: IPage<IUser>;
}

export interface IRegisterSalerRequest {
  username: string;
  password: string;
  email: string;
  fullName: string;
  phone: string;
  address: string;
  companyName: string;
  representativeName: string;
}

export interface ISalerCredentials {
  email: string;
  fullName: string;
}

export interface IRegisterSalerResponse {
  success: boolean;
  message: string;
  data: ISalerCredentials;
}

export interface IActivateDeactivateResponse {
  statusCode: number;
  timestamp: string;
  success: boolean;
  message: string;
  data: boolean | null;
}

export interface IAdminState {
  users: IUser[];
  isLoading: boolean;
  error: Option<GenericErrors>;
  message: string;
  pagination: {
    pageNo: number;
    pageSize: number;
    totalElements: number;
    totalPages: number;
  } | null;
}

export const UserDecoder: Decoder<IUser> = object({
  userID: string,
  fullName: nullable(string),
  companyName: nullable(string),
  representativeName: nullable(string),
  email: string,
  phone: nullable(string),
  roleName: nullable(string),
  createdAt: nullable(string),
  emailVerified: nullable(boolean),
  isActive: nullable(boolean),
});

export const PageDecoder: Decoder<IPage<IUser>> = object({
  content: array(UserDecoder),
  pageNo: number,
  pageSize: number,
  totalElements: number,
  totalPages: number,
  last: boolean,
});

export const UserListResponseDecoder: Decoder<IUserListResponse> = object({
  success: boolean,
  message: string,
  data: PageDecoder,
});

export const SalerCredentialsDecoder: Decoder<ISalerCredentials> = object({
  email: string,
  fullName: string,
});

export const RegisterSalerResponseDecoder: Decoder<IRegisterSalerResponse> =
  object({
    success: boolean,
    message: string,
    data: SalerCredentialsDecoder,
  });

export const ActivateDeactivateResponseDecoder: Decoder<IActivateDeactivateResponse> =
  object({
    statusCode: number,
    timestamp: string,
    success: boolean,
    message: string,
    data: nullable(boolean),
  });
