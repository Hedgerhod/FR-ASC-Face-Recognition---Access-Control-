import React, { useEffect, useState, useCallback } from "react";
import { useDispatch, useSelector } from "react-redux";
import { toast } from "react-toastify";
import { FaPlus, FaEye, FaEyeSlash, FaTags, FaChartBar } from "react-icons/fa";
import type { AppDispatch } from "@/store/store";
import type {
  DiscountCodeCreateDTO,
  DiscountCodeUpdateDTO,
  DiscountCodeResponseDTO,
} from "@/types/discount.type";
import Loading from "@/common/Loading";
import Pagination from "@/common/Pagination";
import DiscountTable from "@/components/Admin/DiscountTable";
import CreateDiscountModal from "@/components/Admin/CreateDiscountModal";
import EditDiscountModal from "@/components/Admin/EditDiscountModal";
import {
  handleGetDiscountCodesThunk,
  handleCreateDiscountCodeThunk,
  handleUpdateDiscountCodeThunk,
  handleDeleteDiscountCodeThunk,
  handleUpdateDiscountCodeStatusThunk,
} from "./DiscountManagement.thunk";
import {
  selectDiscountCodes,
  selectDiscountLoading,
  selectDiscountError,
  selectDiscountMessage,
  selectDiscountPagination,
  clearMessage,
  clearError,
} from "./DiscountManagement.slice";

