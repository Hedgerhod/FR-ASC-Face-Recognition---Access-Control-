import InputField, { type IInputFormField } from "@/common/InputField";
import { formRegisterStep2 } from "@/data/auth.data";
import type { AppDispatch } from "@/store/store";
import type { IFormRegister } from "@/types/auth.type";
import type { IErrors } from "@/types/common.type";
import { useState, type ChangeEvent } from "react";
import { GoArrowLeft, GoArrowRight } from "react-icons/go";
import { useDispatch, useSelector } from "react-redux";
import * as yup from "yup";
import { handleRegisterThunk } from "../Auth.thunk";
import { toast } from "react-toastify";
import { useNavigate } from "react-router";
import { selectLoading } from "./Register.slice";
import Loading from "@/common/Loading";
import { resetRegisterSlice } from "./Register.slice";

interface IRegisterStep2Props {
    backStep: () => void;
    formRegister: IFormRegister;
    setFormRegister: React.Dispatch<React.SetStateAction<IFormRegister>>;
}
const RegisterStep2 = ({
    backStep,
    formRegister,
    setFormRegister,
}: IRegisterStep2Props) => {
    const [errors, setErrors] = useState<IErrors>({});
    const dispatch = useDispatch<AppDispatch>();
    const navigate = useNavigate();
    const isLoading = useSelector(selectLoading);

    const handleChangeInputFormField = (e: ChangeEvent<HTMLInputElement>) => {
        const { name, value } = e.target;
        setFormRegister((prev) => ({
            ...prev,
            [name]: value,
        }));
        setErrors((prev) => ({
            ...prev,
            [name]: "",
        }));
    };

    const validateSchema = yup.object({
        username: yup.string().required("UserName cannot be blank!"),
        companyName: yup.string().required("Company Name cannot be blank!"),
        password: yup.string().required("Password cannot be blank!"),
        confirmPassword: yup
            .string()
            .required("Confirm password cannot be blank!")
            .oneOf(
                [yup.ref("password")],
                "Confirm Password must match Password"
            ),
        representativeName: yup
            .string()
            .required("Representative Name cannot be blank!"),
        address: yup.string().required("Address cannot be blank!"),
        acceptTerms: yup
            .boolean()
            .oneOf([true], "You must accept the terms and conditions"),
    });

    const handleRegisterAccount = async () => {
        try {
            await validateSchema.validate(formRegister, {
                abortEarly: false,
            });

            const resultAction = await dispatch(
                handleRegisterThunk(formRegister)
            );
            if (handleRegisterThunk.fulfilled.match(resultAction)) {
                resultAction.payload.match({
                    ok: (data) => {
                        navigate("/login");
                        toast.success(data.message);
                        backStep();
                        dispatch(resetRegisterSlice());
                    },
                    err: (error) => {
                        console.log(error);
                        toast.error(error.general[0]);
                    },
                });
            }
        } catch (error: unknown) {
            const newErrors: Record<string, string> = {};
            if (error instanceof yup.ValidationError) {
                error.inner.forEach((err: yup.ValidationError) => {
                    newErrors[err.path!] = err.message;
                });
                setErrors(newErrors);
            }
        }
    };

    return (
        <div className="w-full max-w-2xl mx-auto p-6">
            {isLoading && <Loading backdropBlur={true}></Loading>}
            <div className="flex items-center justify-center gap-4 mb-6">
                <div className="flex items-center gap-2 opacity-50">
                    <div className="w-6 h-6 rounded-full bg-gray-200 text-gray-500 text-xs flex items-center justify-center">
                        1
                    </div>
                    <span className="text-sm font-medium text-gray-500 hidden sm:block">
                        Personal information
                    </span>
                </div>
                <div className="w-8 h-px bg-gray-300"></div>
                <div className="flex items-center gap-2">
                    <div className="w-6 h-6 rounded-full bg-black text-white text-xs flex items-center justify-center">
                        2
                    </div>
                    <span className="text-sm font-medium text-gray-800 hidden sm:block">
                        Account & Security
                    </span>
                </div>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                {formRegisterStep2.map((formField: IInputFormField) => {
                    return (
                        <InputField
                            classNameProps={formField.classNameProps}
                            id={formField.id}
                            label={formField.label}
                            key={formField.id}
                            placeholder={formField.placeholder}
                            type={formField.type}
                            icon={formField.icon}
                            onChangeInput={handleChangeInputFormField}
                            value={
                                formRegister[
                                    formField.id as keyof IFormRegister
                                ] || ""
                            }
                            error={errors[formField.id]}
                        ></InputField>
                    );
                })}

                <div className="col-span-1 sm:col-span-2 space-y-1">
                    <div className="flex justify-between gap-4">
                        <button
                            type="button"
                            onClick={backStep}
                            className="hover:cursor-pointer bg-gray-100 hover:bg-gray-200 text-gray-800 py-2 px-4 rounded-lg font-medium flex items-center gap-2"
                        >
                            <GoArrowLeft />
                            Back
                        </button>
                        <button
                            onClick={handleRegisterAccount}
                            className="hover:cursor-pointer bg-black text-white py-2 px-6 rounded-lg font-semibold hover:bg-gray-900 transition flex items-center gap-2"
                        >
                            Register <GoArrowRight />
                        </button>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default RegisterStep2;
