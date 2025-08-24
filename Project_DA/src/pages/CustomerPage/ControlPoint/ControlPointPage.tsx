import { useNavigate, useParams } from "react-router";
import ControlPointTable from "./ControlPointTable";
import { useDispatch, useSelector } from "react-redux";
import type { AppDispatch } from "@/store/store";
import {
  fetchAllControlPointByCustomerPackageThunk,
  deleteControlPointThunk,
  searchControlPointsByNameThunk,
} from "./ControlPoint.thunk";
import {
  initializeControlPoint,
  selectIsLoading,
  selectListControlPointByCustomerPackageID,
  selectIsSearching,
  selectSearchQuery,
  clearSearchResults,
  setSearchQuery,
} from "./ControlPoint.slice";
import { useEffect, useState, useRef } from "react";
import ModelAddEditControlPoint from "./ModelAddEditControlPoint";
import { IoMdArrowRoundBack } from "react-icons/io";
import type { IBEControlPointFromAPI } from "@/types/controlPoint.type";
import { toast } from "react-toastify";
import ConfirmationModal from "@/components/common/ConfirmationModal";
import PackageInfoBanner from "@/components/customer/PackageInfoBanner";
import { usePackageInfo } from "@/hooks/usePackageInfo";
import { Search, X } from "lucide-react";

