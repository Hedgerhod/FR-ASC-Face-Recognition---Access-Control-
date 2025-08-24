import type { ISecurityGuardLoginLogFilters } from "@/types/securityGuard.type";
import type { ChangeEvent, KeyboardEventHandler } from "react";
import { FaSearch, FaSortAmountDown, FaSortAmountUp } from "react-icons/fa";

interface ISubHeaderTableProps {
    classNameProps?: string;
    titleSubHeader: string;
    subTitle?: string;
    placeholderSearch?: string;
    elementFilter: Partial<ISecurityGuardLoginLogFilters>;
    onChangeFilter: (filter: Partial<ISecurityGuardLoginLogFilters>) => void;
    handleFilter: () => void;
    onSortToggle?: () => void;
    sortDirection?: string;
}

const SubHeaderTable = ({
    classNameProps,
    titleSubHeader,
    placeholderSearch,
    subTitle,
    elementFilter,
    onChangeFilter,
    handleFilter,
    onSortToggle,
    sortDirection = "desc",
}: ISubHeaderTableProps) => {
    const handleSearchByName = (e: ChangeEvent<HTMLInputElement>) => {
        const { name, value } = e.target;
        onChangeFilter({
            ...elementFilter,
            [name]: value,
        });
    };

    const handleEnterSearchByName: KeyboardEventHandler<HTMLInputElement> = (
        e
    ) => {
        if (e.key === "Enter") {
            handleFilter();
        }
    };

    const handleSortClick = () => {
        if (onSortToggle) {
            onSortToggle();
        }
    };

    return (
        <div className={`${classNameProps}`}>
            <div className="flex items-center space-x-4">
                <h2 className="text-lg font-semibold text-gray-900">
                    {titleSubHeader}
                </h2>
                <span className="text-sm text-gray-500">{subTitle}</span>
            </div>

            <div className="flex items-center space-x-3">
                <div className="relative">
                    <div
                        className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none"
                        onClick={handleFilter}
                    >
                        <FaSearch className="text-gray-400" />
                    </div>
                    <input
                        type="text"
                        placeholder={placeholderSearch}
                        name="search"
                        value={elementFilter?.search ?? ""}
                        onChange={handleSearchByName}
                        onKeyDown={handleEnterSearchByName}
                        className="block w-full pl-10 pr-4 py-2 border border-gray-200 rounded-lg bg-white shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 text-sm hover:border-blue-300 transition-colors"
                    />
                </div>

                {/* Sort Toggle Button */}
                {onSortToggle && (
                    <button
                        className="flex items-center gap-2 px-3 py-2 text-gray-600 hover:text-gray-800 hover:bg-gray-50 rounded-lg transition-all border border-gray-200"
                        title={`Sort by Login Time: ${sortDirection === "desc" ? "Newest First" : "Oldest First"}`}
                        onClick={handleSortClick}
                    >
                        {sortDirection === "desc" ? (
                            <FaSortAmountDown className="text-sm" />
                        ) : (
                            <FaSortAmountUp className="text-sm" />
                        )}
                        <span className="text-sm font-medium">
                            {sortDirection === "desc" ? "Newest" : "Oldest"}
                        </span>
                    </button>
                )}
            </div>
        </div>
    );
};

export default SubHeaderTable;
