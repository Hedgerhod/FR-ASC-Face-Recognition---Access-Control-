import { formatDateValue } from "@/utils/utils";
import type { ChangeEvent, ReactElement } from "react";
import { FaExclamationCircle } from "react-icons/fa";

export interface IInputFormField {
    id: string;
    label: string;
    type?: string;
    placeholder?: string;
    icon?: ReactElement;
    classNameProps?: string;
    error?: string;
}

export interface IInputFormFieldProps extends IInputFormField {
    value: string;
    onChangeInput: (e: ChangeEvent<HTMLInputElement>) => void;
}

const InputField = ({
    id,
    label,
    icon,
    type = "text",
    placeholder,
    classNameProps,
    value,
    onChangeInput,
    error = "",
}: IInputFormFieldProps) => {
    const getInputValue = (): string => {
        if (type === "date") {
            return value
                ? formatDateValue(new Date(value))
                : formatDateValue(new Date());
        }
        return value ?? "";
    };

    return (
        <div className={`${classNameProps} relative`}>
            <label
                htmlFor={id}
                className={`block text-sm font-medium mb-1 ${
                    error ? "text-red-600" : "text-gray-700"
                }`}
            >
                {label}
            </label>

            <div className="relative">
                {icon && (
                    <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                        {icon}
                    </div>
                )}

                <input
                    id={id}
                    name={id}
                    type={type}
                    value={getInputValue()}
                    placeholder={placeholder}
                    onChange={onChangeInput}
                    className={`w-full border rounded-lg px-10 py-2 text-sm focus:outline-none focus:ring-2 ${
                        error
                            ? "border-red-500 focus:ring-red-500 text-red-900 placeholder-red-300"
                            : "border-gray-400 focus:ring-blue-400"
                    }`}
                />

                {error && (
                    <div className="absolute inset-y-0 right-0 pr-3 flex items-center pointer-events-none">
                        <FaExclamationCircle
                            className="h-5 w-5 text-red-500"
                            aria-hidden="true"
                        />
                    </div>
                )}
            </div>

            {error && (
                <p className="mt-1 text-sm text-red-600" id={`${id}-error`}>
                    {error}
                </p>
            )}
        </div>
    );
};

export default InputField;
