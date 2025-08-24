import CreateEditPackageModal from "@/components/Sale/CreateEditPackageModal";
import EditPackageModal from "@/components/Sale/EditPackageModal";
import PackageTable from "@/components/Sale/PackageTable";
import type { AppDispatch } from "@/store/store";
import React, { useCallback, useEffect, useState } from "react";
import { FaPlus, FaEye, FaEyeSlash } from "react-icons/fa";
import { useDispatch, useSelector } from "react-redux";
import { toast } from "react-toastify";
import {
  selectListPackage,
  selectListPackagePurchased,
  selectLoading,
  selectMessage,
  selectError,
  clearMessage,
  clearError,
} from "./PackageManagement.slice";
import {
  activatePackageThunk,
  createPackageWithType,
  deactivatePackageThunk,
  fetchAllPackageThunk,
  handleGetAllPurchasedPackageServiceThunk,
  updatePackageTypeThunk,
} from "./PackageManagement.thunk";
import type { IGroupedPackage } from "@/types/common.type";
import type { IDataChildrenBERegisterPackage } from "@/types/servicePacket";

const PackageManagement: React.FC = () => {
  const dispatch = useDispatch<AppDispatch>();
  const listPackagePurchased = useSelector(selectListPackagePurchased);
  const listPackage = useSelector(selectListPackage);
  const isLoading = useSelector(selectLoading);
  const message = useSelector(selectMessage);
  const error = useSelector(selectError);

  const [isCreateModalOpen, setIsCreateModalOpen] = useState(false);
  const [isEditModalOpen, setIsEditModalOpen] = useState(false);
  const [editingPackage, setEditingPackage] = useState<IGroupedPackage | null>(
    null
  );
  const [showList, setShowList] = useState(false);
  const [currentPage, setCurrentPage] = useState(1);
  const [pageSize, setPageSize] = useState(10);

  // Fetch data
  const fetchData = useCallback(() => {
    dispatch(handleGetAllPurchasedPackageServiceThunk());
  }, [dispatch]);

  const fetchAllPackages = useCallback(() => {
    dispatch(fetchAllPackageThunk({ page: currentPage - 1, size: pageSize }));
  }, [dispatch, currentPage, pageSize]);

  // Fetch data only when showList changes or when needed
  useEffect(() => {
    if (showList) {
      fetchAllPackages();
    } else {
      fetchData();
    }
  }, [showList, fetchAllPackages, fetchData]);

  // Reset page when switching views
  useEffect(() => {
    setCurrentPage(1);
  }, [showList]);

  useEffect(() => {
    if (message) {
      toast.success(message);
      dispatch(clearMessage());
    }
  }, [message, dispatch]);

  useEffect(() => {
    error.match({
      some: (err) => {
        const errorMessage = err.general?.[0] || "An error occurred";
        toast.error(errorMessage);
        dispatch(clearError());
      },
      none: () => {},
    });
  }, [error, dispatch]);

  const handlePageChange = (newPage: number) => {
    setCurrentPage(newPage);
  };

  const handlePageSizeChange = (e: React.ChangeEvent<HTMLSelectElement>) => {
    setPageSize(Number(e.target.value));
    setCurrentPage(1);
  };

  const handleOpenCreateModal = () => {
    setIsCreateModalOpen(true);
  };

  const handleCloseCreateModal = () => {
    setIsCreateModalOpen(false);
  };

  const handleOpenEditModal = (
    packageData: IGroupedPackage | IDataChildrenBERegisterPackage
  ) => {
    // Only allow editing for IGroupedPackage (package types), not purchased packages
    if ("packageTypeId" in packageData && "options" in packageData) {
      setEditingPackage(packageData as IGroupedPackage);
      setIsEditModalOpen(true);
    } else {
      // For purchased packages, show a message that editing is not supported
      toast.info(
        "Editing purchased packages is not supported. Please use package types instead."
      );
    }
  };

  const handleCloseEditModal = () => {
    setIsEditModalOpen(false);
    setEditingPackage(null);
  };

  const handleEditPackage = async (
    packageTypeId: number,
    updateData: {
      packageName?: string;
      maxUsers?: number;
      maxFacesScansPerMonth?: number;
      packages?: Array<{
        id?: number; // Optional for new packages
        durationMonths: number;
        fee: number;
        status: string;
      }>;
    }
  ) => {
    try {
      // Convert packages with optional id to required id for thunk
      const adaptedUpdateData = {
        ...updateData,
        packages: updateData.packages?.map((pkg) => ({
          ...pkg,
          id: pkg.id ?? 0, // Default to 0 for new packages without id
        })),
      };

      await dispatch(
        updatePackageTypeThunk({ packageTypeId, updateData: adaptedUpdateData })
      ).unwrap();
      handleCloseEditModal();
      fetchAllPackages(); // Refresh the packages list
    } catch (e: unknown) {
      let message = "Error updating package";
      if (
        e &&
        typeof e === "object" &&
        "message" in e &&
        typeof (e as { message: string }).message === "string"
      ) {
        message = (e as { message: string }).message;
      }
      toast.error(message);
    }
  };

  const handleCreatePackage = async (data: {
    packageName: string;
    maxUsers: number;
    maxFacesScansPerMonth: number;
    durationMonths: number[];
    fees: number[];
  }) => {
    try {
      await dispatch(createPackageWithType(data)).unwrap();
      // Don't show success toast here, let the slice handle it
      handleCloseCreateModal();
      fetchAllPackages(); // Refresh the packages list
    } catch (e: unknown) {
      let message = "Error creating package";
      if (
        e &&
        typeof e === "object" &&
        "message" in e &&
        typeof (e as { message: string }).message === "string"
      ) {
        message = (e as { message: string }).message;
      }
      toast.error(message);
    }
  };

  const handleActivatePackage = async (packageId: number) => {
    try {
      await dispatch(activatePackageThunk(packageId));
      fetchAllPackages();
    } catch (e: unknown) {
      console.debug("DEBUG: activatePackageThunk error", e);
      let message = "Error activating package";
      if (
        e &&
        typeof e === "object" &&
        "message" in e &&
        typeof (e as { message: string }).message === "string"
      ) {
        message = (e as { message: string }).message;
      }
      toast.error(message);
    }
  };

  const handleDeactivatePackage = async (packageId: number) => {
    try {
      await dispatch(deactivatePackageThunk(packageId));
      fetchAllPackages();
    } catch (e: unknown) {
      console.debug("DEBUG: deactivatePackageThunk error", e);
      let message = "Error deactivating package";
      if (
        e &&
        typeof e === "object" &&
        "message" in e &&
        typeof (e as { message: string }).message === "string"
      ) {
        message = (e as { message: string }).message;
      }
      toast.error(message);
    }
  };

  // Tính toán totalPages từ packages
  const totalPages =
    showList && listPackage.length > 0
      ? Math.ceil(listPackage.length / pageSize)
      : 1;

  // Calculate statistics
  const totalPackageTypes = listPackage.length;
  const totalPurchased = listPackagePurchased.length;
  const activePackages = listPackage.reduce(
    (count, pkg) =>
      count +
      pkg.options.filter((option) => option.status.toUpperCase() === "ACTIVE")
        .length,
    0
  );

  // Check if data has been loaded
  const hasLoadedData = totalPackageTypes > 0 || totalPurchased > 0;

  return (
    <div className="min-h-screen bg-gradient-to-br from-gray-50 via-blue-50 to-indigo-100 p-6">
      <div className="max-w-7xl mx-auto">
        {/* Header Section */}
        <div className="mb-8">
          <div className="flex items-center justify-between">
            <div>
              <h1 className="text-4xl font-bold text-gray-900 mb-2">
                📦 Package Management
              </h1>
              <p className="text-gray-600 text-lg">
                Create, manage and monitor service packages for your customers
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

              <button
                onClick={handleOpenCreateModal}
                className="flex items-center gap-2 px-6 py-3 bg-gradient-to-r from-blue-600 to-indigo-600 text-white rounded-xl hover:from-blue-700 hover:to-indigo-700 transition-all duration-300 font-medium shadow-lg hover:shadow-xl transform hover:scale-105"
              >
                <FaPlus className="w-5 h-5" />
                Create Package
              </button>
            </div>
          </div>
        </div>

        {/* Main Content Card */}
        <div className="bg-white rounded-2xl shadow-xl border border-gray-100 overflow-hidden">
          <div className="bg-gradient-to-r from-gray-50 to-blue-50 px-8 py-6 border-b border-gray-200">
            <div className="flex justify-between items-center">
              <div>
                <h2 className="text-2xl font-bold text-gray-900 mb-1">
                  {showList ? "📋 All Package Types" : "🛒 Purchased Packages"}
                </h2>
                <p className="text-gray-600">
                  {showList
                    ? `Manage ${totalPackageTypes} package templates and their options`
                    : `View ${totalPurchased} customer purchased packages`}
                </p>
              </div>

              <div className="flex items-center gap-3">
                <div className="bg-white px-4 py-2 rounded-lg shadow-sm border">
                  <span className="text-sm text-gray-500">Total:</span>
                  <span className="ml-2 font-bold text-gray-900">
                    {showList ? totalPackageTypes : totalPurchased}
                  </span>
                </div>
              </div>
            </div>
          </div>

          <div className="p-8">
            <PackageTable
              loading={isLoading}
              listPackagePurchased={
                Array.isArray(listPackagePurchased) ? listPackagePurchased : []
              }
              packages={Array.isArray(listPackage) ? listPackage : []}
              showList={showList}
              onEdit={handleOpenEditModal}
              currentPage={currentPage}
              pageSize={pageSize}
              onPageChange={handlePageChange}
              onPageSizeChange={handlePageSizeChange}
              totalPages={totalPages}
              onActivatePackage={handleActivatePackage}
              onDeactivatePackage={handleDeactivatePackage}
            />
          </div>
        </div>
      </div>

      {/* Modal tạo package tổng */}
      <CreateEditPackageModal
        isOpen={isCreateModalOpen}
        onClose={handleCloseCreateModal}
        onSubmit={handleCreatePackage}
        loading={isLoading}
        initialData={{}}
      />

      {/* Modal edit package */}
      <EditPackageModal
        isOpen={isEditModalOpen}
        onClose={handleCloseEditModal}
        onSubmit={handleEditPackage}
        packageData={editingPackage}
        loading={isLoading}
      />
    </div>
  );
};

export default PackageManagement;
