import type { Option } from "@hqoss/monads";
import {
    boolean,
    nullable,
    number,
    object,
    string,
    type Decoder,
} from "decoders";
import type { GenericErrors } from "./error.type";

export interface IIntegrationConfig {
    id: number;
    customerId: number;
    clientId: string;
    clientSecret: string;
    regionCode: string;
    name: string;
    createdAt: string;
    updatedAt: string;
}

export const integrationConfigDecoder: Decoder<IIntegrationConfig> = object({
    id: number,
    customerId: number,
    clientId: string,
    clientSecret: string,
    regionCode: string,
    name: string,
    createdAt: string,
    updatedAt: string,
});

export interface IDeviceManagement {
    id: number;
    createdAt: string | null;
    updatedAt: string;
    controlPointId: number;
    isEnabled: boolean;
    deviceName: string;
    tuyaDeviceId: string;
    status: string;
    integrationId: number;
}
export const deviceManagementDecoder: Decoder<IDeviceManagement> = object({
    id: number,
    createdAt: nullable(string),
    updatedAt: string,
    controlPointId: number,
    isEnabled: boolean,
    deviceName: string,
    tuyaDeviceId: string,
    status: string,
    integrationId: number,
});
export interface IDeviceDetailManagement {
    device: IDeviceManagement;
    controlPointName: string;
    integrationName: string;
}

export const deviceDetailManagement: Decoder<IDeviceDetailManagement> = object({
    device: deviceManagementDecoder,
    controlPointName: string,
    integrationName: string,
});
export interface IInitDeviceManagementSlice {
    dataIntegrationConfig: IIntegrationConfig[];
    dataDeviceManagement: IDeviceDetailManagement[];
    dataRegionMapping: IRegionMapping[];
    isLoading: boolean;
    message: string;
    error: Option<GenericErrors>;
}

export interface IRegionMapping {
    regionCode: string;
    baseUrl: string;
    description: string;
}

export const regionMappingDecoder: Decoder<IRegionMapping> = object({
    regionCode: string,
    baseUrl: string,
    description: string,
});

export interface IFormDataCreateConfigDevice {
    clientId: string;
    clientSecret: string;
    regionCode: string;
    name: string;
}
export const initDataCreateConfigDevice: IFormDataCreateConfigDevice = {
    clientId: "",
    clientSecret: "",
    regionCode: "",
    name: "",
};

export interface IFormDataDevice {
    controlPointId: number | null;
    tuyaDeviceId: string;
    integrationConfigId: number | null;
}
export const initFormDataDevice: IFormDataDevice = {
    controlPointId: null,
    tuyaDeviceId: "",
    integrationConfigId: null,
};
export interface IDataUpdateDevice {
    dataForm: IFormDataDevice;
    idDevice: number;
}
export interface IIntegrationConfigsBE {
    id: number;
    customerId: number;
    clientId: string;
    clientSecret: string;
    regionCode: string;
    name: string;
    createdAt: string;
    updatedAt: string;
}
export const integrationConfigsBEDecoder: Decoder<IIntegrationConfigsBE> =
    object({
        id: number,
        customerId: number,
        clientId: string,
        clientSecret: string,
        regionCode: string,
        name: string,
        createdAt: string,
        updatedAt: string,
    });
