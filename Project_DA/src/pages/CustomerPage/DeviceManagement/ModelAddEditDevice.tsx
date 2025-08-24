import Loading from "@/common/Loading";
import { FaTimes } from "react-icons/fa";
import {
    selectIntegrationConfig,
    selectLoading,
} from "./DeviceManagement.slice";
import { useDispatch, useSelector } from "react-redux";
import SelectMuilti from "@/common/SelectMuilti";
import InputField from "@/common/InputField";
import { formFieldsDeviceData } from "@/data/device.data";
import type { IOption } from "@/common/SelectField";
import { useEffect, useState, type ChangeEvent } from "react";
import type { AppDispatch } from "@/store/store";
import {
    fetchAllControlPointByCustomerPackageThunk,
    handleGetAllControlPointServiceUnassignedByCustomerPackageIdThunk,
} from "../ControlPoint/ControlPoint.thunk";
import { useParams } from "react-router";
import {
    selectListControlPointByCustomerPackageID,
    selectListControlPointUnassignedByCustomerPackageID,
} from "../ControlPoint/ControlPoint.slice";
import {
    initFormDataDevice,
    type IDeviceDetailManagement,
    type IFormDataDevice,
} from "@/types/device.type";
import type { IErrors } from "@/types/common.type";
import * as yup from "yup";
import axios from "axios";
import { toast } from "react-toastify";
import {
    getAllDeviceManagementThunk,
    getAllIntegrationConfigThunk,
    handleAddNewDeviceThunk,
    handleUpdateDeviceThunk,
} from "./DeviceManagement.thunk";

interface IModelAddEditDeviceProps {
    dataUpdateDevice: IDeviceDetailManagement | null;
    onCancel: () => void;
}

