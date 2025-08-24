import type { IFilterDataAccessLog } from "@/types/accessControl.type";
import type { ChangeEvent, KeyboardEventHandler } from "react";
import { FaSearch } from "react-icons/fa";
import { FiPrinter } from "react-icons/fi";

interface ISubHeaderTableProps {
  classNameProps?: string;
  titleSubHeader: string;
  subTitle?: string;
  placeholderSearch?: string;
  elementFilter: Partial<IFilterDataAccessLog>;
  onChangeFilter: (filter: Partial<IFilterDataAccessLog>) => void;
  handleFilter: () => void;
  customerPackageId: number;
  handleExport: (
    customerPackageId: number,
    filter: Partial<IFilterDataAccessLog>
  ) => void;
}

const SubHeaderTable = ({
  classNameProps,
  titleSubHeader,
  placeholderSearch,
  subTitle,
  elementFilter,
  onChangeFilter,
  handleFilter,
  customerPackageId,
  handleExport,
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

  const onExportClick = () => {
    handleExport(customerPackageId, elementFilter);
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
            name="personName"
            value={elementFilter?.personName ?? ""}
            onChange={handleSearchByName}
            onKeyDown={handleEnterSearchByName}
            className="block w-full pl-10 pr-4 py-2 border border-gray-200 rounded-lg bg-white shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 text-sm hover:border-blue-300 transition-colors"
          />
        </div>

        <button
          onClick={onExportClick}
          className="hover:cursor-pointer p-2 text-gray-500 hover:text-gray-700 hover:bg-gray-50 rounded-lg transition-all"
          title="export"
        >
          <FiPrinter className="text-lg" />
        </button>
      </div>
    </div>
  );
};

export default SubHeaderTable;
