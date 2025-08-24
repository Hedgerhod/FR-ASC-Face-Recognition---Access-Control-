import type { ISecurityGuardLoginLogFilters } from "@/types/securityGuard.type";
import { FaSortAmountDown, FaSortAmountUp } from "react-icons/fa";

interface SortOptionsProps {
  filters: ISecurityGuardLoginLogFilters;
  onFilterChange: (filters: Partial<ISecurityGuardLoginLogFilters>) => void;
  onApplyFilter: () => void;
  totalElements: number;
  isLoading?: boolean;
}

const SortOptions: React.FC<SortOptionsProps> = ({
  filters,
  onFilterChange,
  onApplyFilter,
  totalElements,
  isLoading = false,
}) => {
  const handleSortChange = (field: string, value: string) => {
    const newFilters = { [field]: value, page: 0 }; // Reset page when sorting changes
    onFilterChange(newFilters);
    // Auto-apply filter when sort changes
    setTimeout(() => onApplyFilter(), 100);
  };

  return (
    <div className="bg-white rounded-xl shadow-sm border border-gray-100 p-4 mb-6">
      <div className="flex items-center justify-between flex-wrap gap-4">
        <div className="flex items-center gap-2 text-sm text-gray-600">
          <span className="font-medium">Total: {totalElements} records</span>
        </div>
        
        <div className="flex items-center gap-4 flex-wrap">
          {/* Items per page */}
          <div className="flex items-center gap-2">
            <label className="text-sm font-medium text-gray-700">Show:</label>
            <select
              value={filters.size || 10}
              onChange={(e) => handleSortChange("size", e.target.value)}
              disabled={isLoading}
              className="px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-transparent text-sm disabled:opacity-50"
            >
              <option value="5">5</option>
              <option value="10">10</option>
              <option value="20">20</option>
              <option value="50">50</option>
              <option value="100">100</option>
            </select>
          </div>

          {/* Sort by */}
          <div className="flex items-center gap-2">
            <label className="text-sm font-medium text-gray-700">Sort by:</label>
            <select
              value={filters.sortBy || "loginTime"}
              onChange={(e) => handleSortChange("sortBy", e.target.value)}
              disabled={isLoading}
              className="px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-transparent text-sm disabled:opacity-50"
            >
              <option value="loginTime">Login Time</option>
              <option value="guardName">Guard Name</option>
              <option value="loginAction">Action</option>
              <option value="loginStatus">Status</option>
              <option value="createdAt">Created At</option>
            </select>
          </div>

          {/* Sort direction */}
          <div className="flex items-center gap-2">
            <button
              onClick={() => handleSortChange("sortDirection", filters.sortDirection === "asc" ? "desc" : "asc")}
              disabled={isLoading}
              className="flex items-center gap-2 px-3 py-2 border border-gray-300 rounded-lg hover:bg-gray-50 transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
              title={filters.sortDirection === "asc" ? "Switch to newest first" : "Switch to oldest first"}
            >
              {filters.sortDirection === "asc" ? (
                <>
                  <FaSortAmountUp className="w-4 h-4 text-gray-600" />
                  <span className="text-sm font-medium text-gray-700">Oldest</span>
                </>
              ) : (
                <>
                  <FaSortAmountDown className="w-4 h-4 text-gray-600" />
                  <span className="text-sm font-medium text-gray-700">Newest</span>
                </>
              )}
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};

export default SortOptions;
