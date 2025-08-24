import type { ChangeEvent } from "react";

interface ISelectField {
    id: string;
    label: string;
    options: IOption[];
    defaultOption?: string;
    classNameProps?: string;
    placeholder?: string;
    valueProps: string;
    onChangeSelect: (e: ChangeEvent<HTMLSelectElement>) => void;
}
export interface IOption {
    value: string;
    label: string;
}

const SelectField = ({
    id,
    label,
    options,
    defaultOption,
    classNameProps,
    placeholder,
    valueProps,
    onChangeSelect,
}: ISelectField) => {
    return (
        <div className={classNameProps}>
            <label
                className="block text-sm font-medium text-gray-700 mb-1"
                htmlFor={id}
            >
                {label}
            </label>
            <select
                id={id}
                className="w-full border rounded-lg px-4 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 border-gray-400"
                name={id}
                value={valueProps}
                onChange={onChangeSelect}
                defaultValue={defaultOption}
            >
                {placeholder && <option disabled>{placeholder}</option>}
                {options &&
                    options.map((item: IOption, idx) => (
                        <option value={item.value} key={idx}>
                            {item.label}
                        </option>
                    ))}
            </select>
        </div>
    );
};

export default SelectField;
