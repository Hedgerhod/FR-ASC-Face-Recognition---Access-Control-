import Select from "react-select";
import type { IOption } from "./SelectField";
import { MdAddHome } from "react-icons/md";
import type { ReactElement } from "react";
export interface ISelectMuiltProps {
    classNameProps?: string;
    options: IOption[];
    isAddData?: boolean;
    id?: string;
    label?: string;
    defaultOption?: string;
    valueProps?: IOption[] | IOption;
    placeholder?: string | ReactElement;
    isMulti?: boolean;
    error?: string;
    onClickShowAddData?: () => void;
    onChangeSelect: (values: IOption | readonly IOption[] | null) => void;
}
const SelectMuilti = ({
    id,
    label,
    options,
    valueProps,
    classNameProps,
    placeholder,
    isMulti = true,
    isAddData = false,
    error = "",
    onClickShowAddData,
    onChangeSelect,
}: ISelectMuiltProps) => {
    const handleChangeOption = (
        selectedOptions: IOption | readonly IOption[] | null
    ) => {
        onChangeSelect(selectedOptions);
    };

    return (
        <div className={classNameProps}>
            <label
                className={`block text-sm font-medium  mb-1
                   "text-gray-700"
                `}
                htmlFor={id}
            >
                {label}
            </label>
            <div className="flex gap-2">
                <Select
                    isMulti={isMulti}
                    name="controlPoint"
                    options={options}
                    value={valueProps ?? (isMulti ? [] : null)}
                    className={`basic-multi-select flex-3`}
                    classNamePrefix="select"
                    placeholder={placeholder}
                    onChange={handleChangeOption}
                />

                {isAddData && (
                    <button
                        className="hover:cursor-pointer px-5 py-2 rounded-lg
                    bg-cyan-600 text-white text-sm font-medium transition
                    hover:bg-indigo-700 disabled:bg-gray-300
                    disabled:cursor-not-allowed flex items-center gap-1"
                        onClick={(e) => {
                            e.preventDefault();
                            onClickShowAddData!();
                        }}
                    >
                        <MdAddHome />
                        Control Point
                    </button>
                )}
            </div>
            {error && <p className="mt-2 text-sm text-red-600">{error}</p>}
        </div>
    );
};

export default SelectMuilti;
