import { useDispatch, useSelector } from "react-redux";
import { selectLoading, selectRegionMapping } from "../DeviceManagement.slice";
import Loading from "@/common/Loading";
import { FaTimes } from "react-icons/fa";
import { formFieldsConfigData } from "@/data/device.data";
import InputField from "@/common/InputField";
import SelectMuilti from "@/common/SelectMuilti";
import type { IOption } from "@/common/SelectField";
import { useEffect, useState, type ChangeEvent } from "react";
import type { AppDispatch } from "@/store/store";
import {
    getAllRegionMappingThunk,
    getIntegrationConfigByIdThunk,
    handleCreateConfigDeviceThunk,
    handleEditConfigDeviceThunk,
} from "../DeviceManagement.thunk";
import * as yup from "yup";
import {
    initDataCreateConfigDevice,
    type IFormDataCreateConfigDevice,
    type IRegionMapping,
} from "@/types/device.type";
import type { IErrors } from "@/types/common.type";
import axios from "axios";
import { toast } from "react-toastify";

interface IModelCreateConfigDeviceProps {
    idConfigDeviceModel?: number;
    onCancel: () => void;
}
const ModelCreateConfigDevice = ({
    idConfigDeviceModel,
    onCancel,
}: IModelCreateConfigDeviceProps) => {
    const dispatch = useDispatch<AppDispatch>();
    const [errors, setErrors] = useState<IErrors>({});

    useEffect(() => {
        dispatch(getAllRegionMappingThunk());
        if (idConfigDeviceModel) {
            handleFetchConfigDeviceById();
        }
    }, []);

    const handleFetchConfigDeviceById = async () => {
        const resultAction = await dispatch(
            getIntegrationConfigByIdThunk(idConfigDeviceModel!)
        );
        if (getIntegrationConfigByIdThunk.fulfilled.match(resultAction)) {
            resultAction.payload.match({
                ok: (val) => {
                    setFormDataCreateConfigDevice((prev) => ({
                        ...prev,
                        name: val.data.name,
                        clientId: val.data.clientId,
                        clientSecret: val.data.clientSecret,
                        regionCode: val.data.regionCode,
                    }));
                },
                err: (error) => {
                    toast.error(error.general[0]);
                },
            });
        }
    };

    const isLoading = useSelector(selectLoading);
    const regionData = useSelector(selectRegionMapping);
    const [formDataCreateConfigDevice, setFormDataCreateConfigDevice] =
        useState<IFormDataCreateConfigDevice>(initDataCreateConfigDevice);

    const validationSchema = yup.object({
        regionCode: yup
            .string()
            .required(" You need to select Region Code option"),
        name: yup.string().required("Name cannot be blank!"),
        clientSecret: yup.string().required("Client Secret cannot be blank!"),
        clientId: yup
            .string()
            .required("Client Id is required for Security Guards"),
    });

    const mappingListOption = (): IOption[] => {
        return regionData.map((item: IRegionMapping) => {
            return {
                value: item.regionCode,
                label: `${item.description}(${item.regionCode})`,
            };
        });
    };
    const handleCancelAddCreateConfigDevice = () => {
        setErrors({});
        setFormDataCreateConfigDevice(initDataCreateConfigDevice);
        onCancel();
    };
    const handleChoiceRegionCode = (regionCode: IOption) => {
        setFormDataCreateConfigDevice((prev) => ({
            ...prev,
            regionCode: regionCode.value,
        }));
        setErrors((prev) => ({
            ...prev,
            regionCode: "",
        }));
    };
    const handleChangeInput = (e: ChangeEvent<HTMLInputElement>) => {
        const { name, value } = e.target;
        setFormDataCreateConfigDevice((prev) => ({
            ...prev,
            [name]: value,
        }));
        setErrors((prev) => ({
            ...prev,
            [name]: "",
        }));
    };
    const handleAddConfigDevice = async (isAdd: boolean) => {
        setErrors({});
        try {
            await validationSchema.validate(formDataCreateConfigDevice, {
                abortEarly: false,
            });
            if (isAdd) {
                const resultAction = await dispatch(
                    handleCreateConfigDeviceThunk(formDataCreateConfigDevice)
                );
                if (
                    handleCreateConfigDeviceThunk.fulfilled.match(resultAction)
                ) {
                    resultAction.payload.match({
                        ok: (val) => {
                            handleCancelAddCreateConfigDevice();
                            toast.success(val.message);
                        },
                        err: (error) => {
                            toast.error(error.general[0]);
                        },
                    });
                }
            } else {
                const resultAction = await dispatch(
                    handleEditConfigDeviceThunk({
                        dataConfig: formDataCreateConfigDevice,
                        idConfigDeviceModel: idConfigDeviceModel!,
                    })
                );
                if (handleEditConfigDeviceThunk.fulfilled.match(resultAction)) {
                    resultAction.payload.match({
                        ok: (val) => {
                            handleCancelAddCreateConfigDevice();
                            toast.success(val.message);
                        },
                        err: (error) => {
                            toast.error(error.general[0]);
                        },
                    });
                }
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
    return (
        <div className="fixed inset-0 z-50 bg-black/40 flex justify-center items-center px-8 font-[roboto] ">
            {isLoading && <Loading backdropBlur={true}></Loading>}
            <div className="bg-white rounded-2xl w-full max-w-xl relative shadow-2xl ring-2 ring-cyan-500 overflow-hidden ">
                <div className="p-8 max-h-[90vh]">
                    <button
                        className="absolute top-4 right-4 text-gray-400 hover:text-gray-700 hover:cursor-pointer"
                        onClick={handleCancelAddCreateConfigDevice}
                        title="Close"
                        aria-label="Close modal"
                    >
                        <FaTimes className="text-lg" />
                    </button>

                    <h2 className="text-2xl font-bold text-center text-gray-800 mb-6 max-[1600px]:mb-2">
                        {!idConfigDeviceModel
                            ? "Add New Config Device"
                            : "Edit Config Device"}
                    </h2>

                    <div className="space-y-8">
                        <div className="grid sm:grid-cols-2 gap-6 ">
                            <SelectMuilti
                                id="regionCode"
                                isMulti={false}
                                label="Region Code"
                                options={mappingListOption()}
                                error={errors.regionCode}
                                valueProps={mappingListOption().find(
                                    (item) =>
                                        item.value ==
                                        formDataCreateConfigDevice.regionCode
                                )}
                                classNameProps="col-span-2"
                                placeholder="Select Region Code"
                                onChangeSelect={
                                    handleChoiceRegionCode as (
                                        values:
                                            | IOption
                                            | readonly IOption[]
                                            | null
                                    ) => void
                                }
                            />

                            {formFieldsConfigData.map((field) => (
                                <InputField
                                    id={field.id}
                                    label={field.label}
                                    icon={field.icon}
                                    type={field.type}
                                    placeholder={field.placeholder}
                                    classNameProps={field.classNameProps}
                                    key={field.id}
                                    onChangeInput={handleChangeInput}
                                    error={errors[field.id]}
                                    value={String(
                                        formDataCreateConfigDevice[
                                            field.id as keyof IFormDataCreateConfigDevice
                                        ]
                                    )}
                                ></InputField>
                            ))}
                        </div>

                        <div className="flex justify-end gap-3 pt-4 ">
                            <button
                                type="button"
                                className="hover:cursor-pointer px-4 py-2 rounded-lg border border-gray-300 text-sm text-gray-700 hover:bg-gray-100"
                                onClick={handleCancelAddCreateConfigDevice}
                            >
                                Cancel
                            </button>
                            <button
                                onClick={() =>
                                    handleAddConfigDevice(
                                        idConfigDeviceModel ? false : true
                                    )
                                }
                                className="hover:cursor-pointer px-5 py-2 rounded-lg bg-indigo-600 text-white text-sm font-medium transition hover:bg-indigo-700 disabled:bg-gray-300 disabled:cursor-not-allowed"
                            >
                                {idConfigDeviceModel
                                    ? "Edit Config Device"
                                    : "Add Config Device"}
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default ModelCreateConfigDevice;
