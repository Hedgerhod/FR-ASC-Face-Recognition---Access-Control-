import { memo } from "react";
import { FiRefreshCw, FiSliders } from "react-icons/fi";
import { RiShieldUserLine } from "react-icons/ri";

interface IHeaderSecurityGuardLogs {
  onShowFilter: () => void;
  reloadData: () => void;
  showFilter: boolean;
  isLoading?: boolean;
}

const HeaderSecurityGuardLogs = memo(
  ({
    reloadData,
    onShowFilter,
    showFilter,
    isLoading = false,
  }: IHeaderSecurityGuardLogs) => {
    return (
      <header className="bg-white border-b border-gray-100 px-6 py-4 flex items-center justify-between">
        <div className="flex items-center space-x-4">
          <RiShieldUserLine className="text-blue-600 text-2xl" />
          <h1 className="text-xl font-semibold text-gray-900">
            Security Guard Login Logs
          </h1>
        </div>

        <div className="flex items-center space-x-3">
          <button
            className="hover:cursor-pointer p-2 text-gray-500 hover:text-gray-700 hover:bg-gray-50 rounded-lg transition-all disabled:opacity-50"
            title="reload"
            onClick={reloadData}
            disabled={isLoading}
          >
            <FiRefreshCw
              className={`text-lg ${isLoading ? "animate-spin" : ""}`}
            />
          </button>
          <button
            className={`hover:cursor-pointer p-2 rounded-lg transition-all ${
              showFilter
                ? "text-blue-600 bg-blue-50"
                : "text-gray-500 hover:text-gray-700 hover:bg-gray-50"
            }`}
            onClick={onShowFilter}
            title="filter"
          >
            <FiSliders className="text-lg" />
          </button>
        </div>
      </header>
    );
  }
);

export default HeaderSecurityGuardLogs;
