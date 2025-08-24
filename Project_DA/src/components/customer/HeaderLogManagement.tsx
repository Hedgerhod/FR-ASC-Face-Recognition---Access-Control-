import { memo } from "react";
import { FiRefreshCw, FiSliders } from "react-icons/fi";
import { RiShieldUserLine } from "react-icons/ri";

interface IHeaderLogManagement {
  onShowFilter: () => void;
  reloadData: () => void;
}
const HeaderLogManagement = memo(
  ({ reloadData, onShowFilter }: IHeaderLogManagement) => {
    return (
      <header className="bg-white border-b border-gray-100 px-6 py-4 flex items-center justify-between">
        <div className="flex items-center space-x-4">
          <RiShieldUserLine className="text-blue-600 text-2xl" />
          <h1 className="text-xl font-semibold text-gray-900">
            Access Control
          </h1>
        </div>

        <div className="flex items-center space-x-3">
          <button
            className="hover:cursor-pointer p-2 text-gray-500 hover:text-gray-700 hover:bg-gray-50 rounded-lg transition-all"
            title="reload"
            onClick={reloadData}
          >
            <FiRefreshCw className="text-lg" />
          </button>
          <button
            className="hover:cursor-pointer p-2 text-gray-500 hover:text-gray-700 hover:bg-gray-50 rounded-lg transition-all"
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

export default HeaderLogManagement;