const ModelAddEditDevice = ({
    dataUpdateDevice,
    onCancel,
}: IModelAddEditDeviceProps) => {
    const param = useParams();
    const { customerPackageId } = param;

    const dispatch = useDispatch<AppDispatch>();
    const isLoading = useSelector(selectLoading);
    const getDataConfig = useSelector(selectIntegrationConfig);
    const listControlPointUnassignedByCustomerPackageID = useSelector(
        selectListControlPointUnassignedByCustomerPackageID
    );

    const [formDataDevice, setFormDataDevice] =
        useState<IFormDataDevice>(initFormDataDevice);
    const [errors, setErrors] = useState<IErrors>({});

    const listDataControlPoint: IOption[] =
        listControlPointUnassignedByCustomerPackageID.map(
            (listControl): IOption => {
                return {
                    label: listControl.name,
                    value: String(listControl.id),
                };
            }
        );

    const listDataConfigOption: IOption[] = getDataConfig.map(
        (dataConfig): IOption => {
            return {
                value: String(dataConfig.id),
                label: dataConfig.name,
            };
        }
    );

    const validationSchema = yup.object({
        controlPointId: yup
            .string()
            .required("You need to select Control Point option!"),
        tuyaDeviceId: yup.string().required("Tuya Device Id cannot be blank!"),
        integrationConfigId: yup
            .string()
            .required("You need to select Integration Config option!"),
    });

    useEffect(() => {
        dispatch(
            handleGetAllControlPointServiceUnassignedByCustomerPackageIdThunk(
                +customerPackageId!
            )
        );

        dispatch(getAllIntegrationConfigThunk());
    }, []);

    useEffect(() => {
        if (dataUpdateDevice) {
            setFormDataDevice((prev) => ({
                ...prev,
                tuyaDeviceId: dataUpdateDevice.device.tuyaDeviceId,
                controlPointId: dataUpdateDevice.device.controlPointId,
                integrationConfigId: dataUpdateDevice.device.integrationId,
            }));
        } else {
            setFormDataDevice(initFormDataDevice);
        }
        return () => {
            setFormDataDevice(initFormDataDevice);
        };
    }, []);

    const handleChangeSelectControlPoint = (option: IOption) => {
        setFormDataDevice((prev) => ({
            ...prev,
            controlPointId: +option.value,
        }));
        setErrors((prev) => ({
            ...prev,
            controlPointId: "",
        }));
    };
    const handleChangeSelectIntegrationConfig = (option: IOption) => {
        setFormDataDevice((prev) => ({
            ...prev,
            integrationConfigId: +option.value,
        }));
        setErrors((prev) => ({
            ...prev,
            integrationConfigId: "",
        }));
    };

    const handleChangeInput = (e: ChangeEvent<HTMLInputElement>) => {
        const { name, value } = e.target;
        setFormDataDevice((prev) => ({
            ...prev,
            [name]: value,
        }));
        setErrors((prev) => ({
            ...prev,
            [name]: "",
        }));
    };
    const handleAddConfigDevice = async () => {
        setErrors({});
        try {
            await validationSchema.validate(formDataDevice, {
                abortEarly: false,
            });
            const resultAction = await dispatch(
                handleAddNewDeviceThunk(formDataDevice)
            );
            if (handleAddNewDeviceThunk.fulfilled.match(resultAction)) {
                resultAction.payload.match({
                    ok: (val) => {
                        handleCancelModel();
                        dispatch(getAllDeviceManagementThunk());
                        toast.success(val.message);
                    },
                    err: (error) => {
                        handleCancelModel();
                        toast.error(error.general[0]);
                    },
                });
            }
        } catch (error) {
            const newErrors: Record<string, string> = {};

            if (error instanceof yup.ValidationError) {
                error.inner.forEach((err: yup.ValidationError) => {
                    newErrors[err.path!] = err.message;
                });
                setErrors(newErrors);
            } else if (axios.isAxiosError(error)) {
                toast.error(
                    error.response?.data?.message || "An error occurred"
                );
            } else {
                toast.error("An unexpected error occurred");
            }
        }
    };
    const handleEditConfigDevice = async () => {
        setErrors({});
        try {
            await validationSchema.validate(formDataDevice, {
                abortEarly: false,
            });
            const resultAction = await dispatch(
                handleUpdateDeviceThunk({
                    dataForm: formDataDevice,
                    idDevice: dataUpdateDevice?.device.id!,
                })
            );
            if (handleUpdateDeviceThunk.fulfilled.match(resultAction)) {
                resultAction.payload.match({
                    ok: (val) => {
                        handleCancelModel();
                        dispatch(getAllDeviceManagementThunk());
                        toast.success(val.message);
                    },
                    err: (error) => {
                        handleCancelModel();
                        toast.error(error.general[0]);
                    },
                });
            }
        } catch (error) {
            const newErrors: Record<string, string> = {};

            if (error instanceof yup.ValidationError) {
                error.inner.forEach((err: yup.ValidationError) => {
                    newErrors[err.path!] = err.message;
                });
                setErrors(newErrors);
            } else if (axios.isAxiosError(error)) {
                toast.error(
                    error.response?.data?.message || "An error occurred"
                );
            } else {
                toast.error("An unexpected error occurred");
            }
        }
    };
    const handleCancelModel = () => {
        setFormDataDevice(initFormDataDevice);
        onCancel();
    };
    return (
        <div className="fixed inset-0 z-50 bg-black/40 flex justify-center items-center px-8 font-[roboto] ">
            {isLoading && <Loading backdropBlur={true}></Loading>}
            <div className="bg-white rounded-2xl w-full max-w-xl relative shadow-2xl ring-2 ring-cyan-500 overflow-hidden ">
                <div className="p-8 max-h-[90vh]">
                    <button
                        className="absolute top-4 right-4 text-gray-400 hover:text-gray-700 hover:cursor-pointer"
                        onClick={handleCancelModel}
                        title="Close"
                        aria-label="Close modal"
                    >
                        <FaTimes className="text-lg" />
                    </button>

                    <h2 className="text-2xl font-bold text-center text-gray-800 mb-6 max-[1600px]:mb-2">
                        {dataUpdateDevice ? "Update" : "Add New"} Device
                    </h2>

                    <div className="space-y-8">
                        <div className="grid sm:grid-cols-2 gap-6 ">
                            <SelectMuilti
                                id="controlPointId"
                                isMulti={false}
                                label="Control Point"
                                options={listDataControlPoint}
                                valueProps={listDataControlPoint.find(
                                    (controlPoint) =>
                                        +controlPoint.value ==
                                        formDataDevice.controlPointId
                                )}
                                error={errors.controlPointId}
                                classNameProps="col-span-2"
                                placeholder="Select Control Point"
                                onChangeSelect={
                                    handleChangeSelectControlPoint as (
                                        values:
                                            | IOption
                                            | readonly IOption[]
                                            | null
                                    ) => void
                                }
                            />

                            <SelectMuilti
                                id="integrationConfigId"
                                isMulti={false}
                                label="Integration Config"
                                error={errors.integrationConfigId}
                                options={listDataConfigOption}
                                valueProps={listDataConfigOption.find(
                                    (item) =>
                                        +item.value ==
                                        formDataDevice.integrationConfigId
                                )}
                                classNameProps="col-span-2"
                                placeholder="Select Integration Config"
                                onChangeSelect={
                                    handleChangeSelectIntegrationConfig as (
                                        values:
                                            | IOption
                                            | readonly IOption[]
                                            | null
                                    ) => void
                                }
                            />

                            {formFieldsDeviceData.map((field) => (
                                <InputField
                                    id={field.id}
                                    label={field.label}
                                    icon={field.icon}
                                    type={field.type}
                                    placeholder={field.placeholder}
                                    error={errors[field.id]}
                                    classNameProps={field.classNameProps}
                                    value={formDataDevice.tuyaDeviceId}
                                    key={field.id}
                                    onChangeInput={handleChangeInput}
                                ></InputField>
                            ))}
                        </div>

                        <div className="flex justify-end gap-3 pt-4 ">
                            <button
                                type="button"
                                className="hover:cursor-pointer px-4 py-2 rounded-lg border border-gray-300 text-sm text-gray-700 hover:bg-gray-100"
                                onClick={handleCancelModel}
                            >
                                Cancel
                            </button>
                            <button
                                onClick={
                                    dataUpdateDevice
                                        ? handleEditConfigDevice
                                        : handleAddConfigDevice
                                }
                                className="hover:cursor-pointer px-5 py-2 rounded-lg bg-indigo-600 text-white text-sm font-medium transition hover:bg-indigo-700 disabled:bg-gray-300 disabled:cursor-not-allowed"
                            >
                                {dataUpdateDevice ? "Update" : "Add"} Device
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default ModelAddEditDevice;
