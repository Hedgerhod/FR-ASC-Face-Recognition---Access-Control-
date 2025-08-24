import type { ISecurityGuardLoginLogFilters } from "@/types/securityGuard.type";
import { motion } from "framer-motion";
import { FaFilter } from "react-icons/fa";

interface SecurityGuardLogsFilterProps {
  filters: ISecurityGuardLoginLogFilters;
  onFilterChange: (filters: Partial<ISecurityGuardLoginLogFilters>) => void;
  onApplyFilter: () => void;
  onResetFilter: () => void;
  isLoading?: boolean;
}

const SecurityGuardLogsFilter: React.FC<SecurityGuardLogsFilterProps> = ({
  filters,
  onFilterChange,
  onApplyFilter,
  onResetFilter,
  isLoading = false,
}) => {
  return (
    <motion.div
      initial={{ width: 0, opacity: 0 }}
      animate={{ width: "320px", opacity: 1 }}
      exit={{ width: 0, opacity: 0 }}
      transition={{ duration: 0.3 }}
      className="w-80 bg-white rounded-xl shadow-sm border border-gray-100 p-6 h-fit"
    >
      <div className="flex items-center gap-2 mb-4">
        <FaFilter className="w-4 h-4 text-indigo-600" />
        <h3 className="text-lg font-semibold text-gray-900">Filters</h3>
      </div>
      
      <div className="space-y-4">
        {/* Search */}
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-2">
            Search
          </label>
          <input
            type="text"
            placeholder="Search by guard name, email..."
            value={filters.search || ""}
            onChange={(e) => onFilterChange({ search: e.target.value })}
            className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-transparent text-sm"
          />
        </div>

        {/* Guard Person ID */}
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-2">
            Guard Person ID
          </label>
          <input
            type="number"
            placeholder="Enter guard person ID"
            value={filters.guardPersonId || ""}
            onChange={(e) => onFilterChange({ 
              guardPersonId: e.target.value ? +e.target.value : undefined 
            })}
            className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-transparent text-sm"
          />
        </div>

        {/* Control Point ID */}
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-2">
            Control Point ID
          </label>
          <input
            type="number"
            placeholder="Enter control point ID"
            value={filters.controlPointId || ""}
            onChange={(e) => onFilterChange({ 
              controlPointId: e.target.value ? +e.target.value : undefined 
            })}
            className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-transparent text-sm"
          />
        </div>

        {/* Login Action */}
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-2">
            Login Action
          </label>
          <select
            value={filters.loginAction || ""}
            onChange={(e) => onFilterChange({ loginAction: e.target.value || undefined })}
            className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-transparent text-sm"
          >
            <option value="">All Actions</option>
            <option value="LOGIN">Login</option>
            <option value="LOGOUT">Logout</option>
            <option value="AUTO_LOGIN">Auto Login</option>
            <option value="SESSION_EXPIRED">Session Expired</option>
            <option value="CONTROL_POINT_CHANGE">Control Point Change</option>
          </select>
        </div>

        {/* Login Status */}
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-2">
            Login Status
          </label>
          <select
            value={filters.loginStatus || ""}
            onChange={(e) => onFilterChange({ loginStatus: e.target.value || undefined })}
            className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-transparent text-sm"
          >
            <option value="">All Status</option>
            <option value="SUCCESS">Success</option>
            <option value="FAILED">Failed</option>
            <option value="PENDING">Pending</option>
            <option value="TIMEOUT">Timeout</option>
          </select>
        </div>

        {/* Date Range */}
        <div className="grid grid-cols-1 gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Start Date
            </label>
            <input
              type="date"
              value={filters.startDate || ""}
              onChange={(e) => onFilterChange({ startDate: e.target.value || undefined })}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-transparent text-sm"
            />
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              End Date
            </label>
            <input
              type="date"
              value={filters.endDate || ""}
              onChange={(e) => onFilterChange({ endDate: e.target.value || undefined })}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-transparent text-sm"
            />
          </div>
        </div>

        {/* Sort Options */}
        <div className="grid grid-cols-2 gap-2">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Sort By
            </label>
            <select
              value={filters.sortBy || "loginTime"}
              onChange={(e) => onFilterChange({ sortBy: e.target.value })}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-transparent text-sm"
            >
              <option value="loginTime">Login Time</option>
              <option value="guardName">Guard Name</option>
              <option value="loginAction">Action</option>
              <option value="loginStatus">Status</option>
              <option value="createdAt">Created At</option>
            </select>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Order
            </label>
            <select
              value={filters.sortDirection || "desc"}
              onChange={(e) => onFilterChange({ sortDirection: e.target.value as "asc" | "desc" })}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-transparent text-sm"
            >
              <option value="desc">Newest First</option>
              <option value="asc">Oldest First</option>
            </select>
          </div>
        </div>

        {/* Page Size */}
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-2">
            Items per page
          </label>
          <select
            value={filters.size || 10}
            onChange={(e) => onFilterChange({ size: +e.target.value, page: 0 })}
            className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-transparent text-sm"
          >
            <option value="5">5</option>
            <option value="10">10</option>
            <option value="20">20</option>
            <option value="50">50</option>
            <option value="100">100</option>
          </select>
        </div>

        {/* Action Buttons */}
        <div className="flex gap-2 pt-4 border-t border-gray-100">
          <button
            onClick={onApplyFilter}
            disabled={isLoading}
            className="flex-1 px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 transition-colors disabled:opacity-50 disabled:cursor-not-allowed text-sm font-medium"
          >
            {isLoading ? "Applying..." : "Apply Filters"}
          </button>
          <button
            onClick={onResetFilter}
            className="px-4 py-2 bg-gray-100 text-gray-700 rounded-lg hover:bg-gray-200 transition-colors text-sm font-medium"
          >
            Reset
          </button>
        </div>
      </div>
    </motion.div>
  );
};

export default SecurityGuardLogsFilter;
