import Pagination from "@/common/Pagination";
import type {
  IDataChildrenBERegisterPackage,
  IPackageHistoryItem,
} from "@/types/package.type";
import type { IGroupedPackage } from "@/types/common.type";
import { memo, useState } from "react";
import { FaEye, FaHistory } from "react-icons/fa";
import { MdEdit } from "react-icons/md";
import { FaUsers } from "react-icons/fa";
import { fetchPackageHistory } from "@/service/Package/package.service";

export interface IPackageTableProps {
  loading: boolean;
  listPackagePurchased: IDataChildrenBERegisterPackage[];
  packages?: IGroupedPackage[];
  showList: boolean;
  onEdit: (pkg: IDataChildrenBERegisterPackage | IGroupedPackage) => void;
  currentPage?: number;
  pageSize?: number;
  onPageChange?: (page: number) => void;
  onPageSizeChange?: (e: React.ChangeEvent<HTMLSelectElement>) => void;
  totalPages?: number;
  onActivatePackage?: (packageId: number) => void;
  onDeactivatePackage?: (packageId: number) => void;
}

const PackageTable = memo(
  ({
    loading,
    listPackagePurchased,
    packages = [],
    showList,
    onEdit,
    currentPage = 0,
    pageSize = 10,
    onPageChange,
    onPageSizeChange,
    totalPages,
    onActivatePackage,
    onDeactivatePackage,
  }: IPackageTableProps) => {
    const [historyOpenFor, setHistoryOpenFor] = useState<number | null>(null);
    const [historyLoading, setHistoryLoading] = useState(false);
    const [historyItems, setHistoryItems] = useState<IPackageHistoryItem[]>([]);
    const [historyPage, setHistoryPage] = useState(0);
    const [hasMoreHistory, setHasMoreHistory] = useState(false);
    const [historyPageSize, setHistoryPageSize] = useState(5);

    const openHistory = async (packageOptionId: number) => {
      try {
        setHistoryOpenFor(packageOptionId);
        setHistoryLoading(true);
        setHistoryPage(0);
        const res = await fetchPackageHistory(
          packageOptionId,
          0,
          historyPageSize
        );
        res.match({
          ok: (ok) => {
            setHistoryItems(ok.data.content);
            setHasMoreHistory(!ok.data.last);
          },
          err: () => setHistoryItems([]),
        });
      } finally {
        setHistoryLoading(false);
      }
    };

    const loadMoreHistory = async (packageOptionId: number) => {
      try {
        setHistoryLoading(true);
        const nextPage = historyPage + 1;
        const res = await fetchPackageHistory(
          packageOptionId,
          nextPage,
          historyPageSize
        );
        res.match({
          ok: (ok) => {
            setHistoryItems((prev) => [...prev, ...ok.data.content]);
            setHistoryPage(nextPage);
            setHasMoreHistory(!ok.data.last);
          },
          err: () => console.error("Failed to load more history"),
        });
      } finally {
        setHistoryLoading(false);
      }
    };

    const closeHistory = () => {
      setHistoryOpenFor(null);
      setHistoryItems([]);
    };

    const handlePageSizeChange = async (newPageSize: number) => {
      if (historyOpenFor) {
        setHistoryPageSize(newPageSize);
        setHistoryLoading(true);
        setHistoryPage(0);
        try {
          const res = await fetchPackageHistory(historyOpenFor, 0, newPageSize);
          res.match({
            ok: (ok) => {
              setHistoryItems(ok.data.content);
              setHasMoreHistory(!ok.data.last);
            },
            err: () => setHistoryItems([]),
          });
        } finally {
          setHistoryLoading(false);
        }
      } else {
        setHistoryPageSize(newPageSize);
      }
    };

    const handleActivateDeactivate = (option: {
      status: string;
      id: number;
    }) => {
      if (option.status.toUpperCase() === "ACTIVE") {
        if (onDeactivatePackage) {
          onDeactivatePackage(option.id);
        }
      } else {
        if (onActivatePackage) {
          onActivatePackage(option.id);
        }
      }
    };

    return (
      <div>
        {/* Remove the old View All/Hide buttons since they're now in the header */}

        {showList ? (
          <div className="space-y-8">
            {loading ? (
              <div className="text-center py-12">
                <div className="inline-flex items-center justify-center w-16 h-16 bg-blue-100 rounded-full mb-4">
                  <div className="animate-spin rounded-full h-8 w-8 border-2 border-blue-600 border-t-transparent"></div>
                </div>
                <p className="text-gray-600 text-lg">Loading packages...</p>
              </div>
            ) : packages.length === 0 ? (
              <div className="text-center py-16">
                <div className="inline-flex items-center justify-center w-20 h-20 bg-gray-100 rounded-full mb-6">
                  <svg
                    className="w-10 h-10 text-gray-400"
                    fill="none"
                    stroke="currentColor"
                    viewBox="0 0 24 24"
                  >
                    <path
                      strokeLinecap="round"
                      strokeLinejoin="round"
                      strokeWidth={1.5}
                      d="M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4"
                    />
                  </svg>
                </div>
                <h3 className="text-xl font-semibold text-gray-900 mb-2">
                  No Packages Yet
                </h3>
                <p className="text-gray-500 mb-6 max-w-md mx-auto">
                  Start by creating your first package template to offer
                  services to your customers.
                </p>
                <button
                  onClick={() => window.location.reload()}
                  className="inline-flex items-center gap-2 px-6 py-3 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors"
                >
                  🔄 Refresh
                </button>
              </div>
            ) : (
              packages.map((pkg, index) => (
                <div
                  key={pkg.packageTypeId}
                  className="bg-white rounded-2xl shadow-lg border border-gray-100 overflow-hidden hover:shadow-xl transition-all duration-300"
                >
                  {/* Package Header */}
                  <div className="bg-gradient-to-r from-blue-50 via-indigo-50 to-purple-50 px-8 py-6 border-b border-gray-100">
                    <div className="flex items-center justify-between">
                      <div className="flex items-center gap-4">
                        <div className="w-12 h-12 bg-gradient-to-r from-blue-500 to-indigo-600 rounded-xl flex items-center justify-center">
                          <span className="text-white font-bold text-lg">
                            {index + 1}
                          </span>
                        </div>
                        <div>
                          <h3 className="text-2xl font-bold text-gray-900 mb-1">
                            {pkg.packageName}
                          </h3>
                          <div className="flex items-center gap-6 text-sm text-gray-600">
                            <div className="flex items-center gap-1">
                              <FaUsers className="text-blue-500" />
                              <span>
                                Max Users: <strong>{pkg.maxUsers}</strong>
                              </span>
                            </div>
                            <div className="flex items-center gap-1">
                              <FaEye className="text-green-500" />
                              <span>
                                Max Scans/Month:{" "}
                                <strong>{pkg.maxFacesScansPerMonth}</strong>
                              </span>
                            </div>
                          </div>
                        </div>
                      </div>
                      <div className="flex items-center gap-3">
                        <button
                          onClick={() => onEdit(pkg)}
                          className="p-3 text-blue-600 hover:text-blue-800 hover:bg-blue-100 rounded-xl transition-all duration-200 group"
                          title="Edit Package Type"
                        >
                          <MdEdit className="w-6 h-6 group-hover:scale-110 transition-transform" />
                        </button>
                        <div className="bg-gradient-to-r from-green-100 to-emerald-100 text-green-800 px-4 py-2 rounded-xl font-semibold text-sm">
                          📦 Package Type
                        </div>
                      </div>
                    </div>
                  </div>

                  {/* Package Options */}
                  <div className="p-8">
                    <div className="flex items-center justify-between mb-6">
                      <h4 className="text-xl font-semibold text-gray-800">
                        💎 Available Plans
                      </h4>
                      <div className="text-sm text-gray-500">
                        {pkg.options.length} option
                        {pkg.options.length !== 1 ? "s" : ""} available
                      </div>
                    </div>
                    <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
                      {pkg.options.map((option) => (
                        <div
                          key={option.id}
                          className={`relative rounded-2xl p-6 border-2 transition-all duration-300 hover:scale-105 ${
                            option.status.toUpperCase() === "ACTIVE"
                              ? "border-green-200 bg-gradient-to-br from-green-50 to-emerald-50 shadow-lg"
                              : "border-gray-200 bg-gray-50 opacity-75"
                          }`}
                        >
                          {/* Plan Duration */}
                          <div className="text-center mb-4">
                            <div className="inline-flex items-center justify-center w-16 h-16 bg-gradient-to-r from-blue-500 to-indigo-600 rounded-2xl mb-3">
                              <span className="text-white font-bold text-lg">
                                {option.durationMonths}
                              </span>
                            </div>
                            <div className="text-lg font-semibold text-gray-800">
                              {option.durationMonths}{" "}
                              {option.durationMonths === 1 ? "Month" : "Months"}
                            </div>
                          </div>

                          {/* Price */}
                          <div className="text-center mb-6">
                            <div className="text-3xl font-bold text-green-600 mb-1">
                              {option.fee.toLocaleString()}
                            </div>
                            <div className="text-sm text-gray-500">VND</div>
                          </div>

                          {/* Status Button */}
                          <div className="text-center">
                            <button
                              onClick={() => handleActivateDeactivate(option)}
                              disabled={loading}
                              className={`w-full py-3 px-4 rounded-xl font-semibold text-sm transition-all duration-300 ${
                                option.status.toUpperCase() === "ACTIVE"
                                  ? "bg-gradient-to-r from-green-500 to-emerald-600 text-white hover:from-green-600 hover:to-emerald-700 shadow-md hover:shadow-lg"
                                  : "bg-gradient-to-r from-gray-400 to-gray-500 text-white hover:from-gray-500 hover:to-gray-600"
                              } ${
                                loading
                                  ? "opacity-50 cursor-not-allowed"
                                  : "cursor-pointer hover:scale-105"
                              }`}
                              title={
                                option.status.toUpperCase() === "ACTIVE"
                                  ? "Click to deactivate"
                                  : "Click to activate"
                              }
                            >
                              {loading ? (
                                <div className="flex items-center justify-center">
                                  <div className="animate-spin rounded-full h-4 w-4 border-2 border-white border-t-transparent mr-2"></div>
                                  Processing...
                                </div>
                              ) : (
                                <>
                                  {option.status.toUpperCase() === "ACTIVE"
                                    ? "✅ ACTIVE"
                                    : "❌ INACTIVE"}
                                </>
                              )}
                            </button>
                            <button
                              onClick={() => openHistory(option.id)}
                              className="w-full mt-3 py-2 px-3 rounded-xl font-semibold text-sm bg-gradient-to-r from-blue-500 to-indigo-600 text-white hover:from-blue-600 hover:to-indigo-700 transition-all duration-300"
                            >
                              <span className="inline-flex items-center gap-2 justify-center">
                                <FaHistory /> View History
                              </span>
                            </button>
                          </div>

                          {/* Active indicator */}
                          {option.status.toUpperCase() === "ACTIVE" && (
                            <div className="absolute -top-2 -right-2">
                              <div className="w-6 h-6 bg-green-500 rounded-full flex items-center justify-center">
                                <div className="w-2 h-2 bg-white rounded-full animate-pulse"></div>
                              </div>
                            </div>
                          )}
                        </div>
                      ))}
                    </div>
                  </div>
                </div>
              ))
            )}
          </div>
        ) : (
          // Purchased Packages View
          <div className="space-y-6">
            {loading ? (
              <div className="text-center py-12">
                <div className="inline-flex items-center justify-center w-16 h-16 bg-green-100 rounded-full mb-4">
                  <div className="animate-spin rounded-full h-8 w-8 border-2 border-green-600 border-t-transparent"></div>
                </div>
                <p className="text-gray-600 text-lg">
                  Loading purchased packages...
                </p>
              </div>
            ) : listPackagePurchased.length === 0 ? (
              <div className="text-center py-16">
                <div className="inline-flex items-center justify-center w-20 h-20 bg-gray-100 rounded-full mb-6">
                  <svg
                    className="w-10 h-10 text-gray-400"
                    fill="none"
                    stroke="currentColor"
                    viewBox="0 0 24 24"
                  >
                    <path
                      strokeLinecap="round"
                      strokeLinejoin="round"
                      strokeWidth={1.5}
                      d="M16 11V7a4 4 0 00-8 0v4M8 11v6h8v-6M8 11H6a2 2 0 00-2 2v6a2 2 0 002 2h12a2 2 0 002-2v-6a2 2 0 00-2-2h-2"
                    />
                  </svg>
                </div>
                <h3 className="text-xl font-semibold text-gray-900 mb-2">
                  No Purchased Packages
                </h3>
                <p className="text-gray-500 mb-6 max-w-md mx-auto">
                  No customers have purchased any packages yet. Create
                  attractive packages to start selling!
                </p>
              </div>
            ) : (
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                {listPackagePurchased.map((pkg, index) => (
                  <div
                    key={pkg.id || index}
                    className="bg-white rounded-2xl shadow-lg border border-gray-100 overflow-hidden hover:shadow-xl transition-all duration-300 hover:scale-105"
                  >
                    {/* Package Header */}
                    <div className="bg-gradient-to-r from-green-50 to-emerald-50 p-6 border-b border-gray-100">
                      <div className="flex items-center justify-between mb-3">
                        <div className="w-10 h-10 bg-gradient-to-r from-green-500 to-emerald-600 rounded-lg flex items-center justify-center">
                          <span className="text-white font-bold">
                            {index + 1}
                          </span>
                        </div>
                        <div className="bg-green-100 text-green-800 px-3 py-1 rounded-full text-xs font-semibold">
                          🛒 Purchased
                        </div>
                      </div>
                      <h3 className="text-lg font-bold text-gray-900 mb-1">
                        {pkg.packageName || "Package"}
                      </h3>
                      <p className="text-sm text-gray-600">
                        Customer: {pkg.customerName || "N/A"}
                      </p>
                    </div>

                    {/* Package Details */}
                    <div className="p-6">
                      <div className="space-y-4">
                        <div className="flex justify-between items-center">
                          <span className="text-sm text-gray-600">
                            Location:
                          </span>
                          <span className="font-semibold text-gray-900">
                            {pkg.locationName || "N/A"}
                          </span>
                        </div>

                        <div className="flex justify-between items-center">
                          <span className="text-sm text-gray-600">Period:</span>
                          <div className="text-right">
                            <div className="font-semibold text-gray-900 text-sm">
                              {pkg.startDate} - {pkg.endDate}
                            </div>
                          </div>
                        </div>

                        <div className="flex justify-between items-center">
                          <span className="text-sm text-gray-600">Price:</span>
                          <span className="font-bold text-green-600">
                            {(pkg.fee || 0).toLocaleString()} VND
                          </span>
                        </div>

                        <div className="flex justify-between items-center">
                          <span className="text-sm text-gray-600">
                            Max Users:
                          </span>
                          <span className="font-semibold text-gray-900">
                            {pkg.maxUsers || 0}
                          </span>
                        </div>

                        <div className="flex justify-between items-center">
                          <span className="text-sm text-gray-600">Status:</span>
                          <span
                            className={`px-2 py-1 rounded-full text-xs font-semibold ${
                              pkg.status?.toUpperCase() === "ACTIVE"
                                ? "bg-green-100 text-green-800"
                                : "bg-gray-100 text-gray-600"
                            }`}
                          >
                            {pkg.status?.toUpperCase() || "UNKNOWN"}
                          </span>
                        </div>

                        <div className="flex justify-between items-center">
                          <span className="text-sm text-gray-600">
                            Face Scans:
                          </span>
                          <div className="text-right">
                            <div className="text-sm font-medium text-gray-900">
                              {pkg.usedFacesScans || 0} /{" "}
                              {pkg.maxFacesScansPerMonth || 0}
                            </div>
                            <div className="text-xs text-gray-500">
                              Used / Limit
                            </div>
                          </div>
                        </div>
                      </div>

                      {/* Action Button */}
                      <button
                        onClick={() => onEdit(pkg)}
                        className="w-full mt-6 py-2 px-4 bg-gradient-to-r from-blue-500 to-indigo-600 text-white rounded-lg hover:from-blue-600 hover:to-indigo-700 transition-all duration-200 font-medium text-sm"
                      >
                        View Details
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        )}

        {/* Pagination */}
        {showList && totalPages && totalPages > 1 && (
          <div className="bg-white p-6 border-t border-gray-200">
            <div className="flex justify-between items-center">
              <div className="flex items-center gap-2">
                <span className="text-sm text-gray-600">Show:</span>
                <select
                  value={pageSize}
                  onChange={onPageSizeChange || (() => {})}
                  className="px-2 py-1 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
                >
                  {[5, 10, 15, 30, 50].map((size) => (
                    <option key={size} value={size}>
                      {size}
                    </option>
                  ))}
                </select>
              </div>
              <Pagination
                currentPage={currentPage}
                totalPage={totalPages}
                pageSize={pageSize}
                onPageClick={onPageChange || (() => {})}
              />
            </div>
          </div>
        )}
        {historyOpenFor !== null && (
          <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 backdrop-blur-sm p-4">
            <div className="bg-white w-full max-w-4xl rounded-3xl shadow-2xl overflow-hidden border border-gray-100">
              {/* Header với gradient background */}
              <div className="bg-gradient-to-r from-blue-50 to-indigo-50 px-8 py-6 border-b border-gray-200">
                <div className="flex items-center justify-between mb-4">
                  <div className="flex items-center gap-3">
                    <div className="w-10 h-10 bg-blue-500 rounded-full flex items-center justify-center">
                      <FaHistory className="text-white text-lg" />
                    </div>
                    <div>
                      <h3 className="text-xl font-bold text-gray-800">
                        Package History
                      </h3>
                      <p className="text-sm text-gray-600">
                        Package #{historyOpenFor}
                      </p>
                    </div>
                  </div>
                  <button
                    onClick={closeHistory}
                    className="w-8 h-8 rounded-full bg-gray-100 hover:bg-gray-200 flex items-center justify-center text-gray-500 hover:text-gray-700 transition-colors"
                  >
                    <svg
                      className="w-5 h-5"
                      fill="none"
                      stroke="currentColor"
                      viewBox="0 0 24 24"
                    >
                      <path
                        strokeLinecap="round"
                        strokeLinejoin="round"
                        strokeWidth={2}
                        d="M6 18L18 6M6 6l12 12"
                      />
                    </svg>
                  </button>
                </div>
                <div className="flex items-center gap-3 bg-white rounded-lg px-4 py-2 shadow-sm">
                  <div className="flex items-center gap-2">
                    <svg
                      className="w-4 h-4 text-gray-500"
                      fill="none"
                      stroke="currentColor"
                      viewBox="0 0 24 24"
                    >
                      <path
                        strokeLinecap="round"
                        strokeLinejoin="round"
                        strokeWidth={2}
                        d="M4 6h16M4 10h16M4 14h16M4 18h16"
                      />
                    </svg>
                    <label className="text-sm font-medium text-gray-700">
                      Items per load:
                    </label>
                  </div>
                  <select
                    value={historyPageSize}
                    onChange={(e) =>
                      handlePageSizeChange(Number(e.target.value))
                    }
                    className="px-3 py-2 text-sm border border-gray-200 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 bg-white shadow-sm"
                    disabled={historyLoading}
                  >
                    <option value={5}>5 items</option>
                    <option value={10}>10 items</option>
                    <option value={15}>15 items</option>
                    <option value={20}>20 items</option>
                    <option value={25}>25 items</option>
                  </select>
                </div>
              </div>
              <div className="p-8 max-h-[70vh] overflow-auto bg-gray-50">
                {historyLoading ? (
                  <div className="flex flex-col items-center justify-center py-12">
                    <div className="w-12 h-12 border-4 border-blue-200 border-t-blue-500 rounded-full animate-spin mb-4"></div>
                    <p className="text-gray-600 font-medium">
                      Loading history...
                    </p>
                  </div>
                ) : historyItems.length === 0 ? (
                  <div className="flex flex-col items-center justify-center py-12">
                    <div className="w-16 h-16 bg-gray-200 rounded-full flex items-center justify-center mb-4">
                      <svg
                        className="w-8 h-8 text-gray-400"
                        fill="none"
                        stroke="currentColor"
                        viewBox="0 0 24 24"
                      >
                        <path
                          strokeLinecap="round"
                          strokeLinejoin="round"
                          strokeWidth={2}
                          d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"
                        />
                      </svg>
                    </div>
                    <h3 className="text-lg font-semibold text-gray-700 mb-2">
                      No History Available
                    </h3>
                    <p className="text-gray-500">
                      This package doesn't have any change history yet.
                    </p>
                  </div>
                ) : (
                  <div className="space-y-6">
                    {historyItems.map((h, index) => (
                      <div key={h.id} className="relative">
                        {/* Timeline line */}
                        {index !== historyItems.length - 1 && (
                          <div className="absolute left-6 top-12 w-0.5 h-full bg-gradient-to-b from-blue-200 to-transparent"></div>
                        )}

                        <div className="bg-white rounded-xl p-6 shadow-sm border border-gray-100 hover:shadow-md transition-shadow">
                          <div className="flex items-start gap-4">
                            {/* Timeline dot */}
                            <div className="w-12 h-12 bg-gradient-to-br from-blue-500 to-indigo-600 rounded-full flex items-center justify-center text-white font-bold text-sm flex-shrink-0">
                              {index + 1}
                            </div>

                            <div className="flex-1 min-w-0">
                              {/* Header */}
                              <div className="flex items-center justify-between mb-3">
                                <div className="flex items-center gap-2">
                                  <span className="px-3 py-1 bg-blue-100 text-blue-800 rounded-full text-sm font-medium">
                                    {h.changeType}
                                  </span>
                                </div>
                                <div className="text-sm text-gray-500 flex items-center gap-1">
                                  <svg
                                    className="w-4 h-4"
                                    fill="none"
                                    stroke="currentColor"
                                    viewBox="0 0 24 24"
                                  >
                                    <path
                                      strokeLinecap="round"
                                      strokeLinejoin="round"
                                      strokeWidth={2}
                                      d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"
                                    />
                                  </svg>
                                  {new Date(h.changedAt).toLocaleString()}
                                </div>
                              </div>

                              {/* Changed by */}
                              <div className="flex items-center gap-2 mb-4">
                                <div className="w-6 h-6 bg-gray-200 rounded-full flex items-center justify-center">
                                  <svg
                                    className="w-3 h-3 text-gray-600"
                                    fill="none"
                                    stroke="currentColor"
                                    viewBox="0 0 24 24"
                                  >
                                    <path
                                      strokeLinecap="round"
                                      strokeLinejoin="round"
                                      strokeWidth={2}
                                      d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"
                                    />
                                  </svg>
                                </div>
                                <span className="text-sm text-gray-700 font-medium">
                                  {h.changedByFullName ||
                                    h.changedByUserId ||
                                    "System"}
                                </span>
                              </div>

                              {/* Values */}
                              <div className="grid gap-4 md:grid-cols-2">
                                {h.oldValue && (
                                  <div className="bg-red-50 border border-red-200 rounded-lg p-4">
                                    <div className="flex items-center gap-2 mb-2">
                                      <div className="w-2 h-2 bg-red-500 rounded-full"></div>
                                      <span className="text-sm font-semibold text-red-700">
                                        Previous Value
                                      </span>
                                    </div>
                                    <pre className="text-sm text-red-900 bg-red-100 p-3 rounded-md overflow-auto font-mono">
                                      {h.oldValue}
                                    </pre>
                                  </div>
                                )}
                                {h.newValue && (
                                  <div className="bg-green-50 border border-green-200 rounded-lg p-4">
                                    <div className="flex items-center gap-2 mb-2">
                                      <div className="w-2 h-2 bg-green-500 rounded-full"></div>
                                      <span className="text-sm font-semibold text-green-700">
                                        New Value
                                      </span>
                                    </div>
                                    <pre className="text-sm text-green-900 bg-green-100 p-3 rounded-md overflow-auto font-mono">
                                      {h.newValue}
                                    </pre>
                                  </div>
                                )}
                              </div>
                            </div>
                          </div>
                        </div>
                      </div>
                    ))}
                    {hasMoreHistory && (
                      <div className="mt-8 text-center">
                        <div className="relative">
                          <div className="absolute inset-0 flex items-center">
                            <div className="w-full border-t border-gray-200"></div>
                          </div>
                          <div className="relative flex justify-center">
                            <button
                              onClick={() => loadMoreHistory(historyOpenFor!)}
                              disabled={historyLoading}
                              className="inline-flex items-center gap-3 px-8 py-4 bg-gradient-to-r from-blue-500 to-indigo-600 text-white rounded-full hover:from-blue-600 hover:to-indigo-700 disabled:opacity-50 disabled:cursor-not-allowed transition-all duration-300 font-semibold shadow-lg hover:shadow-xl transform hover:-translate-y-0.5"
                            >
                              {historyLoading ? (
                                <>
                                  <div className="w-5 h-5 border-2 border-white/30 border-t-white rounded-full animate-spin"></div>
                                  <span>Loading more history...</span>
                                </>
                              ) : (
                                <>
                                  <svg
                                    className="w-5 h-5"
                                    fill="none"
                                    stroke="currentColor"
                                    viewBox="0 0 24 24"
                                  >
                                    <path
                                      strokeLinecap="round"
                                      strokeLinejoin="round"
                                      strokeWidth={2}
                                      d="M19 9l-7 7-7-7"
                                    />
                                  </svg>
                                  <span>Load {historyPageSize} more items</span>
                                </>
                              )}
                            </button>
                          </div>
                        </div>
                      </div>
                    )}
                  </div>
                )}
              </div>
              <div className="bg-white px-8 py-6 border-t border-gray-200">
                <div className="flex justify-between items-center">
                  <div className="flex items-center gap-4">
                    <div className="flex items-center gap-2">
                      <div className="w-2 h-2 bg-blue-500 rounded-full"></div>
                      <span className="text-sm font-medium text-gray-700">
                        {historyItems.length} entries loaded
                      </span>
                    </div>
                    {hasMoreHistory && (
                      <div className="flex items-center gap-2">
                        <div className="w-2 h-2 bg-orange-400 rounded-full animate-pulse"></div>
                        <span className="text-sm text-orange-600 font-medium">
                          More available
                        </span>
                      </div>
                    )}
                  </div>
                  <button
                    onClick={closeHistory}
                    className="inline-flex items-center gap-2 px-6 py-3 rounded-xl bg-gray-100 hover:bg-gray-200 text-gray-700 font-medium transition-all duration-200 hover:shadow-md"
                  >
                    <svg
                      className="w-4 h-4"
                      fill="none"
                      stroke="currentColor"
                      viewBox="0 0 24 24"
                    >
                      <path
                        strokeLinecap="round"
                        strokeLinejoin="round"
                        strokeWidth={2}
                        d="M6 18L18 6M6 6l12 12"
                      />
                    </svg>
                    Close
                  </button>
                </div>
              </div>
            </div>
          </div>
        )}
      </div>
    );
  }
);

export default PackageTable;
