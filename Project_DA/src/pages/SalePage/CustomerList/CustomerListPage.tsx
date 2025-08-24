import React, { useEffect, useState, useRef, useCallback } from "react";
import { useDispatch } from "react-redux";
import { FaEye, FaEyeSlash, FaSearch } from "react-icons/fa";
import { handleGetUserListThunk } from "@/pages/AdminPage/Admin.thunk";
import type { AppDispatch } from "@/store/store";
import type { IUser } from "@/types/admin.type";
import Pagination from "@/common/Pagination";
import CustomerTable from "@/components/Sale/CustomerTable";

const CustomerListPage: React.FC = () => {
  const dispatch = useDispatch<AppDispatch>();

  // Local state for customer management
  const [customers, setCustomers] = useState<IUser[]>([]);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [pagination, setPagination] = useState<{
    pageNo: number;
    pageSize: number;
    totalElements: number;
    totalPages: number;
  } | null>(null);

  const [currentPage, setCurrentPage] = useState(1);
  const [pageSize, setPageSize] = useState(10);
  const [showList, setShowList] = useState(false);
  const [search, setSearch] = useState("");
  const [statusFilter, setStatusFilter] = useState(""); // "" | "true" | "false"

  const searchTimeout = useRef<NodeJS.Timeout | null>(null);

  const handleSearchChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    setSearch(e.target.value);
    setCurrentPage(1);
  };

  const handleStatusFilterChange = (
    e: React.ChangeEvent<HTMLSelectElement>
  ) => {
    setStatusFilter(e.target.value);
    setCurrentPage(1);
  };

  const handlePageSizeChange = (e: React.ChangeEvent<HTMLSelectElement>) => {
    setPageSize(parseInt(e.target.value));
    setCurrentPage(1);
  };

  const fetchCustomers = useCallback(async () => {
    setIsLoading(true);
    setError(null);

    try {
      const params = {
        page: currentPage - 1, // API uses 0-based pagination
        size: pageSize,
        roleName: "customer", // Changed from ROLE_CUSTOMER to customer
        ...(search && { search: search.trim() }),
        ...(statusFilter && { isActive: statusFilter === "true" }),
      };

      const result = await dispatch(handleGetUserListThunk(params)).unwrap();

      if (result.ok) {
        setCustomers(result.ok.content);
        setPagination({
          pageNo: result.ok.pageNo,
          pageSize: result.ok.pageSize,
          totalElements: result.ok.totalElements,
          totalPages: result.ok.totalPages,
        });
      } else {
        setError(result.err?.general?.[0] || "Failed to fetch customers");
      }
    } catch (error) {
      setError("Failed to fetch customers");
      console.error("Error fetching customers:", error);
    } finally {
      setIsLoading(false);
    }
  }, [dispatch, currentPage, pageSize, search, statusFilter]);

  // Debounced search and fetch - only when showList is true
  useEffect(() => {
    if (!showList) return; // Don't fetch if list is not shown

    if (searchTimeout.current) {
      clearTimeout(searchTimeout.current);
    }

    searchTimeout.current = setTimeout(() => {
      fetchCustomers();
    }, 300);

    return () => {
      if (searchTimeout.current) {
        clearTimeout(searchTimeout.current);
      }
    };
  }, [
    currentPage,
    pageSize,
    search,
    statusFilter,
    showList,
    dispatch,
    fetchCustomers,
  ]);

  const totalCustomers = pagination?.totalElements || 0;
  const activeCustomers = customers.filter(
    (customer) => customer.isActive
  ).length;
  const inactiveCustomers = customers.filter(
    (customer) => !customer.isActive
  ).length;

  // Check if data has been loaded
  const hasLoadedData = showList && customers.length > 0;

  return (
    <div className="container mx-auto px-6 py-8">
      <div className="mb-8">
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-3xl font-bold text-gray-900 mb-2">
              Customer Management
            </h1>
            <p className="text-gray-600">
              Manage and view customer information
            </p>
          </div>

          <div className="flex items-center gap-4">
            <button
              onClick={() => setShowList(!showList)}
              className={`flex items-center gap-2 px-6 py-3 rounded-xl transition-all duration-300 font-medium ${
                showList
                  ? "bg-gray-600 hover:bg-gray-700 text-white shadow-lg"
                  : "bg-green-600 hover:bg-green-700 text-white shadow-lg"
              }`}
            >
              {showList ? (
                <FaEyeSlash className="w-5 h-5" />
              ) : (
                <FaEye className="w-5 h-5" />
              )}
              {showList ? "Hide List" : "View All"}
            </button>
          </div>
        </div>
      </div>

      <div className="bg-white shadow-xl rounded-lg">
        <div className="px-6 py-4 border-b border-gray-200">
          <h2 className="text-xl font-semibold text-gray-800">Customer List</h2>
        </div>

        <div className="p-6">
          {showList && (
            <>
              {/* Filters */}
              <div className="mb-6 flex flex-col sm:flex-row gap-4">
                <div className="flex-1">
                  <div className="relative">
                    <FaSearch className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400" />
                    <input
                      type="text"
                      placeholder="Search customers..."
                      value={search}
                      onChange={handleSearchChange}
                      className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                    />
                  </div>
                </div>

                <div className="sm:w-48">
                  <select
                    value={statusFilter}
                    onChange={handleStatusFilterChange}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  >
                    <option value="">All Status</option>
                    <option value="true">Active</option>
                    <option value="false">Inactive</option>
                  </select>
                </div>
              </div>

              {error && (
                <div className="mb-4 p-4 bg-red-100 border border-red-400 text-red-700 rounded-lg">
                  {error}
                </div>
              )}
            </>
          )}

          <div className="overflow-x-auto">
            {showList ? (
              <CustomerTable
                customers={customers}
                showList={showList}
                isLoading={isLoading}
                pagination={pagination}
              />
            ) : (
              <div className="text-center py-20">
                <div className="inline-flex items-center justify-center w-24 h-24 bg-blue-100 rounded-full mb-6">
                  <svg
                    className="w-12 h-12 text-blue-500"
                    fill="none"
                    stroke="currentColor"
                    viewBox="0 0 24 24"
                  >
                    <path
                      strokeLinecap="round"
                      strokeLinejoin="round"
                      strokeWidth={1.5}
                      d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z"
                    />
                  </svg>
                </div>
                <h3 className="text-2xl font-bold text-gray-900 mb-3">
                  👥 Customer Management
                </h3>
                <p className="text-gray-600 mb-8 max-w-md mx-auto text-lg">
                  Click "Show List" to view and manage all your customers. You
                  can search, filter, and view detailed information about each
                  customer.
                </p>
              </div>
            )}
          </div>

          {showList && pagination && pagination.totalPages > 1 && (
            <div className="mt-6 flex justify-between items-center">
              <div className="flex items-center gap-2">
                <span className="text-sm text-gray-600">Show:</span>
                <select
                  value={pageSize}
                  onChange={handlePageSizeChange}
                  className="px-2 py-1 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                >
                  {[5, 10, 15, 30, 50].map((size) => (
                    <option key={size} value={size}>
                      {size}
                    </option>
                  ))}
                </select>
                <span className="text-sm text-gray-600">
                  Showing {pagination.pageNo * pagination.pageSize + 1} to{" "}
                  {Math.min(
                    (pagination.pageNo + 1) * pagination.pageSize,
                    pagination.totalElements
                  )}{" "}
                  of {pagination.totalElements} customers
                </span>
              </div>
              <Pagination
                currentPage={currentPage}
                totalPage={pagination.totalPages}
                pageSize={pagination.pageSize}
                onPageClick={setCurrentPage}
              />
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default CustomerListPage;
