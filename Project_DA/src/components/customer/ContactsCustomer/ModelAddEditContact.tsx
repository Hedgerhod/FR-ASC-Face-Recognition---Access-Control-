import InputField from "@/common/InputField";
import Loading from "@/common/Loading";
import { formFieldsAddEditContact } from "@/data/auth.data";
import { selectLoading } from "@/pages/Auth/Auth.slice";
import {
    handleAddContactThunk,
    handleGetDataProfileThunk,
    handleUpdateContactThunk,
} from "@/pages/Auth/Auth.thunk";
import type { AppDispatch } from "@/store/store";
import {
    InitDataModelContact,
    type ICustomerContacts,
    type IModelContact,
} from "@/types/auth.type";
import type { IErrors } from "@/types/common.type";
import { useEffect, useState, type ChangeEvent } from "react";
import { FaTimes } from "react-icons/fa";
import { useDispatch, useSelector } from "react-redux";
import { toast } from "react-toastify";
import * as yup from "yup";

interface IModelAddEditContactProps {
    onHide: () => void;
    dataContact?: ICustomerContacts | null;
}
const ModelAddEditContact = ({
    onHide,
    dataContact,
}: IModelAddEditContactProps) => {
    const [formData, setFormData] =
        useState<IModelContact>(InitDataModelContact);
    const [errors, setErrors] = useState<IErrors>({});
    const loading = useSelector(selectLoading);
    const dispatch = useDispatch<AppDispatch>();

    const validateSchema = yup.object({
        contactEmail: yup
            .string()
            .required("Contact Email cannot be blank!")
            .email("Invalid email format!"),

        contactPhone: yup
            .string()
            .required("Contact Phone cannot be blank!")
            .matches(
                /^[0-9]{9,11}$/,
                "Phone number must be 9–11 digits and contain only numbers!"
            ),
    });

    useEffect(() => {
        if (dataContact) {
            setFormData((prev) => ({
                ...prev,
                contactEmail: dataContact.contactEmail,
                contactPhone: dataContact.contactPhone,
            }));
        }
        return () => {
            setFormData(InitDataModelContact);
        };
    }, []);
    const handleChangeInput = (e: ChangeEvent<HTMLInputElement>) => {
        const { name, value } = e.target;
        setFormData((prev) => ({
            ...prev,
            [name]: value,
        }));
        setErrors((prev) => ({
            ...prev,
            [name]: "",
        }));
    };

    const handleAddEditContact = async () => {
        setErrors({});
        try {
            await validateSchema.validate(formData, {
                abortEarly: false,
            });
            const resultAction = await dispatch(
                handleAddContactThunk(formData)
            );
            if (handleAddContactThunk.fulfilled.match(resultAction)) {
                resultAction.payload.match({
                    ok: async (val) => {
                        await dispatch(handleGetDataProfileThunk());
                        handleCancelModel();
                        toast.success(val.message);
                    },
                    err: async (error) => {
                        handleCancelModel();
                        toast.error(error.message);
                    },
                });
            }
        } catch (error: unknown) {
            const listErrors: Record<string, string> = {};
            if (error instanceof yup.ValidationError) {
                error.inner.forEach((err: yup.ValidationError) => {
                    listErrors[err.path!] = err.message;
                });
                setErrors(listErrors);
            }
        }
    };

    const handleEditContact = async () => {
        setErrors({});
        try {
            await validateSchema.validate(formData, {
                abortEarly: false,
            });
            const resultAction = await dispatch(
                handleUpdateContactThunk(formData)
            );
            if (handleUpdateContactThunk.fulfilled.match(resultAction)) {
                resultAction.payload.match({
                    ok: async (val) => {
                        await dispatch(handleGetDataProfileThunk());
                        handleCancelModel();
                        toast.success(val.message);
                    },
                    err: async (error) => {
                        handleCancelModel();
                        toast.error(error.message);
                    },
                });
            }
        } catch (error: unknown) {
            const listErrors: Record<string, string> = {};
            if (error instanceof yup.ValidationError) {
                error.inner.forEach((err: yup.ValidationError) => {
                    listErrors[err.path!] = err.message;
                });
                setErrors(listErrors);
            }
        }
    };

    const handleCancelModel = () => {
        setErrors({});
        setFormData(InitDataModelContact);
        onHide();
    };
    return (
        <div className="fixed inset-0 z-[999] bg-black/40 flex justify-center items-center px-8 font-[roboto]">
            {loading && <Loading backdropBlur={true}></Loading>}
            <div className="bg-white rounded-2xl w-full max-w-md relative shadow-2xl ring-2 ring-fuchsia-200 overflow-hidden">
                <div className="max-h-[94vh] overflow-y-auto px-6 pt-1 sm:px-8 sm:py-4">
                    <button
                        className="absolute top-4 right-4 text-gray-400 hover:text-gray-700 hover:cursor-pointer"
                        onClick={handleCancelModel}
                        title="Close"
                        aria-label="Close modal"
                    >
                        <FaTimes className="text-lg" />
                    </button>

                    <h2 className="text-2xl font-bold text-center text-gray-800 mb-6 max-[1600px]:mb-4">
                        {dataContact ? "Update Contact" : "Add New Contact"}
                    </h2>
                    <form className="space-y-6">
                        <div className="grid grid-cols-1 gap-7">
                            {formFieldsAddEditContact.map((field) => (
                                <InputField
                                    key={field.id}
                                    id={field.id}
                                    label={field.label}
                                    icon={field.icon}
                                    type={field.type}
                                    placeholder={field.placeholder}
                                    error={errors[field.id]}
                                    onChangeInput={handleChangeInput}
                                    value={String(
                                        formData[
                                            field.id as keyof IModelContact
                                        ]
                                    )}
                                />
                            ))}
                        </div>
                        <div className="flex justify-end gap-3 pt-4">
                            <button
                                type="submit"
                                onClick={(e) => {
                                    e.preventDefault();
                                    if (dataContact) {
                                        handleEditContact();
                                    } else {
                                        handleAddEditContact();
                                    }
                                }}
                                className="hover:cursor-pointer px-5 py-2 rounded-lg bg-indigo-600 text-white text-sm font-medium transition hover:bg-indigo-700 disabled:bg-gray-300 disabled:cursor-not-allowed"
                            >
                                {dataContact ? "Update" : "Add"}
                            </button>
                            <button
                                type="button"
                                className="hover:cursor-pointer px-4 py-2 rounded-lg border border-gray-300 text-sm text-gray-700 hover:bg-gray-100"
                                onClick={handleCancelModel}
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

export default ModelAddEditContact;
