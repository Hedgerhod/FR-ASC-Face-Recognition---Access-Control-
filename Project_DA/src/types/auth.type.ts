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

export interface IFormLogin {
    username: string;
    password: string;
}

export interface IDataLoginBE {
    token: string;
    refreshToken: string;
    type: string;
    username: string;
    email: string;
    roles: string[];
}

export const DataLoginDecoder: Decoder<IDataLoginBE> = object({
    token: string,
    refreshToken: string,
    type: string,
    username: string,
    email: string,
    roles: array(string),
});

export interface IInitStateSlice {
    user: IUserLocalStorage;
    profile: IDataProfile;
    error: Option<GenericErrors>;
    isLoading: boolean;
    message: string;
}
export interface IBEAuthentication {
    statusCode: number;
    timestamp: Date;
    message: string;
    success: boolean;
    data: IDataLoginBE;
}
export const DataBEAuthentication: Decoder<IBEAuthentication> = object({
    statusCode: number,
    timestamp: iso8601,
    message: string,
    success: boolean,
    data: DataLoginDecoder,
});

export interface IFormRegisterWithChecked extends IFormRegister {
    acceptTerms?: boolean;
}

export interface IFormRegister {
    username: string;
    password: string;
    confirmPassword?: string;
    email: string;
    fullName: string;
    companyName: string;
    representativeName: string;
    phone: string;
    address: string;
}

export interface IStateRegisterStep1 {
    fullName: string;
    email: string;
    phone: string;
}
export interface IInitStateRegisterSlice {
    formStepFirst: IStateRegisterStep1;
    stepRegister: number;
    isLoading: boolean;
    error: Option<GenericErrors>;
    message: string;
}
export interface IMessageRegisterBE {
    message: string;
}

export const DataMessageRegisterDecoder: Decoder<IMessageRegisterBE> = object({
    message: string,
});
export interface IUserLocalStorage {
    username: string;
    roles: string[];
    email: string;
}

export interface IFormForgotPassword {
    email: string;
}

export interface IMessageForgotPasswordBE {
    message: string;
}

export const DataMessageForgotPasswordDecoder: Decoder<IMessageForgotPasswordBE> =
    object({
        message: string,
    });

export interface ICustomerContacts {
    id: number;
    customerId: number;
    contactName: string | null;
    contactEmail: string;
    contactPhone: string;
    position: string | null;
    createdAt: string;
    updatedAt: string;
}
export const CustomerContactsDecoder: Decoder<ICustomerContacts> = object({
    id: number,
    customerId: number,
    contactName: nullable(string),
    contactEmail: string,
    contactPhone: string,
    position: nullable(string),
    createdAt: string,
    updatedAt: string,
});
export interface IDataProfile {
    userId: string;
    username: string;
    fullName: string | null;
    email: string;
    isActive: boolean;
    emailVerified: boolean;
    createdAt: string;
    updatedAt: string;
    roleName: string;
    customerId: number;
    companyName: string;
    representativeName: string | null;
    customerEmail: string | null;
    phone: string | null;
    address: string | null;
    customerActive: boolean;
    customerCreatedAt: string;
    customerUpdatedAt: string;
    customerContacts: ICustomerContacts[];
}

export const DataProfileDecoder: Decoder<IDataProfile> = object({
    userId: string,
    username: string,
    fullName: nullable(string),
    email: string,
    isActive: boolean,
    emailVerified: boolean,
    createdAt: string,
    updatedAt: string,
    roleName: string,
    customerId: number,
    companyName: string,
    representativeName: nullable(string),
    customerEmail: nullable(string),
    phone: nullable(string),
    address: nullable(string),
    customerActive: boolean,
    customerCreatedAt: string,
    customerUpdatedAt: string,
    customerContacts: array(CustomerContactsDecoder),
});

export interface ILoginWithGoogle {
    redirectUri: string;
    authUrl: string;
    flow: string;
    state: string;
}

export const LoginWithGoogleDecoder: Decoder<ILoginWithGoogle> = object({
    redirectUri: string,
    authUrl: string,
    flow: string,
    state: string,
});

export interface IModelContact {
    contactEmail: string;
    contactPhone: string;
}
export const InitDataModelContact: IModelContact = {
    contactEmail: "",
    contactPhone: "",
};
