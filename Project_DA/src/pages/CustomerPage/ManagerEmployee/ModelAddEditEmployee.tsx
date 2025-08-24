import { default_avt } from "@/assets/images";
import AvatarUpload from "@/common/AvatarUpload";
import InputField from "@/common/InputField";
import SelectField, { type IOption } from "@/common/SelectField";
import {
    formFields,
    initDataDetailEmployee,
    startDate,
    roleOptions,
} from "@/data/employee.data";
import type { AppDispatch } from "@/store/store";
import { EActive, type IErrors, type IGetDataBe } from "@/types/common.type";
import type {
    IDataResponseAddNewEmployee,
    IEmployeeDetail,
    IModelValidateDetailEmployee,
    IUserProfileDTO,
} from "@/types/employee.type";
import { useEffect, useState, type ChangeEvent } from "react";
import { FaTimes } from "react-icons/fa";
import { useDispatch, useSelector } from "react-redux";
import * as yup from "yup";
import {
    createRegisteredPerson,
    handleGetAllRuleByControlPointIdThunk,
    handleGetRulesByPersonThunk,
    handleUpdateInformationEmployee,
} from "./EmployeeManagement.thunk";
import { toast } from "react-toastify";
import axios from "axios";
import {
    initializeEmployeeManagement,
    selectLoading,
    selectedDataRuleByPerson,
} from "./EmployeeManagement.slice";
import Loading from "@/common/Loading";
import SelectMuilti from "@/common/SelectMuilti";
import FormAddControlPoint from "@/components/customer/FormAddControlPoint";
import { selectListControlPointByCustomerPackageID } from "../ControlPoint/ControlPoint.slice";
import type {
    IBECreateControlPoint,
    IRuleGetFE,
} from "@/types/controlPoint.type";
import RuleControlPoint from "@/components/customer/RuleControlPoint";
import { handleGetGuardInfo } from "@/service/customer/employee.service";

interface IModelAddEditEmployeeProps {
    employee?: IModelValidateDetailEmployee;
    isUpdateEmployee?: boolean;
    customerPackageId: string;
    onClose: () => void;
}

export interface IControlPointRule {
    controlPointId: number;
    controlPointLabel: string;
    ruleIds: IRuleGetFE[];
    selectedRuleId: IOption[];
}

