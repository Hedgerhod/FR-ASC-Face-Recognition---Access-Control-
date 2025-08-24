import {
  memo,
  useState,
  type ChangeEvent,
  type KeyboardEventHandler,
} from "react";
import { FaFileImport, FaSearch, FaUserPlus } from "react-icons/fa";
import { HiUserGroup } from "react-icons/hi";

interface IToolBarProps {
  handleAdd?: () => void;
  handleGetAllDataUser: () => void;
  handleSearch?: (valueSearch: string) => void;
  handleImportData?: () => void;
  isViewAll: boolean;
  isAddData: boolean;
  isImportData?: boolean;
  isSearch?: boolean;
  title: string;
  textButtonAdd?: string;
  textButtonGetAllData?: string;
}
const ToolBar = memo(
  ({
    title,
    textButtonAdd,
    textButtonGetAllData,
    isAddData,
    isViewAll,
    isImportData = false,
    isSearch = true,
    handleGetAllDataUser,
    handleAdd,
    handleSearch,
    handleImportData,
  }: IToolBarProps) => {
    const [valueSearch, setValueSearch] = useState<string>("");
    const handleChangeSearch = (e: ChangeEvent<HTMLInputElement>) => {
      setValueSearch(e.target.value);
    };
    const handleFilter = () => {
      if (handleSearch) {
        handleSearch(valueSearch);
      }
    };
    const handleEnterSearch: KeyboardEventHandler<HTMLInputElement> = (e) => {
      if (e.key === "Enter" && handleSearch) {
        handleSearch(valueSearch);
      }
    };
    return (
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-6 font-[roboto]">
        <h2 className="text-2xl font-bold text-gray-800 flex items-center gap-2">
          <span className="w-1.5 h-6 bg-emerald-500 rounded-sm"></span>
          <span>{title}</span>
        </h2>

        <div className="flex flex-col sm:flex-row items-stretch sm:items-center gap-3 w-full sm:w-auto">
          {isSearch && (
            <div className="relative w-full max-w-[200px]">
              <input
                type="text"
                placeholder="Search"
                value={valueSearch}
                onChange={handleChangeSearch}
                onKeyDown={handleEnterSearch}
                className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-lg shadow-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
              />
              <FaSearch
                className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400 cursor-pointer"
                onClick={handleFilter}
              />
            </div>
          )}
          {isAddData && (
            <button
              type="button"
              onClick={handleAdd}
              className="hover:cursor-pointer flex items-center justify-center gap-2 px-4 py-2 text-white bg-blue-600 hover:bg-blue-800 rounded-lg font-medium shadow transition-colors duration-300 hover:shadow-md"
            >
              <FaUserPlus className="text-lg" />
              <span className="inline max-[1180px]:hidden">
                {textButtonAdd}
              </span>
            </button>
          )}
          {isImportData && (
            <button
              onClick={handleImportData}
              className="hover:cursor-pointer flex items-center justify-center gap-2 px-4 py-2 text-white bg-purple-600 hover:bg-purple-800 rounded-lg font-medium shadow transition-colors duration-300 hover:shadow-md"
            >
              <FaFileImport className="text-lg" />
              <span className="inline max-[1180px]:hidden">Import</span>
            </button>
          )}
          {isViewAll && (
            <button
              type="button"
              onClick={handleGetAllDataUser}
              className="hover:cursor-pointer flex items-center justify-center gap-2 px-4 py-2 text-white bg-teal-600 hover:bg-teal-800 rounded-lg font-medium shadow transition-colors duration-300 hover:shadow-md"
            >
              <HiUserGroup className="text-lg" />
              <span className="inline max-[1180px]:hidden">
                {textButtonGetAllData}
              </span>
            </button>
          )}
        </div>
      </div>
    );
  }
);

export default ToolBar;
