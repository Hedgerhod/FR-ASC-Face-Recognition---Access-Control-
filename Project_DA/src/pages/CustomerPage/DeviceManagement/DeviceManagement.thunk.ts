import {
    getAllDeviceManagement,
    getAllRegionMapping,
    getIntegrationConfig,
    getIntegrationConfigByIdConfig,
    handleAddConfigDevice,
    handleAddNewDevice,
    handleDeleteConfigDevice,
    handleDeleteDevice,
    handleEditConfigDevice,
    handleToggleDevice,
    handleUpdateDevice,
} from "@/service/customer/device.service";
import type { IBEData } from "@/types/common.type";
import type {
    IDataUpdateDevice,
    IDeviceDetailManagement,
    IDeviceManagement,
    IFormDataCreateConfigDevice,
    IFormDataDevice,
    IIntegrationConfig,
    IIntegrationConfigsBE,
    IRegionMapping,
} from "@/types/device.type";
import type { GenericErrors } from "@/types/error.type";
import type { Result } from "@hqoss/monads";
import { createAsyncThunk } from "@reduxjs/toolkit";

export const getAllIntegrationConfigThunk = createAsyncThunk<
    Result<IBEData<IIntegrationConfig[]>, GenericErrors>
>("listIntegrationConfig", async () => {
    return await getIntegrationConfig();
});

export const getIntegrationConfigByIdThunk = createAsyncThunk<
    Result<IBEData<IIntegrationConfig>, GenericErrors>,
    number
>("integrationConfigById", async (idConfig: number) => {
    return await getIntegrationConfigByIdConfig(idConfig);
});

export const getAllDeviceManagementThunk = createAsyncThunk<
    Result<IBEData<IDeviceDetailManagement[]>, GenericErrors>,
    string
>("listDeviceManagement", async (customerPackageId: string) => {
    return await getAllDeviceManagement(customerPackageId);
});

export const getAllRegionMappingThunk = createAsyncThunk<
    Result<IBEData<IRegionMapping[]>, GenericErrors>
>("listRegionMapping", async () => {
    return await getAllRegionMapping();
});

export const handleCreateConfigDeviceThunk = createAsyncThunk<
    Result<IBEData<IIntegrationConfigsBE>, GenericErrors>,
    IFormDataCreateConfigDevice
>("createConfigDevice", async (dataConfig: IFormDataCreateConfigDevice) => {
    return await handleAddConfigDevice(dataConfig);
});

export const handleEditConfigDeviceThunk = createAsyncThunk<
    Result<IBEData<IIntegrationConfigsBE>, GenericErrors>,
    { dataConfig: IFormDataCreateConfigDevice; idConfigDeviceModel: number }
>("editConfigDevice", async ({ dataConfig, idConfigDeviceModel }) => {
    return await handleEditConfigDevice(dataConfig, idConfigDeviceModel);
});

export const handleDeleteConfigDeviceThunk = createAsyncThunk<
    Result<IBEData<string>, GenericErrors>,
    number
>("deleteConfigDevice", async (idConfigDevice: number) => {
    return await handleDeleteConfigDevice(idConfigDevice);
});

export const handleToggleDeviceThunk = createAsyncThunk<
    Result<IBEData<string>, GenericErrors>,
    { idDevice: number; isTurnOn: boolean }
>("toggleDevice", async ({ idDevice, isTurnOn }) => {
    return await handleToggleDevice(idDevice, isTurnOn);
});

export const handleDeleteDeviceThunk = createAsyncThunk<
    Result<IBEData<string>, GenericErrors>,
    number
>("deleteDevice", async (idDevice: number) => {
    return await handleDeleteDevice(idDevice);
});

export const handleAddNewDeviceThunk = createAsyncThunk<
    Result<IBEData<IDeviceManagement>, GenericErrors>,
    IFormDataDevice
>("addNewDevice", async (dataForm: IFormDataDevice) => {
    return await handleAddNewDevice(dataForm);
});

export const handleUpdateDeviceThunk = createAsyncThunk<
    Result<IBEData<IDeviceManagement>, GenericErrors>,
    IDataUpdateDevice
>("updateDevice", async ({ dataForm, idDevice }) => {
    return await handleUpdateDevice(dataForm, idDevice);
});
