import LoadingData from "@/common/LoadingData";
import ModelConfirm from "@/common/ModelConfirm";
import type { AppDispatch } from "@/store/store";
import type { IDeviceDetailManagement } from "@/types/device.type";
import { EModelConfirmStatus } from "@/types/modelConfirm.type";
import { useState } from "react";
import { useDispatch } from "react-redux";
import {
    getAllDeviceManagementThunk,
    handleDeleteDeviceThunk,
    handleToggleDeviceThunk,
} from "./DeviceManagement.thunk";
import { toast } from "react-toastify";
import { Delete, Power } from "lucide-react";
import { MdOutlineUpdate } from "react-icons/md";
import { useParams } from "react-router";

interface ITableDeviceProps {
    data: IDeviceDetailManagement[];
    loading: boolean;
    showModelEdit: (dataDevice: IDeviceDetailManagement) => void;
}
interface IDataToggleDevice {
    idDevice: number;
    isTurnOn: boolean;
}
const TableDevice = ({ data, loading, showModelEdit }: ITableDeviceProps) => {
    const param = useParams();

    const { customerPackageId } = param;
    const [showModelConfirmToggle, setShowModelConfirmToggle] =
        useState<boolean>(false);
    const [dataConfirmToggle, setDataConfirmToggle] =
        useState<IDataToggleDevice>({ idDevice: 0, isTurnOn: false });
    const [idDevice, setIdDevice] = useState<number>(0);

    const [showModelDeleteDevice, setShowModelDeleteDevice] =
        useState<boolean>(false);

    const dispatch = useDispatch<AppDispatch>();
    const handleShowModelConfirm = (idDevice: number, isTurnOn: boolean) => {
        setDataConfirmToggle((prev) => ({
            ...prev,
            idDevice,
            isTurnOn,
        }));
        setShowModelConfirmToggle(true);
    };
    const handleHideModelConfirm = () => {
        setShowModelConfirmToggle(false);
    };

    const handleShowModelDeleteDevice = (idDevice: number) => {
        setIdDevice(idDevice);
        setShowModelDeleteDevice(true);
    };

    const handleHideModelDeleteDevice = () => {
        setShowModelDeleteDevice(false);
    };

    const handleToggleDevice = async () => {
        const resultAction = await dispatch(
            handleToggleDeviceThunk({
                idDevice: dataConfirmToggle.idDevice,
                isTurnOn: !dataConfirmToggle.isTurnOn,
            })
        );
        if (handleToggleDeviceThunk.fulfilled.match(resultAction)) {
            resultAction.payload.match({
                ok: (val) => {
                    handleHideModelConfirm();
                    dispatch(getAllDeviceManagementThunk(customerPackageId!));
                    toast.success(val.message);
                },
                err: (error) => {
                    handleHideModelConfirm();
                    toast.error(error.general[0]);
                },
            });
        }
    };
    const handleConfirmDeleteDevice = async () => {
        const resultAction = await dispatch(handleDeleteDeviceThunk(idDevice));
        if (handleDeleteDeviceThunk.fulfilled.match(resultAction)) {
            resultAction.payload.match({
                ok: (val) => {
                    handleHideModelDeleteDevice();
                    dispatch(getAllDeviceManagementThunk(customerPackageId!));
                    toast.success(val.message);
                },
                err: (error) => {
                    handleHideModelDeleteDevice();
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
                        <th className="px-6 py-3">Device Name</th>
                        <th className="px-6 py-3">Tuya Device Id</th>
                        <th className="px-6 py-3">Integration </th>
                        <th className="px-6 py-3">Control Point</th>
                        <th className="px-6 py-3">Status</th>
                        <th className="px-6 py-3 ">Action</th>
                    </tr>
                </thead>
                <tbody className="divide-y divide-gray-200 w-full">
                    {loading ? (
                        <tr>
                            <td colSpan={7} className="text-center py-6">
                                <LoadingData titleLoading="Loading device..."></LoadingData>
                            </td>
                        </tr>
                    ) : data.length == 0 ? (
                        <tr>
                            <td
                                colSpan={7}
                                className="text-center py-6 text-gray-400 italic"
                            >
                                <span>
                                    No device added yet or Click <b>View All</b>{" "}
                                    to get a list of device
                                </span>
                            </td>
                        </tr>
                    ) : (
                        data.map((device, idx) => (
                            <tr
                                key={idx}
                                className="hover:bg-gray-50 transition-colors duration-200 hover:cursor-pointer even:bg-gray-50/50 text-center"
                            >
                                <td className="px-6 py-4 font-medium text-gray-900 whitespace-nowrap">
                                    {idx + 1}
                                </td>

                                <td className="px-6 py-4 text-gray-700 font-medium">
                                    {device.device.deviceName}
                                </td>

                                <td className="px-6 py-4 text-gray-700 font-medium">
                                    {device.device.tuyaDeviceId}
                                </td>

                                <td className="px-6 py-4 text-gray-700 font-medium">
                                    {device.integrationName}
                                </td>

                                <td className="px-6 py-4 text-gray-700 font-medium">
                                    {device.controlPointName}
                                </td>

                                <td className="px-6 py-4 text-gray-700 font-medium">
                                    {device.device.status}
                                </td>

                                <td className="px-6 py-4 whitespace-nowrap flex justify-center">
                                    <button
                                        className="hover:cursor-pointer text-indigo-600 hover:text-indigo-900 hover:bg-indigo-50 p-2 rounded-md transition-all duration-300"
                                        onClick={() =>
                                            handleShowModelConfirm(
                                                device.device.id,
                                                device.device.isEnabled
                                            )
                                        }
                                        title={
                                            device.device.isEnabled
                                                ? "Turn off"
                                                : "Turn on"
                                        }
                                    >
                                        {device.device.isEnabled ? (
                                            <Power className="w-4 h-4 text-red-500" />
                                        ) : (
                                            <Power className="w-4 h-4 text-green-500" />
                                        )}
                                    </button>
                                    <button
                                        className="hover:cursor-pointer text-red-600 hover:text-red-900 hover:bg-indigo-50 p-2 rounded-md transition-all duration-300"
                                        title={"delete"}
                                        onClick={() =>
                                            handleShowModelDeleteDevice(
                                                device.device.id
                                            )
                                        }
                                    >
                                        <Delete className="w-4 h-4" />
                                    </button>
                                    <button
                                        className="hover:cursor-pointer text-blue-600 hover:text-blue-900 hover:bg-indigo-50 p-2 rounded-md transition-all duration-300"
                                        title="Update"
                                        onClick={() => showModelEdit(device)}
                                    >
                                        <MdOutlineUpdate className="w-4 h-4" />
                                    </button>
                                </td>
                            </tr>
                        ))
                    )}
                </tbody>
            </table>
            {showModelConfirmToggle && (
                <ModelConfirm
                    title={`Confirm ${
                        dataConfirmToggle.isTurnOn ? "Turn Off" : "Turn On"
                    } Device`}
                    detail={`Are you sure you want to ${
                        dataConfirmToggle.isTurnOn ? "turn off" : "turn on"
                    } device?`}
                    status={EModelConfirmStatus.INFORMATION}
                    handleAccessConfirmModel={handleToggleDevice}
                    handleCloseConfirmModel={handleHideModelConfirm}
                ></ModelConfirm>
            )}
            {showModelDeleteDevice && (
                <ModelConfirm
                    title={`Confirm Delete Device`}
                    detail={`Are you sure you want to DELETE device?`}
                    status={EModelConfirmStatus.WARNING}
                    handleAccessConfirmModel={handleConfirmDeleteDevice}
                    handleCloseConfirmModel={handleHideModelDeleteDevice}
                ></ModelConfirm>
            )}
        </>
    );
};

export default TableDevice;
