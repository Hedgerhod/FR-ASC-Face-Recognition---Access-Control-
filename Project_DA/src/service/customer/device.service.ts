import {
    STATUS_CODE,
    withApiResponseNewV2,
    type IBEData,
} from "@/types/common.type";
import {
    deviceDetailManagement,
    deviceManagementDecoder,
    integrationConfigDecoder,
    integrationConfigsBEDecoder,
    regionMappingDecoder,
    type IDeviceDetailManagement,
    type IDeviceManagement,
    type IFormDataCreateConfigDevice,
    type IFormDataDevice,
    type IIntegrationConfig,
    type IIntegrationConfigsBE,
    type IRegionMapping,
} from "@/types/device.type";
import type { GenericErrors } from "@/types/error.type";
import { createServiceAxios } from "@/utils/axiosInstance";
import { Err, Ok, type Result } from "@hqoss/monads";
import { array, string } from "decoders";

const controlPointApi = createServiceAxios("controlPoint");

export const getIntegrationConfig = async (): Promise<
    Result<IBEData<IIntegrationConfig[]>, GenericErrors>
> => {
    try {
        const { data } = await controlPointApi.get(`integration-configs`, {
            withCredentials: true,
        });
        const decoders = withApiResponseNewV2(
            array(integrationConfigDecoder)
        ).verify(data);

        if (!decoders.success) {
            return Err({ general: [decoders.message] });
        }

        return Ok(decoders);
    } catch {
        return Err({
            general: ["Err not support"],
        });
    }
};

export const getIntegrationConfigByIdConfig = async (
    idConfig: number
): Promise<Result<IBEData<IIntegrationConfig>, GenericErrors>> => {
    try {
        const { data } = await controlPointApi.get(
            `integration-configs/${idConfig}`,
            {
                withCredentials: true,
            }
        );
        const decoders = withApiResponseNewV2(integrationConfigDecoder).verify(
            data
        );

        if (!decoders.success) {
            return Err({ general: [decoders.message] });
        }

        return Ok(decoders);
    } catch {
        return Err({
            general: ["Err not support"],
        });
    }
};

export const getAllDeviceManagement = async (
    customerPackageId: string
): Promise<Result<IBEData<IDeviceDetailManagement[]>, GenericErrors>> => {
    try {
        const { data } = await controlPointApi.get(
            `devices?customerPackageId=${customerPackageId}`,
            {
                withCredentials: true,
            }
        );
        const decoders = withApiResponseNewV2(
            array(deviceDetailManagement)
        ).verify(data);

        if (!decoders.success) {
            return Err({ general: [decoders.message] });
        }

        return Ok(decoders);
    } catch {
        return Err({
            general: ["Err not support"],
        });
    }
};

export const getAllRegionMapping = async (): Promise<
    Result<IBEData<IRegionMapping[]>, GenericErrors>
> => {
    try {
        const { data } = await controlPointApi.get(`region-mappings`, {
            withCredentials: true,
        });
        const decoders = withApiResponseNewV2(
            array(regionMappingDecoder)
        ).verify(data);

        if (!decoders.success) {
            return Err({ general: [decoders.message] });
        }

        return Ok(decoders);
    } catch {
        return Err({
            general: ["Err not support"],
        });
    }
};

export const handleAddConfigDevice = async (
    dataConfig: IFormDataCreateConfigDevice
): Promise<Result<IBEData<IIntegrationConfigsBE>, GenericErrors>> => {
    try {
        const { data } = await controlPointApi.post(
            `integration-configs`,
            dataConfig,
            {
                withCredentials: true,
                headers: {
                    "Content-Type": "application/json",
                },
            }
        );
        if (!data.success) {
            return Err({ general: [data.description] });
        }
        const decoders = withApiResponseNewV2(
            integrationConfigsBEDecoder
        ).verify(data);

        return Ok(decoders);
    } catch {
        return Err({
            general: ["Err not support"],
        });
    }
};
export const handleEditConfigDevice = async (
    dataConfig: IFormDataCreateConfigDevice,
    idConfigDeviceModel: number
): Promise<Result<IBEData<IIntegrationConfigsBE>, GenericErrors>> => {
    try {
        const { data } = await controlPointApi.put(
            `integration-configs/${idConfigDeviceModel}`,
            dataConfig,
            {
                withCredentials: true,
                headers: {
                    "Content-Type": "application/json",
                },
            }
        );
        if (!data.success) {
            return Err({ general: [data.description] });
        }
        const decoders = withApiResponseNewV2(
            integrationConfigsBEDecoder
        ).verify(data);

        return Ok(decoders);
    } catch {
        return Err({
            general: ["Err not support"],
        });
    }
};

export const handleDeleteConfigDevice = async (
    idConfigDevice: number
): Promise<Result<IBEData<string>, GenericErrors>> => {
    try {
        const { data } = await controlPointApi.delete(
            `integration-configs/${idConfigDevice}`,
            {
                withCredentials: true,
            }
        );
        if (!data.success) {
            return Err({ general: [data.description] });
        }
        const decoders = withApiResponseNewV2(string).verify(data);

        return Ok(decoders);
    } catch {
        return Err({
            general: ["Err not support"],
        });
    }
};

export const handleToggleDevice = async (
    idDevice: number,
    isTurnOn: boolean
): Promise<Result<IBEData<string>, GenericErrors>> => {
    try {
        const { data } = await controlPointApi.post(
            `devices/${idDevice}/${isTurnOn ? "activate" : "deactivate"}`,
            {
                withCredentials: true,
            }
        );

        if (!data.success) {
            return Err({ general: [data.description] });
        }
        const decoders = withApiResponseNewV2(string).verify(data);

        return Ok(decoders);
    } catch {
        return Err({
            general: ["Err not support"],
        });
    }
};

export const handleDeleteDevice = async (
    idDevice: number
): Promise<Result<IBEData<string>, GenericErrors>> => {
    try {
        const { data } = await controlPointApi.delete(`devices/${idDevice}`, {
            withCredentials: true,
        });

        if (!data.success) {
            return Err({ general: [data.description] });
        }
        const decoders = withApiResponseNewV2(string).verify(data);

        return Ok(decoders);
    } catch {
        return Err({
            general: ["Err not support"],
        });
    }
};

export const handleAddNewDevice = async (
    dataForm: IFormDataDevice
): Promise<Result<IBEData<IDeviceManagement>, GenericErrors>> => {
    try {
        const { data } = await controlPointApi.post(
            `devices/quick-add`,
            dataForm,
            {
                withCredentials: true,
                headers: {
                    "Content-Type": "application/json",
                },
            }
        );

        if (data.statusCode != STATUS_CODE.OK) {
            return Err({ general: [data.message] });
        }
        const decoders = withApiResponseNewV2(deviceManagementDecoder).verify(
            data
        );

        return Ok(decoders);
    } catch {
        return Err({
            general: ["Err not support"],
        });
    }
};

export const handleUpdateDevice = async (
    dataForm: IFormDataDevice,
    idDevice: number
): Promise<Result<IBEData<IDeviceManagement>, GenericErrors>> => {
    try {
        const { data } = await controlPointApi.put(
            `devices/${idDevice}/quick-update`,
            dataForm,
            {
                withCredentials: true,
                headers: {
                    "Content-Type": "application/json",
                },
            }
        );

        if (data.statusCode != STATUS_CODE.OK) {
            return Err({ general: [data.message] });
        }
        const decoders = withApiResponseNewV2(deviceManagementDecoder).verify(
            data
        );

        return Ok(decoders);
    } catch {
        return Err({
            general: ["Err not support"],
        });
    }
};