const ModelAddEditEmployee = ({
    onClose,
    employee,
    isUpdateEmployee = false,
    customerPackageId,
}: IModelAddEditEmployeeProps) => {
    const rulesData = useSelector(selectedDataRuleByPerson);
    const dispatch = useDispatch<AppDispatch>();
    const isLoading = useSelector(selectLoading);
    const [avatar, setAvatar] = useState<File | undefined>(undefined);
    const [avatarChanged, setAvatarChanged] = useState<boolean>(false);
    const [formModelEmployee, setFormModelEmployee] =
        useState<IModelValidateDetailEmployee>({
            ...initDataDetailEmployee,
            isActive: true,
            role: "EMPLOYEE",
        });
    const [showFormAddControlPoint, setShowFormAddControlPoint] =
        useState<boolean>(false);
    const [errors, setErrors] = useState<IErrors>({});
    const [controlPointRules, setControlPointRules] = useState<
        IControlPointRule[]
    >([]);
    const [loadingGuardInfo, setLoadingGuardInfo] = useState<boolean>(false);
    const [pickRulesError, setPickRulesError] = useState<string>("");

    const listControlPoint = useSelector(
        selectListControlPointByCustomerPackageID
    );

    const avatarPreview = avatar ? URL.createObjectURL(avatar) : default_avt;

    useEffect(() => {
        if (isUpdateEmployee) {
            dispatch(handleGetRulesByPersonThunk(employee?.idPerson!));
        }
        return () => {
            setAvatar(undefined);
            setErrors({});
            setPickRulesError("");
            setFormModelEmployee({
                ...initDataDetailEmployee,
            });
            setShowFormAddControlPoint(false);
            setControlPointRules([]);
        };
    }, []);

    // Function to fetch guard info when editing a SECURITY_GUARD
    const fetchGuardInfo = async (personId: number) => {
        if (!isUpdateEmployee) return;

        setLoadingGuardInfo(true);
        try {
            const result = await handleGetGuardInfo(personId);
            result.match({
                ok: (data: IGetDataBe<IUserProfileDTO>) => {
                    if (data.success && data.data && data.data.email) {
                        setFormModelEmployee((prev) => ({
                            ...prev,
                            email: data.data?.email,
                        }));
                    }
                },
                err: (error) => {
                    console.error("Failed to fetch guard info:", error);
                    // Không show toast error - chỉ log để debug
                },
            });
        } catch (error) {
            console.error("Error fetching guard info:", error);
            // Không show toast error - chỉ log để debug
        } finally {
            setLoadingGuardInfo(false);
        }
    };

    const handleGetRuleByControlPoint = async (
        controlPointId: number
    ): Promise<IRuleGetFE[] | undefined> => {
        try {
            const resultAction = await dispatch(
                handleGetAllRuleByControlPointIdThunk(controlPointId)
            );
            if (
                handleGetAllRuleByControlPointIdThunk.fulfilled.match(
                    resultAction
                )
            ) {
                let result: IRuleGetFE[] | undefined;
                resultAction.payload.match({
                    ok: (data) => {
                        result = data.data.map((rule) => {
                            return {
                                id: rule.id,
                                ruleType: rule.ruleType,
                                ruleDetails: rule.ruleDetails,
                            };
                        });
                    },
                    err: (error) => {
                        toast.error(error.serverMessage || error.general[0]);
                    },
                });
                if (result) return result;
            }
        } catch (error) {
            console.log(error);
        }
    };

    const handleChangeSelectControlPoint = async (values: IOption[]) => {
        const updateControlPointRule = await Promise.all(
            values.map(async (cp: IOption) => {
                const rulesForControlPoint = rulesData.find(
                    (item) => item.controlPointId == Number(cp.value)
                );

                const existing = controlPointRules.find(
                    (cpr: IControlPointRule) => cpr.controlPointId === +cp.value
                );
                if (existing) return existing;

                const ruleControl = await handleGetRuleByControlPoint(
                    +cp.value
                );

                return {
                    controlPointId: +cp.value,
                    controlPointLabel: cp.label,
                    ruleIds: ruleControl ?? [],
                    selectedRuleId: rulesForControlPoint
                        ? [
                              {
                                  value: String(rulesForControlPoint.id),
                                  label: rulesForControlPoint.ruleType,
                              },
                          ]
                        : [],
                };
            })
        );

        setControlPointRules(updateControlPointRule);

        setFormModelEmployee((prev) => ({
            ...prev,
            controlPointIds: updateControlPointRule.map(
                (value: IControlPointRule) => ({
                    controlPointId: +value.controlPointId,
                    controlPointName: value.controlPointLabel,
                    ruleIds: value.ruleIds.map((rule) => rule.id),
                })
            ),
        }));
    };
    const handleChoiceOptionRule = (
        controlPointId: number,
        value: IOption[]
    ) => {
        const update = controlPointRules.map((controlPoint) => {
            if (controlPointId === controlPoint.controlPointId) {
                return {
                    ...controlPoint,
                    selectedRuleId: value,
                };
            } else {
                return controlPoint;
            }
        });
        setControlPointRules(update);
        console.log("controlPointRules:", controlPointRules);
    };
    const handleShowFormAddControlPoint = () => {
        setShowFormAddControlPoint(true);
    };

    const handleCloseFormAddControlPoint = () => {
        setShowFormAddControlPoint(false);
    };

    useEffect(() => {
        if (employee) {
            setFormModelEmployee(employee);
            setAvatar(undefined);
            setAvatarChanged(false);
            if (employee.role === "SECURITY_GUARD") {
                fetchGuardInfo(employee.idPerson!);
            }
        } else {
            // Reset to default values for new employee
            setFormModelEmployee({
                ...initDataDetailEmployee,
                isActive: true, // Default to active
                role: "EMPLOYEE", // Default to EMPLOYEE
            });
        }
    }, [employee]);

    const listSelectControlPoint: IOption[] = listControlPoint.map(
        (controlPoint: IBECreateControlPoint) => {
            return {
                value: String(controlPoint.id),
                label: controlPoint.name,
            };
        }
    );
    const validationSchema = yup.object({
        fullName: yup.string().required("FullName cannot be blank!"),
        identifierCode: yup.string().required("Employee Code cannot be blank!"),
        phone: yup.string().required("Phone Number cannot be blank!"),
        email: yup.string().when("role", {
            is: "SECURITY_GUARD",
            then: (schema) =>
                schema
                    .email("Invalid email format")
                    .required("Email is required for Security Guards"),
            otherwise: (schema) => schema.optional(),
        }),
        faceImageFile: isUpdateEmployee
            ? yup.mixed().notRequired()
            : yup.mixed().required("Face image file is required!"),
    });

    const handleAddEmployee = async (event: ChangeEvent<HTMLFormElement>) => {
        event.preventDefault();
        setErrors({});
        setPickRulesError(""); // Clear previous pick rules error
        try {
            await validationSchema.validate(formModelEmployee, {
                abortEarly: false,
            });

            // Validate that at least one rule is selected for each control point
            const unselectedControlPoints = controlPointRules.filter(
                (controlPoint) => controlPoint.selectedRuleId.length === 0
            );

            if (unselectedControlPoints.length > 0) {
                const controlPointNames = unselectedControlPoints
                    .map((cp) => cp.controlPointLabel)
                    .join(", ");
                const errorMessage = `Please select at least one rule for: ${controlPointNames}`;
                setPickRulesError(errorMessage);
                toast.error(errorMessage);
                return;
            }

            if (!isUpdateEmployee) {
                const submitData = {
                    ...formModelEmployee,
                    customerPackageID: +customerPackageId,
                    isActive: true, // Always set to active for new employees
                    controlPointIds: controlPointRules.map(
                        (value: IControlPointRule) => ({
                            controlPointId: +value.controlPointId,
                            ruleIds: value.selectedRuleId.map(
                                (rule) => +rule.value
                            ),
                        })
                    ),
                };

                // Only include email if role is SECURITY_GUARD
                if (formModelEmployee.role !== "SECURITY_GUARD") {
                    delete submitData.email;
                }

                const resultAction = await dispatch(
                    createRegisteredPerson(submitData)
                );
                if (createRegisteredPerson.fulfilled.match(resultAction)) {
                    resultAction.payload.match({
                        ok: (data: IGetDataBe<IDataResponseAddNewEmployee>) => {
                            toast.success(data.message);
                            handleCloseModel();
                            dispatch(initializeEmployeeManagement());
                        },
                        err: (error) => {
                            toast.error(
                                error.serverMessage || error.general[0]
                            );
                        },
                    });
                }
            } else {
                const submitData = {
                    ...formModelEmployee,
                    customerPackageID: +customerPackageId,
                    controlPointIds: controlPointRules.map(
                        (value: IControlPointRule) => ({
                            controlPointId: +value.controlPointId,
                            ruleIds: value.selectedRuleId.map(
                                (rule) => +rule.value
                            ),
                        })
                    ),
                };

                const resultAction = await dispatch(
                    handleUpdateInformationEmployee({
                        person: submitData,
                    })
                );
                if (
                    handleUpdateInformationEmployee.fulfilled.match(
                        resultAction
                    )
                ) {
                    resultAction.payload.match({
                        ok: (data) => {
                            toast.success(data.message);
                            handleCloseModel();
                            dispatch(initializeEmployeeManagement());
                        },
                        err: (error) => {
                            toast.error(
                                error.generic[0] || error.serverMessage
                            );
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

    const handleFileChange = (file: File) => {
        setAvatar(file);
        setAvatarChanged(true);
        setFormModelEmployee((prev) => ({
            ...prev,
            faceImageFile: file,
        }));
        setErrors((prev) => ({
            ...prev,
            faceImageFile: "",
        }));
    };
    const handleChangeInput = (
        e: ChangeEvent<HTMLInputElement | HTMLSelectElement>
    ) => {
        const { name, value, type } = e.target;
        setFormModelEmployee((prev) => ({
            ...prev,
            ...(name === "isActive"
                ? { isActive: value === EActive.ACTIVE }
                : {
                      [name]:
                          type === "number"
                              ? Number(value)
                              : type === "date"
                              ? new Date(value)
                              : value,
                  }),
        }));
        setErrors((prev) => ({
            ...prev,
            [name]: "",
        }));
    };

    const handleCloseModel = () => {
        setAvatar(undefined);
        setErrors({});
        setPickRulesError("");
        setFormModelEmployee({
            ...initDataDetailEmployee,
            isActive: true,
            role: "EMPLOYEE",
        });
        setShowFormAddControlPoint(false);
        setControlPointRules([]);
        onClose();
    };

    return (
        <div className="fixed inset-0 z-50 bg-black/40 flex justify-center items-center px-8 font-[roboto]">
            {isLoading && <Loading backdropBlur={true}></Loading>}
            <div className="bg-white rounded-2xl w-full max-w-3xl relative shadow-2xl ring-2 ring-fuchsia-200 overflow-hidden">
                <div className="max-h-[94vh] overflow-y-auto px-6 pt-1 sm:px-8 sm:py-4">
                    <button
                        className="absolute top-4 right-4 text-gray-400 hover:text-gray-700 hover:cursor-pointer"
                        onClick={handleCloseModel}
                        title="Close"
                        aria-label="Close modal"
                    >
                        <FaTimes className="text-lg" />
                    </button>

                    <h2 className="text-2xl font-bold text-center text-gray-800 mb-6 max-[1600px]:mb-2">
                        {isUpdateEmployee
                            ? "Edit Information Employee"
                            : "Add New Employee"}
                    </h2>

                    <form className="space-y-6" onSubmit={handleAddEmployee}>
                        <AvatarUpload
                            onChangeAvatar={(e) => handleFileChange(e)}
                            id="faceImageFile"
                            value={avatar}
                            avatarURL={
                                avatarChanged || !formModelEmployee.faceImageUrl
                                    ? avatarPreview
                                    : formModelEmployee.faceImageUrl
                            }
                            error={errors.faceImageFile}
                        ></AvatarUpload>
                        <div className="grid sm:grid-cols-2 gap-6">
                            {formFields.map((field) => (
                                <InputField
                                    id={field.id}
                                    label={field.label}
                                    icon={field.icon}
                                    type={field.type}
                                    placeholder={field.placeholder}
                                    classNameProps={field.classNameProps}
                                    key={field.id}
                                    error={errors[field.id]}
                                    value={String(
                                        formModelEmployee[
                                            field.id as keyof IModelValidateDetailEmployee
                                        ] ?? ""
                                    )}
                                    onChangeInput={handleChangeInput}
                                ></InputField>
                            ))}

                            {/* Email field - show for SECURITY_GUARD role in both add and edit modes */}
                            {formModelEmployee.role === "SECURITY_GUARD" && (
                                <div className="col-span-full">
                                    {loadingGuardInfo && isUpdateEmployee ? (
                                        <div className="flex items-center space-x-2">
                                            <div className="animate-spin rounded-full h-4 w-4 border-b-2 border-indigo-600"></div>
                                            <span className="text-sm text-gray-500">
                                                Loading guard information...
                                            </span>
                                        </div>
                                    ) : (
                                        <InputField
                                            id="email"
                                            label="Email"
                                            type="email"
                                            placeholder="Enter email address"
                                            classNameProps="col-span-full"
                                            error={errors.email}
                                            value={String(
                                                formModelEmployee.email ?? ""
                                            )}
                                            onChangeInput={handleChangeInput}
                                        />
                                    )}
                                </div>
                            )}
                            <SelectMuilti
                                id="zone"
                                label="Control Point"
                                options={listSelectControlPoint}
                                classNameProps="col-span-2"
                                placeholder="Select Control Point"
                                isAddData={true}
                                onClickShowAddData={
                                    handleShowFormAddControlPoint
                                }
                                valueProps={formModelEmployee.controlPointIds?.map(
                                    (cp) => {
                                        return {
                                            value: String(cp.controlPointId),
                                            label: cp.controlPointName!,
                                        };
                                    }
                                )}
                                onChangeSelect={(selected) =>
                                    handleChangeSelectControlPoint(
                                        Array.isArray(selected)
                                            ? [...selected]
                                            : []
                                    )
                                }
                            />
                        </div>
                        <div className="grid grid-cols-1 md:grid-cols-2 gap-6 w-full">
                            {controlPointRules.map(
                                (item: IControlPointRule, index) => (
                                    <RuleControlPoint
                                        controlPointRule={item}
                                        handleSelectRule={
                                            handleChoiceOptionRule
                                        }
                                        key={index}
                                    ></RuleControlPoint>
                                )
                            )}
                        </div>

                        {/* Display Pick Rules validation error */}
                        {pickRulesError && (
                            <div className="mt-2 text-red-600 text-sm font-medium bg-red-50 border border-red-200 rounded-md p-3">
                                ⚠️ {pickRulesError}
                            </div>
                        )}

                        <div className="grid sm:grid-cols-2 gap-6 w-full">
                            {!isUpdateEmployee && (
                                <SelectField
                                    id="role"
                                    label="Role"
                                    valueProps={formModelEmployee.role}
                                    onChangeSelect={handleChangeInput}
                                    options={roleOptions}
                                    classNameProps="sm:col-span-1"
                                />
                            )}
                            <InputField
                                id={startDate.id}
                                label={startDate.label}
                                type={startDate.type}
                                classNameProps={startDate.classNameProps}
                                key={startDate.id}
                                value={String(
                                    formModelEmployee[
                                        startDate.id as keyof IModelValidateDetailEmployee
                                    ] ?? ""
                                )}
                                onChangeInput={handleChangeInput}
                            ></InputField>
                        </div>

                        <div>
                            {showFormAddControlPoint && (
                                <FormAddControlPoint
                                    packageCustomerId={customerPackageId}
                                    onCancel={handleCloseFormAddControlPoint}
                                ></FormAddControlPoint>
                            )}
                        </div>

                        <div className="flex justify-end gap-3 pt-4">
                            <button
                                type="submit"
                                className="hover:cursor-pointer px-5 py-2 rounded-lg bg-indigo-600 text-white text-sm font-medium transition hover:bg-indigo-700 disabled:bg-gray-300 disabled:cursor-not-allowed"
                            >
                                {isUpdateEmployee ? "Update" : "Add"} Account
                            </button>
                            <button
                                type="button"
                                className="hover:cursor-pointer px-4 py-2 rounded-lg border border-gray-300 text-sm text-gray-700 hover:bg-gray-100"
                                onClick={handleCloseModel}
                            >
                                Cancel
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    );
};

export default ModelAddEditEmployee;