export default function ControlPointPage() {
  const param = useParams();
  const dispatch = useDispatch<AppDispatch>();
  const { customerPackageId } = param;
  const navigate = useNavigate();
  const listControlPointByCustomerPackageId = useSelector(
    selectListControlPointByCustomerPackageID
  );

  usePackageInfo();

  const [showModel, setShowModel] = useState<boolean>(false);
  const [editingControlPoint, setEditingControlPoint] = useState<
    IBEControlPointFromAPI | undefined
  >(undefined);
  const [isEditMode, setIsEditMode] = useState<boolean>(false);
  const [showDeleteConfirm, setShowDeleteConfirm] = useState<boolean>(false);
  const [controlPointToDelete, setControlPointToDelete] =
    useState<IBEControlPointFromAPI | null>(null);

  // Search states
  const isLoading = useSelector(selectIsLoading);
  const isSearching = useSelector(selectIsSearching);
  const searchQuery = useSelector(selectSearchQuery);
  const searchTimeout = useRef<NodeJS.Timeout | null>(null);

  const handleGetAllDataControlPoint = () => {
    dispatch(clearSearchResults());
    dispatch(fetchAllControlPointByCustomerPackageThunk(+customerPackageId!));
  };

  const handleSearchChange = (query: string) => {
    dispatch(setSearchQuery(query));

    // Clear existing timeout
    if (searchTimeout.current) {
      clearTimeout(searchTimeout.current);
    }

    if (!query.trim()) {
      handleGetAllDataControlPoint();
      return;
    }

    // Debounced search after 400ms
    searchTimeout.current = setTimeout(() => {
      dispatch(
        searchControlPointsByNameThunk({
          customerPackageId: +customerPackageId!,
          name: query.trim(),
          page: 0,
          size: 10,
        })
      );
    }, 400);
  };

  const handleSearchSubmit = () => {
    if (searchQuery.trim()) {
      // Clear timeout and search immediately on Enter
      if (searchTimeout.current) {
        clearTimeout(searchTimeout.current);
      }
      dispatch(
        searchControlPointsByNameThunk({
          customerPackageId: +customerPackageId!,
          name: searchQuery.trim(),
          page: 0,
          size: 10,
        })
      );
    }
  };

  const handleClearSearch = () => {
    dispatch(clearSearchResults());
    handleGetAllDataControlPoint();
  };

  const handleShowModal = () => {
    setShowModel(true);
    setIsEditMode(false);
    setEditingControlPoint(undefined);
  };

  const handleEditControlPoint = (controlPoint: IBEControlPointFromAPI) => {
    setEditingControlPoint(controlPoint);
    setIsEditMode(true);
    setShowModel(true);
  };

  const handleDeleteControlPoint = (controlPoint: IBEControlPointFromAPI) => {
    setControlPointToDelete(controlPoint);
    setShowDeleteConfirm(true);
  };

  const handleConfirmDelete = async () => {
    if (!controlPointToDelete) return;

    const resultAction = await dispatch(
      deleteControlPointThunk(controlPointToDelete.id)
    );
    if (deleteControlPointThunk.fulfilled.match(resultAction)) {
      resultAction.payload.match({
        ok: (data) => {
          toast.success(
            data.data.message || "Control point deleted successfully!"
          );
          // Refresh the list after successful deletion
          if (searchQuery.trim()) {
            handleSearchSubmit();
          } else {
            dispatch(
              fetchAllControlPointByCustomerPackageThunk(+customerPackageId!)
            );
          }
        },
        err: (error) => {
          toast.error(error.general?.[0] ?? "Failed to delete control point");
        },
      });
    }
    setControlPointToDelete(null);
  };

  const handleCancelDelete = () => {
    setShowDeleteConfirm(false);
    setControlPointToDelete(null);
  };

  const handleCancelModel = () => {
    setShowModel(false);
    setIsEditMode(false);
    setEditingControlPoint(undefined);
  };

  useEffect(() => {
    return () => {
      dispatch(initializeControlPoint());
    };
  }, [dispatch]);

  return (
    <div className="flex-1 overflow-auto ml-5 max-[1600px]:p-3 font-[roboto] min-[1600px]:px-28">
      <div className="container">
        <button
          onClick={() => navigate("/customer/service")}
          className="hover:cursor-pointer mt-3 flex items-center gap-2 text-sm font-medium text-gray-600 hover:text-indigo-600 transition mb-6 group"
        >
          <IoMdArrowRoundBack className="w-5 h-5 transition-transform group-hover:-translate-x-1" />
          <span>Back</span>
        </button>
        <PackageInfoBanner />

        <div className="bg-white rounded-xl shadow p-4 md:p-6">
          <div className="flex flex-col lg:flex-row lg:items-center lg:justify-between gap-4 mb-6">
            {/* Title */}
            <div>
              <h1 className="text-2xl font-bold text-gray-900">
                All Control Point
              </h1>
            </div>

            {/* Action Buttons and Search */}
            <div className="flex flex-col sm:flex-row items-stretch sm:items-center gap-3">
              {/* Search Input */}
              <div className="relative">
                <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                  <Search className="h-4 w-4 text-gray-400" />
                </div>
                <input
                  type="text"
                  placeholder="Search control points..."
                  value={searchQuery}
                  onChange={(e) => handleSearchChange(e.target.value)}
                  onKeyPress={(e) => {
                    if (e.key === "Enter") {
                      handleSearchSubmit();
                    }
                  }}
                  className="block w-64 pl-10 pr-10 py-2 border border-gray-300 rounded-lg text-sm bg-white placeholder-gray-500 focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-transparent transition-all duration-200"
                />
                {searchQuery && (
                  <button
                    type="button"
                    onClick={handleClearSearch}
                    className="absolute inset-y-0 right-0 pr-3 flex items-center text-gray-400 hover:text-gray-600 transition-colors"
                  >
                    <X className="h-4 w-4" />
                  </button>
                )}
              </div>

              {/* Action Buttons */}
              <div className="flex items-center gap-2">
                <button
                  onClick={handleShowModal}
                  className="hover:cursor-pointer flex items-center justify-center gap-2 px-4 py-2 text-white bg-blue-600 hover:bg-blue-800 rounded-lg font-medium shadow transition-colors duration-300 hover:shadow-md"
                >
                  <span className="inline">Add Control Point</span>
                </button>

                <button
                  type="button"
                  onClick={handleGetAllDataControlPoint}
                  className="hover:cursor-pointer flex items-center justify-center gap-2 px-4 py-2 text-white bg-teal-600 hover:bg-teal-800 rounded-lg font-medium shadow transition-colors duration-300 hover:shadow-md"
                >
                  <span className="inline">View All</span>
                </button>
              </div>
            </div>
          </div>

          <div className="overflow-x-auto">
            <ControlPointTable
              controlPoints={listControlPointByCustomerPackageId}
              loading={isLoading || isSearching}
              onRowClick={(cp) =>
                navigate(
                  `/customer/control-point/${customerPackageId}/${cp.id}`
                )
              }
              onViewDetails={(cp) =>
                navigate(
                  `/customer/control-point/${customerPackageId}/${cp.id}`
                )
              }
              onEdit={handleEditControlPoint}
              onDelete={handleDeleteControlPoint}
            />
          </div>
        </div>
      </div>

      {showModel && (
        <ModelAddEditControlPoint
          onClose={handleCancelModel}
          idCustomerPackage={customerPackageId!}
          isUpdateControlPoint={isEditMode}
          controlPoint={editingControlPoint}
        />
      )}
      {showDeleteConfirm && controlPointToDelete && (
        <ConfirmationModal
          isOpen={showDeleteConfirm}
          onClose={handleCancelDelete}
          onConfirm={handleConfirmDelete}
          title={`Delete Control Point "${controlPointToDelete.name}"?`}
          message={`Are you sure you want to delete control point "${controlPointToDelete.name}"? This action cannot be undone.`}
        />
      )}
    </div>
  );
}
