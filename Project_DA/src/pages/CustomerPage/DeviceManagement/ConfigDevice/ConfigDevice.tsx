import Banner from "@/common/Banner";
import ToolBar from "@/common/ToolBar";
import { IoMdArrowRoundBack } from "react-icons/io";
import { useNavigate } from "react-router";
import TableConfigDevice from "./TableConfigDevice";
import { useDispatch, useSelector } from "react-redux";
import type { AppDispatch } from "@/store/store";
import { getAllIntegrationConfigThunk } from "../DeviceManagement.thunk";
import {
    initializeDeviceManagement,
    selectIntegrationConfig,
    selectLoading,
} from "../DeviceManagement.slice";
import { useEffect, useState } from "react";
import ModelCreateConfigDevice from "./ModelCreateConfigDevice";

const ConfigDevice = () => {
    const navigate = useNavigate();
    const dispatch = useDispatch<AppDispatch>();

    const getDataConfig = useSelector(selectIntegrationConfig);
    const isLoading = useSelector(selectLoading);

    const [showModelCreateDeviceConfig, setShowModelCreateDeviceConfig] =
        useState<boolean>(false);
    const [idConfigDeviceModel, setIdConfigDeviceModel] = useState<
        number | undefined
    >(undefined);

    const handleGetAllDeviceConfig = () => {
        dispatch(getAllIntegrationConfigThunk());
    };

    const handleOpenModelCreateDeviceConfig = (idConfigDevice?: number) => {
        if (idConfigDevice) {
            setIdConfigDeviceModel(idConfigDevice);
        }
        setShowModelCreateDeviceConfig(true);
    };

    const handleHideModelCreateDeviceConfig = () => {
        setIdConfigDeviceModel(undefined);
        setShowModelCreateDeviceConfig(false);
    };

    useEffect(() => {
        return () => {
            dispatch(initializeDeviceManagement());
        };
    }, []);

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
                <Banner
                    title=" Welcome to your Config Device Dashboard"
                    detail="Keep your devices up to date and manage them easily. Add new personal information or update existing profiles at any time."
                    classProps="bg-indigo-50 border-indigo-200 text-indigo-800"
                ></Banner>

                <div className="bg-white rounded-xl shadow p-4 md:p-6 overflow-x-auto">
                    <ToolBar
                        title="Device Config"
                        textButtonAdd="Add Device Config"
                        isAddData={true}
                        isViewAll={true}
                        isImportData={false}
                        textButtonGetAllData="View All"
                        handleGetAllDataUser={handleGetAllDeviceConfig}
                        handleAdd={() => handleOpenModelCreateDeviceConfig()}
                    ></ToolBar>

                    <div className="overflow-x-auto">
                        <TableConfigDevice
                            data={getDataConfig}
                            loading={isLoading}
                            onEditConfigDevice={
                                handleOpenModelCreateDeviceConfig
                            }
                        ></TableConfigDevice>
                    </div>
                </div>

                {showModelCreateDeviceConfig && (
                    <ModelCreateConfigDevice
                        onCancel={handleHideModelCreateDeviceConfig}
                        idConfigDeviceModel={idConfigDeviceModel}
                    ></ModelCreateConfigDevice>
                )}
            </div>
        </div>
    );
};

export default ConfigDevice;
