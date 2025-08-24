import type { ISecurityGuardLoginLogFilters } from "@/types/securityGuard.type";
import { FaSearch } from "react-icons/fa";

interface SearchBarProps {
  filters: ISecurityGuardLoginLogFilters;
  onFilterChange: (filters: Partial<ISecurityGuardLoginLogFilters>) => void;
  onApplyFilter: () => void;
  isLoading?: boolean;
}

const SearchBar: React.FC<SearchBarProps> = ({
  filters,
  onFilterChange,
  onApplyFilter,
  isLoading = false,
}) => {
  const handleSearchSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    onApplyFilter();
  };

  const handleSearchChange = (value: string) => {
    onFilterChange({ search: value, page: 0 }); // Reset page when searching
  };

  return (
    <div className="bg-white rounded-xl shadow-sm border border-gray-100 p-4 mb-6">
      <form onSubmit={handleSearchSubmit} className="flex items-center gap-4">
        <div className="flex-1 relative">
          <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
            <FaSearch className="h-5 w-5 text-gray-400" />
          </div>
          <input
            type="text"
            placeholder="Search by guard name, email, control point..."
            value={filters.search || ""}
            onChange={(e) => handleSearchChange(e.target.value)}
            className="block w-full pl-10 pr-3 py-3 border border-gray-300 rounded-lg leading-5 bg-white placeholder-gray-500 focus:outline-none focus:placeholder-gray-400 focus:ring-2 focus:ring-indigo-500 focus:border-transparent text-sm"
          />
        </div>
        <button
          type="submit"
          disabled={isLoading}
          className="px-6 py-3 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 transition-colors disabled:opacity-50 disabled:cursor-not-allowed font-medium"
        >
          {isLoading ? "Searching..." : "Search"}
        </button>
      </form>
    </div>
  );
};

export default SearchBar;