const DiscountManagement: React.FC = () => {
  const dispatch = useDispatch<AppDispatch>();
  const discountCodes = useSelector(selectDiscountCodes);
  const isLoading = useSelector(selectDiscountLoading);
  const error = useSelector(selectDiscountError);
  const message = useSelector(selectDiscountMessage);
  const pagination = useSelector(selectDiscountPagination);

  const [currentPage, setCurrentPage] = useState(1);
  const [pageSize, setPageSize] = useState(10);
  const [isCreateModalOpen, setIsCreateModalOpen] = useState(false);
  const [isEditModalOpen, setIsEditModalOpen] = useState(false);
  const [editingDiscountCode, setEditingDiscountCode] =
    useState<DiscountCodeResponseDTO | null>(null);
  const [isInitialized, setIsInitialized] = useState(false);
  const [showList, setShowList] = useState(false);

  // Reset state when component unmounts
  useEffect(() => {
    return () => {
      setShowList(false);
    };
  }, []);

  // Memoize the fetch function to prevent unnecessary re-renders
  const fetchDiscountCodes = useCallback(() => {
    dispatch(
      handleGetDiscountCodesThunk({
        page: currentPage - 1,
        size: pageSize,
      })
    );
  }, [dispatch, currentPage, pageSize]);

  // Initial load
  useEffect(() => {
    if (!isInitialized) {
      fetchDiscountCodes();
      setIsInitialized(true);
    }
  }, [fetchDiscountCodes, isInitialized]);

  // Handle page/size changes only when showList is true
  useEffect(() => {
    if (showList) {
      fetchDiscountCodes();
    }
  }, [showList, currentPage, pageSize, fetchDiscountCodes]);

  // Handle messages
  useEffect(() => {
    if (message) {
      toast.success(message);
      dispatch(clearMessage());
    }
  }, [message, dispatch]);

  // Handle errors
  useEffect(() => {
    if (error) {
      toast.error(error);
      dispatch(clearError());
    }
  }, [error, dispatch]);

  const handleCreateDiscount = () => {
    setIsCreateModalOpen(true);
  };

  const handleCloseCreateModal = () => {
    setIsCreateModalOpen(false);
  };

  const handleSubmitCreateDiscount = async (
    discountData: DiscountCodeCreateDTO
  ) => {
    try {
      await dispatch(handleCreateDiscountCodeThunk(discountData)).unwrap();
      setIsCreateModalOpen(false);
      // Refresh the list after creating
      fetchDiscountCodes();
    } catch {
      // Error is already handled in slice
    }
  };

  const handleEditDiscount = (discountCode: DiscountCodeResponseDTO) => {
    setEditingDiscountCode(discountCode);
    setIsEditModalOpen(true);
  };

  const handleCloseEditModal = () => {
    setIsEditModalOpen(false);
    setEditingDiscountCode(null);
  };

  const handleSubmitEditDiscount = async (
    id: number,
    discountData: DiscountCodeUpdateDTO
  ) => {
    try {
      await dispatch(
        handleUpdateDiscountCodeThunk({ id, discountData })
      ).unwrap();
      setIsEditModalOpen(false);
      setEditingDiscountCode(null);
      // Refresh the list after updating
      fetchDiscountCodes();
    } catch {
      // Error is already handled in slice
    }
  };

  const handleDeleteDiscount = async (id: number) => {
    try {
      await dispatch(handleDeleteDiscountCodeThunk(id)).unwrap();
      // Refresh the list after deleting
      fetchDiscountCodes();
    } catch {
      // Error is already handled in slice
    }
  };

  const handleToggleStatus = async (id: number, active: boolean) => {
    try {
      await dispatch(
        handleUpdateDiscountCodeStatusThunk({ id, active })
      ).unwrap();
      // Refresh the list after updating
      fetchDiscountCodes();
    } catch {
      // Error is already handled in slice
    }
  };

  const handlePageSizeChange = (e: React.ChangeEvent<HTMLSelectElement>) => {
    setPageSize(Number(e.target.value));
    setCurrentPage(1); // Reset to first page when page size changes
  };

  if (isLoading && discountCodes.length === 0) {
    return <Loading />;
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-50 via-white to-indigo-50 p-6">
      <div className="max-w-7xl mx-auto">
        {/* Header Section */}
        <div className="mb-8">
          <div className="flex items-center space-x-4 mb-4">
            <div className="p-3 bg-gradient-to-r from-blue-500 to-indigo-600 rounded-xl shadow-lg">
              <FaTags className="w-8 h-8 text-white" />
            </div>
            <div>
              <h1 className="text-4xl font-bold text-gray-900">
                Discount Management
              </h1>
              <p className="text-gray-600 mt-2 text-lg">
                Create and manage discount codes for your customers
              </p>
            </div>
          </div>

          {/* Stats Cards */}
          <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
            <div className="bg-white rounded-xl shadow-sm p-6 border border-gray-100">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm font-medium text-gray-600">
                    Total Codes
                  </p>
                  <p className="text-2xl font-bold text-gray-900">
                    {pagination?.totalElements || 0}
                  </p>
                </div>
                <div className="p-3 bg-blue-100 rounded-lg">
                  <FaTags className="w-6 h-6 text-blue-600" />
                </div>
              </div>
            </div>

            <div className="bg-white rounded-xl shadow-sm p-6 border border-gray-100">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm font-medium text-gray-600">
                    Active Codes
                  </p>
                  <p className="text-2xl font-bold text-green-600">
                    {discountCodes.filter((code) => code.isActive).length}
                  </p>
                </div>
                <div className="p-3 bg-green-100 rounded-lg">
                  <FaChartBar className="w-6 h-6 text-green-600" />
                </div>
              </div>
            </div>

            <div className="bg-white rounded-xl shadow-sm p-6 border border-gray-100">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm font-medium text-gray-600">
                    Inactive Codes
                  </p>
                  <p className="text-2xl font-bold text-red-600">
                    {discountCodes.filter((code) => !code.isActive).length}
                  </p>
                </div>
                <div className="p-3 bg-red-100 rounded-lg">
                  <FaChartBar className="w-6 h-6 text-red-600" />
                </div>
              </div>
            </div>
          </div>
        </div>

        {/* Main Content */}
        <div className="bg-white rounded-2xl shadow-xl border border-gray-100 overflow-hidden">
          {/* Table Header */}
          <div className="bg-gradient-to-r from-gray-50 to-gray-100 px-8 py-6 border-b border-gray-200">
            <div className="flex flex-col md:flex-row justify-between items-start md:items-center space-y-4 md:space-y-0">
              <div>
                <h2 className="text-2xl font-semibold text-gray-900">
                  Discount Code List
                </h2>
                <p className="text-gray-600 mt-1">
                  Manage your discount codes and their settings
                </p>
              </div>
              <div className="flex items-center space-x-3">
                <button
                  onClick={handleCreateDiscount}
                  className="flex items-center space-x-2 px-6 py-3 bg-gradient-to-r from-blue-600 to-indigo-600 text-white rounded-xl hover:from-blue-700 hover:to-indigo-700 transition-all duration-200 shadow-lg hover:shadow-xl transform hover:-translate-y-0.5"
                >
                  <FaPlus className="w-4 h-4" />
                  <span className="font-medium">Create New</span>
                </button>
                {!showList ? (
                  <button
                    onClick={() => setShowList(true)}
                    className="flex items-center space-x-2 px-6 py-3 bg-gradient-to-r from-green-600 to-emerald-600 text-white rounded-xl hover:from-green-700 hover:to-emerald-700 transition-all duration-200 shadow-lg hover:shadow-xl transform hover:-translate-y-0.5"
                  >
                    <FaEye className="w-4 h-4" />
                    <span className="font-medium">View All</span>
                  </button>
                ) : (
                  <button
                    onClick={() => setShowList(false)}
                    className="flex items-center space-x-2 px-6 py-3 bg-gradient-to-r from-gray-600 to-gray-700 text-white rounded-xl hover:from-gray-700 hover:to-gray-800 transition-all duration-200 shadow-lg hover:shadow-xl transform hover:-translate-y-0.5"
                  >
                    <FaEyeSlash className="w-4 h-4" />
                    <span className="font-medium">Hide</span>
                  </button>
                )}
              </div>
            </div>
          </div>

          {/* Table Content */}
          <div className="p-8">
            <DiscountTable
              discountCodes={discountCodes}
              showList={showList}
              isLoading={isLoading}
              onViewAll={() => setShowList(true)}
              onHide={() => setShowList(false)}
              onToggleStatus={handleToggleStatus}
              onEdit={handleEditDiscount}
              onDelete={handleDeleteDiscount}
            />

            {/* Pagination */}
            {showList && pagination && pagination.totalPages > 1 && (
              <div className="mt-8 flex flex-col md:flex-row justify-between items-center space-y-4 md:space-y-0">
                <div className="flex items-center space-x-3">
                  <span className="text-sm font-medium text-gray-700">
                    Show:
                  </span>
                  <select
                    value={pageSize}
                    onChange={handlePageSizeChange}
                    className="px-4 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent bg-white shadow-sm"
                  >
                    {[5, 10, 20, 50, 100].map((size) => (
                      <option key={size} value={size}>
                        {size} per page
                      </option>
                    ))}
                  </select>
                </div>
                <Pagination
                  currentPage={currentPage}
                  totalPage={pagination.totalPages}
                  pageSize={pagination.size}
                  onPageClick={setCurrentPage}
                />
              </div>
            )}
          </div>
        </div>
      </div>

      {/* Modals */}
      <CreateDiscountModal
        isOpen={isCreateModalOpen}
        onClose={handleCloseCreateModal}
        onSubmit={handleSubmitCreateDiscount}
        loading={isLoading}
      />

      <EditDiscountModal
        isOpen={isEditModalOpen}
        onClose={handleCloseEditModal}
        onSubmit={handleSubmitEditDiscount}
        discountCode={editingDiscountCode}
        loading={isLoading}
      />
    </div>
  );
};

export default DiscountManagement;
