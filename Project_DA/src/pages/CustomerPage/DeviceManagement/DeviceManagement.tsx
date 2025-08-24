import ToolBar from "@/common/ToolBar";
import type { AppDispatch } from "@/store/store";
import { IoMdArrowRoundBack } from "react-icons/io";
import { useDispatch, useSelector } from "react-redux";
import { useNavigate, useParams } from "react-router";
import {
    initializeDeviceManagement,
    selectDeviceManagement,
    selectLoading,
} from "./DeviceManagement.slice";
import TableDevice from "./TableDevice";
import { useEffect, useState } from "react";
import { getAllDeviceManagementThunk } from "./DeviceManagement.thunk";
import ModelAddEditDevice from "./ModelAddEditDevice";
import PackageInfoBanner from "@/components/customer/PackageInfoBanner";
import type { IDeviceDetailManagement } from "@/types/device.type";

const DeviceManagement = () => {
    const navigate = useNavigate();
    const dispatch = useDispatch<AppDispatch>();
    const param = useParams();

    const { customerPackageId } = param;
    const allDeviceData = useSelector(selectDeviceManagement);
    const isLoading = useSelector(selectLoading);
    const [dataUpdateDevice, setDataUpdateDevice] =
        useState<IDeviceDetailManagement | null>(null);
    const [deviceData, setDeviceData] =
        useState<IDeviceDetailManagement[]>(allDeviceData);
    const [showModelAddCreateDevice, setShowModelAddCreateDevice] =
        useState<boolean>(false);

    const handleAddCreateDevice = () => {
        setDataUpdateDevice(null);
        setShowModelAddCreateDevice(true);
    };

    const handleHideAddCreateDevice = () => {
        setShowModelAddCreateDevice(false);
    };

    const handleGetAllDevice = () => {
        dispatch(getAllDeviceManagementThunk(customerPackageId!));
    };

    const handleShowModelUpdateDevice = (
        dataDevice: IDeviceDetailManagement
    ) => {
        setDataUpdateDevice(dataDevice);
        setShowModelAddCreateDevice(true);
    };

    useEffect(() => {
        setDeviceData(allDeviceData);
    }, [allDeviceData]);

    useEffect(() => {
        return () => {
            dispatch(initializeDeviceManagement());
        };
    }, [dispatch]);

    const handleFilterDeviceByName = (value: string) => {
        const filteredData = allDeviceData.filter((device) => {
            return device.device.deviceName
                .toLowerCase()
                .includes(value.toLowerCase());
        });
        setDeviceData(filteredData);
    };

    return (
        <div className="flex-1 overflow-auto ml-5 max-[1600px]:p-3 font-[roboto] min-[1600px]:px-28">
            <div className="container">
                <button
                    onClick={() => navigate("/customer/service")}
                    className="hover:cursor-pointer mt-3 flex items-center gap-2 text-sm font-medium text-gray-600 hover:text-indigo-600 transition mb-6 group"
                >
                    <IoMdArrowRoundBack className="w-5 h-5 transition-transform group-hover:-translate-x-1" />
                    <span>Back</span>
                </button>
                <PackageInfoBanner />
                <div className="bg-white rounded-xl shadow p-4 md:p-6 overflow-x-auto">
                    <ToolBar
                        title="Device Management"
                        textButtonAdd="Add Device"
                        isAddData={true}
                        isViewAll={true}
                        isImportData={false}
                        textButtonGetAllData="View All"
                        handleSearch={handleFilterDeviceByName}
                        handleAdd={handleAddCreateDevice}
                        handleGetAllDataUser={handleGetAllDevice}
                    ></ToolBar>

                    <div className="overflow-x-auto">
                        <TableDevice
                            data={deviceData}
                            loading={isLoading}
                            showModelEdit={handleShowModelUpdateDevice}
                        ></TableDevice>
                    </div>
                </div>
            </div>
            {showModelAddCreateDevice && (
                <ModelAddEditDevice
                    dataUpdateDevice={dataUpdateDevice}
                    onCancel={handleHideAddCreateDevice}
                ></ModelAddEditDevice>
            )}
        </div>
    );
};

export default DeviceManagement;
