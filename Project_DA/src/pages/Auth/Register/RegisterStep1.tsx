import type { IInputFormField } from "@/common/InputField";
import InputField from "@/common/InputField";
import { formRegisterStep1 } from "@/data/auth.data";
import type { AppDispatch } from "@/store/store";
import type { IFormRegister } from "@/types/auth.type";
import { useState, type ChangeEvent } from "react";
import { GoArrowRight } from "react-icons/go";
import { useDispatch } from "react-redux";
import { setFormSlice } from "./Register.slice";
import * as yup from "yup";
import type { IErrors } from "@/types/common.type";

interface IRegisterStep1Props {
    nextStep: () => void;
    formRegister: IFormRegister;
    setFormRegister: React.Dispatch<React.SetStateAction<IFormRegister>>;
}

const RegisterStep1 = ({
    nextStep,
    formRegister,
    setFormRegister,
}: IRegisterStep1Props) => {
    const dispatch = useDispatch<AppDispatch>();
    const [error, setErrors] = useState<IErrors>({});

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

    const handleNextStep = async () => {
        setErrors({});
        try {
            await validateSchema.validate(formRegister, {
                abortEarly: false,
            });

            dispatch(setFormSlice(formRegister));
            nextStep();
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

    const validateSchema = yup.object({
        fullName: yup.string().required("FullName cannot be blank!"),
        email: yup.string().required("Email cannot be blank!"),
        phone: yup.string().required("Phone cannot be blank!"),
    });

    return (
        <div className="w-full max-w-md mx-auto p-6">
            <div className="flex items-center justify-center gap-4 mb-6">
                <div className="flex items-center gap-2">
                    <div className="w-6 h-6 rounded-full bg-black text-white text-xs flex items-center justify-center">
                        1
                    </div>
                    <span className="text-sm font-medium text-gray-800 max-[500px]:hidden">
                        Personal information
                    </span>
                </div>
                <div className="w-8 h-px bg-gray-300"></div>
                <div className="flex items-center gap-2 opacity-50">
                    <div className="w-6 h-6 rounded-full bg-gray-200 text-gray-500 text-xs flex items-center justify-center">
                        2
                    </div>
                    <span className="text-sm font-medium text-gray-500 max-[500px]:hidden">
                        Account & Security
                    </span>
                </div>
            </div>

            <div className="space-y-4">
                {formRegisterStep1.map((formField: IInputFormField) => {
                    return (
                        <InputField
                            id={formField.id}
                            label={formField.label}
                            classNameProps={formField.classNameProps}
                            icon={formField.icon}
                            key={formField.id}
                            placeholder={formField.placeholder}
                            type={formField.type}
                            onChangeInput={handleChangeInputFormField}
                            value={
                                formRegister[
                                    formField.id as keyof IFormRegister
                                ] || ""
                            }
                            error={error[formField.id]}
                        ></InputField>
                    );
                })}

                <button
                    onClick={handleNextStep}
                    className="w-full bg-black hover:bg-gray-800 text-white font-semibold py-2 rounded-lg transition flex justify-center items-center gap-2 mt-4 hover:cursor-pointer"
                >
                    Continue <GoArrowRight />
                </button>
            </div>
        </div>
    );
};

export default RegisterStep1;
