import LoadingData from "@/common/LoadingData";
import ModelConfirm from "@/common/ModelConfirm";
import type { AppDispatch } from "@/store/store";
import type { IIntegrationConfig } from "@/types/device.type";
import { EModelConfirmStatus } from "@/types/modelConfirm.type";
import { Delete, Edit, Eye, EyeOff } from "lucide-react";
import { useState } from "react";
import { useDispatch } from "react-redux";
import {
    getAllIntegrationConfigThunk,
    handleDeleteConfigDeviceThunk,
} from "../DeviceManagement.thunk";
import { toast } from "react-toastify";
import { CgEyeAlt } from "react-icons/cg";
import { maskText } from "@/utils/utils";

export interface ITableConfigDeviceProps {
    data: IIntegrationConfig[];
    loading: boolean;
    onEditConfigDevice: (idConfigModel: number) => void;
}
const TableConfigDevice = ({
    data,
    loading,
    onEditConfigDevice,
}: ITableConfigDeviceProps) => {
    const [showModelDeleteDeviceConfig, setShowModelDeleteDeviceConfig] =
        useState<boolean>(false);
    const [configDevice, setConfigDevice] = useState<number>(0);
    const [visibleClientIds, setVisibleClientIds] = useState<Set<number>>(
        new Set()
    );
    const [visibleClientSecrets, setVisibleClientSecrets] = useState<
        Set<number>
    >(new Set());

    const dispatch = useDispatch<AppDispatch>();
    const handleOpenModelDeleteDeviceConfig = (idConfigDevice: number) => {
        setConfigDevice(idConfigDevice);
        setShowModelDeleteDeviceConfig(true);
    };

    const handleHideModelDeleteDeviceConfig = () => {
        setShowModelDeleteDeviceConfig(false);
    };

    const toggleClientIdVisibility = (deviceId: number) => {
        setVisibleClientIds((prev) => {
            const newSet = new Set(prev);
            if (newSet.has(deviceId)) {
                newSet.delete(deviceId);
            } else {
                newSet.add(deviceId);
            }
            return newSet;
        });
    };

    const toggleClientSecretVisibility = (deviceId: number) => {
        setVisibleClientSecrets((prev) => {
            const newSet = new Set(prev);
            if (newSet.has(deviceId)) {
                newSet.delete(deviceId);
            } else {
                newSet.add(deviceId);
            }
            return newSet;
        });
    };

    const handleConfirmDeleteDevice = async () => {
        const resultAction = await dispatch(
            handleDeleteConfigDeviceThunk(configDevice)
        );
        if (handleDeleteConfigDeviceThunk.fulfilled.match(resultAction)) {
            resultAction.payload.match({
                ok: (val) => {
                    dispatch(getAllIntegrationConfigThunk());
                    handleHideModelDeleteDeviceConfig();
                    toast.success(val.message);
                },
                err: (error) => {
                    handleHideModelDeleteDeviceConfig();
                    toast.error(error.general[0]);
                },
            });
        }
    };

    return (
        <>
            <table className="text-sm text-left text-gray-700 w-full">
                <thead className="bg-gray-100 text-gray-500 ">
                    <tr className="text-center">
                        <th className="px-6 py-3">No</th>
                        <th className="px-6 py-3">Name</th>
                        <th className="px-6 py-3">Client Id</th>
                        <th className="px-6 py-3">Client Secret</th>
                        <th className="px-6 py-3">Region Code</th>
                        <th className="px-6 py-3">Action</th>
                    </tr>
                </thead>
                <tbody className="divide-y divide-gray-200 w-full">
                    {loading ? (
                        <tr>
                            <td colSpan={6} className="text-center py-6">
                                <LoadingData titleLoading="Loading device..."></LoadingData>
                            </td>
                        </tr>
                    ) : data.length == 0 ? (
                        <tr>
                            <td
                                colSpan={6}
                                className="text-center py-6 text-gray-400 italic"
                            >
                                <span>
                                    No device added yet or Click <b>View All</b>{" "}
                                    to get a list of device config
                                </span>
                            </td>
                        </tr>
                    ) : (
                        data.map((deviceConfig, idx) => (
                            <tr
                                key={idx}
                                className="hover:bg-gray-50 transition-colors duration-200 hover:cursor-pointer even:bg-gray-50/50 text-center"
                            >
                                <td className="px-6 py-4 font-medium text-gray-900 whitespace-nowrap">
                                    {idx + 1}
                                </td>

                                <td className="px-6 py-4 text-gray-700 font-medium">
                                    {deviceConfig.name}
                                </td>

                                <td className="px-6 py-4 text-gray-700 font-medium items-center">
                                    <div className="flex items-center gap-4 justify-center">
                                        <span className="">
                                            {maskText(
                                                deviceConfig.clientId,
                                                visibleClientIds.has(
                                                    deviceConfig.id
                                                )
                                            )}
                                        </span>
                                        <button
                                            className="text-gray-400 hover:text-gray-600 cursor-pointer p-1 rounded-md hover:bg-gray-100 transition-colors"
                                            onClick={() =>
                                                toggleClientIdVisibility(
                                                    deviceConfig.id
                                                )
                                            }
                                            title={
                                                visibleClientIds.has(
                                                    deviceConfig.id
                                                )
                                                    ? "Hide Client ID"
                                                    : "Show Client ID"
                                            }
                                        >
                                            {visibleClientIds.has(
                                                deviceConfig.id
                                            ) ? (
                                                <EyeOff className="w-4 h-4" />
                                            ) : (
                                                <Eye className="w-4 h-4" />
                                            )}
                                        </button>
                                    </div>
                                </td>

                                <td className="px-6 py-4 text-gray-700 font-medium">
                                    <div className="flex items-center gap-4 justify-center">
                                        <span className="">
                                            {maskText(
                                                deviceConfig.clientSecret,
                                                visibleClientSecrets.has(
                                                    deviceConfig.id
                                                )
                                            )}
                                        </span>
                                        <button
                                            className="text-gray-400 hover:text-gray-600 cursor-pointer p-1 rounded-md hover:bg-gray-100 transition-colors"
                                            onClick={() =>
                                                toggleClientSecretVisibility(
                                                    deviceConfig.id
                                                )
                                            }
                                            title={
                                                visibleClientSecrets.has(
                                                    deviceConfig.id
                                                )
                                                    ? "Hide Client Secret"
                                                    : "Show Client Secret"
                                            }
                                        >
                                            {visibleClientSecrets.has(
                                                deviceConfig.id
                                            ) ? (
                                                <EyeOff className="w-4 h-4" />
                                            ) : (
                                                <Eye className="w-4 h-4" />
                                            )}
                                        </button>
                                    </div>
                                </td>

                                <td className="px-6 py-4 text-gray-700 font-medium">
                                    {deviceConfig.regionCode}
                                </td>

                                <td className="px-6 py-4 whitespace-nowrap">
                                    <button
                                        className="hover:cursor-pointer text-indigo-600 hover:text-indigo-900 hover:bg-indigo-50 p-2 rounded-md transition-all duration-300"
                                        title={"edit"}
                                        onClick={() =>
                                            onEditConfigDevice(deviceConfig.id)
                                        }
                                    >
                                        <Edit className="w-4 h-4" />
                                    </button>
                                    <button
                                        className="hover:cursor-pointer text-red-600 hover:text-red-900 hover:bg-indigo-50 p-2 rounded-md transition-all duration-300"
                                        title={"delete"}
                                        onClick={() =>
                                            handleOpenModelDeleteDeviceConfig(
                                                deviceConfig.id
                                            )
                                        }
                                    >
                                        <Delete className="w-4 h-4" />
                                    </button>
                                </td>
                            </tr>
                        ))
                    )}
                </tbody>
            </table>
            {showModelDeleteDeviceConfig && (
                <ModelConfirm
                    title="Confirm Delete Config Device"
                    detail={`Are you sure you want to delete config device?`}
                    status={EModelConfirmStatus.WARNING}
                    handleAccessConfirmModel={handleConfirmDeleteDevice}
                    handleCloseConfirmModel={handleHideModelDeleteDeviceConfig}
                ></ModelConfirm>
            )}
        </>
    );
};

export default TableConfigDevice;
