import React, { useEffect, useState } from "react";
import { FaComments, FaEye, FaEyeSlash } from "react-icons/fa";
import { useNavigate } from "react-router-dom";
import {
  getAllSupportRequests,
  getSupportRequestsByStatus,
  getSupportRequestsByPriority,
  updateSupportRequestStatus,
  type ISupportRequest,
} from "@/service/supportRequest.service";
import type { SupportRequestStatus } from "@/types/supportRequest.type";
import { toast } from "react-toastify";
import Pagination from "@/common/Pagination";

const SalesSupportPage: React.FC = () => {
  const navigate = useNavigate();
  const [supportRequests, setSupportRequests] = useState<ISupportRequest[]>([]);
  const [isLoading, setIsLoading] = useState(false);
  const [currentPage, setCurrentPage] = useState(1);
  const [pageSize, setPageSize] = useState(10);
  const [totalElements, setTotalElements] = useState(0);
  const [selectedStatus, setSelectedStatus] = useState<string>("all");
  const [selectedPriority, setSelectedPriority] = useState<string>("all");
  const [showList, setShowList] = useState(false);

  // Get real user ID from localStorage
  const getCurrentUserId = (): string => {
    try {
      // Try multiple sources for userId
      const userStr = localStorage.getItem("user");
      if (userStr) {
        const user = JSON.parse(userStr);
        if (user?.userId) return user.userId;
      }

      // Fallback: Parse JWT token
      const token = localStorage.getItem("accessToken");
      if (token) {
        const payload = JSON.parse(atob(token.split(".")[1]));
        return payload.sub || payload.userId || payload.id;
      }

      // Last fallback
      return "e719211f-fa1a-4d65-b439-2063af7e3aff";
    } catch (error) {
      console.warn("Error getting user ID:", error);
      return "e719211f-fa1a-4d65-b439-2063af7e3aff";
    }
  };

  const salesUserId = getCurrentUserId();

  const statusColors = {
    Pending: "bg-yellow-100 text-yellow-800",
    InProgress: "bg-blue-100 text-blue-800",
    Processed: "bg-green-100 text-green-800",
    Closed: "bg-gray-100 text-gray-800",
  };

  useEffect(() => {
    if (showList) {
      loadSupportRequests();
    }
  }, [currentPage, selectedStatus, selectedPriority, pageSize, showList]);

  const loadSupportRequests = async () => {
    setIsLoading(true);

    try {
      let result;
      if (selectedStatus !== "all") {
        result = await getSupportRequestsByStatus(
          selectedStatus,
          currentPage - 1,
          pageSize
        );
      } else if (selectedPriority !== "all") {
        result = await getSupportRequestsByPriority(
          selectedPriority,
          currentPage - 1,
          pageSize
        );
      } else {
        result = await getAllSupportRequests(currentPage - 1, pageSize);
      }

      if (result.isOk()) {
        const data = result.unwrap();
        setSupportRequests(data.content);
        setTotalElements(data.totalElements);
      } else {
        const error = result.unwrapErr();
        console.error("❌ API Error:", error);
        toast.error("Unable to load support requests");
      }
    } catch (error) {
      console.error("💥 Exception:", error);
      toast.error("An error occurred while loading data");
    } finally {
      setIsLoading(false);
    }
  };

  const handleStatusUpdate = async (requestId: number, newStatus: string) => {
    try {
      const result = await updateSupportRequestStatus(requestId, {
        status: newStatus as SupportRequestStatus,
      });
      if (result.isOk()) {
        toast.success("Status updated successfully!");
        loadSupportRequests(); // Reload list
      } else {
        const error = result.unwrapErr();
        toast.error(
          error.general?.[0] || "An error occurred while updating status"
        );
      }
    } catch {
      toast.error("An error occurred while updating status");
    }
  };

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString("en-US", {
      year: "numeric",
      month: "short",
      day: "numeric",
      hour: "2-digit",
      minute: "2-digit",
    });
  };

  const handlePageSizeChange = (e: React.ChangeEvent<HTMLSelectElement>) => {
    setPageSize(Number(e.target.value));
    setCurrentPage(1);
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-gray-50 via-blue-50 to-indigo-100 p-6">
      <div className="max-w-7xl mx-auto">
        {/* Header Section */}
        <div className="mb-8">
          <div className="flex items-center justify-between">
            <div>
              <h1 className="text-4xl font-bold text-gray-900 mb-2">
                🎧 Support Management
              </h1>
              <p className="text-gray-600 text-lg">
                Manage customer support requests and provide excellent
                assistance
                {showList && totalElements > 0 && (
                  <span className="ml-2 text-indigo-600 font-semibold">
                    ({totalElements}{" "}
                    {selectedStatus !== "all" || selectedPriority !== "all"
                      ? "filtered "
                      : ""}
                    request{totalElements !== 1 ? "s" : ""})
                  </span>
                )}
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

        {/* Filters Section */}
        {showList && (
          <div className="bg-white rounded-2xl shadow-xl border border-gray-100 p-8 mb-8">
            <div className="flex items-center justify-between mb-6">
              <h2 className="text-2xl font-bold text-gray-900">
                🔍 Filters & Search
              </h2>
              {(selectedStatus !== "all" || selectedPriority !== "all") && (
                <button
                  onClick={() => {
                    setSelectedStatus("all");
                    setSelectedPriority("all");
                    setCurrentPage(0);
                  }}
                  className="px-4 py-2 text-red-600 hover:text-red-700 hover:bg-red-50 rounded-lg transition-colors font-medium"
                >
                  Clear All Filters
                </button>
              )}
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              {/* Status Filter */}
              <div>
                <label className="block text-sm font-semibold text-gray-700 mb-3">
                  Filter by Status
                </label>
                <select
                  value={selectedStatus}
                  onChange={(e) => {
                    setSelectedStatus(e.target.value);
                    setSelectedPriority("all");
                    setCurrentPage(0);
                  }}
                  className="w-full px-4 py-3 border-2 border-gray-200 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 transition-colors bg-white"
                >
                  <option value="all">🔄 All Status</option>
                  <option value="Pending">⏳ Pending</option>
                  <option value="InProgress">👨‍💻 In Progress</option>
                  <option value="Processed">✅ Processed</option>
                  <option value="Closed">🔒 Closed</option>
                </select>
              </div>

              {/* Priority Filter */}
              <div>
                <label className="block text-sm font-semibold text-gray-700 mb-3">
                  Filter by Priority
                </label>
                <select
                  value={selectedPriority}
                  onChange={(e) => {
                    setSelectedPriority(e.target.value);
                    setSelectedStatus("all");
                    setCurrentPage(0);
                  }}
                  className="w-full px-4 py-3 border-2 border-gray-200 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 transition-colors bg-white"
                >
                  <option value="all">📊 All Priority</option>
                  <option value="Low">🟢 Low</option>
                  <option value="Medium">🟡 Medium</option>
                  <option value="High">🟠 High</option>
                  <option value="Urgent">🔴 Urgent</option>
                </select>
              </div>
            </div>

            {/* Active Filters Display */}
            {(selectedStatus !== "all" || selectedPriority !== "all") && (
              <div className="mt-6 flex items-center gap-3">
                <span className="text-sm font-semibold text-gray-700">
                  Active filters:
                </span>
                {selectedStatus !== "all" && (
                  <span className="px-3 py-1 bg-blue-100 text-blue-800 text-sm rounded-full font-medium">
                    Status: {selectedStatus}
                  </span>
                )}
                {selectedPriority !== "all" && (
                  <span className="px-3 py-1 bg-purple-100 text-purple-800 text-sm rounded-full font-medium">
                    Priority: {selectedPriority}
                  </span>
                )}
              </div>
            )}
          </div>
        )}

        {/* Support Requests List */}
        <div className="bg-white rounded-2xl shadow-xl border border-gray-100 overflow-hidden">
          {!showList && (
            <div className="text-center py-20">
              <div className="inline-flex items-center justify-center w-24 h-24 bg-blue-100 rounded-full mb-6">
                <FaComments className="w-12 h-12 text-blue-500" />
              </div>
              <h3 className="text-2xl font-bold text-gray-900 mb-3">
                🎧 Support Management
              </h3>
              <p className="text-gray-600 mb-8 max-w-md mx-auto text-lg">
                Click "View All" to view and manage all support requests. You
                can filter by status and priority, and provide excellent
                assistance to customers.
              </p>
            </div>
          )}
          {showList && (
            <>
              <div className="bg-gradient-to-r from-gray-50 to-blue-50 px-8 py-6 border-b border-gray-200">
                <h2 className="text-2xl font-bold text-gray-900">
                  📋 Support Requests
                </h2>
                <p className="text-gray-600 mt-1">
                  {isLoading
                    ? "Loading..."
                    : `${supportRequests.length} requests found`}
                </p>
              </div>

              {isLoading ? (
                <div className="p-12 text-center">
                  <div className="inline-flex items-center justify-center w-16 h-16 bg-indigo-100 rounded-full mb-4">
                    <div className="animate-spin rounded-full h-8 w-8 border-2 border-indigo-600 border-t-transparent"></div>
                  </div>
                  <p className="text-gray-600 text-lg">
                    Loading support requests...
                  </p>
                </div>
              ) : supportRequests.length === 0 ? (
                <div className="p-16 text-center">
                  <div className="inline-flex items-center justify-center w-20 h-20 bg-gray-100 rounded-full mb-6">
                    <FaComments className="w-10 h-10 text-gray-400" />
                  </div>
                  <h3 className="text-2xl font-bold text-gray-900 mb-3">
                    {selectedStatus !== "all" || selectedPriority !== "all"
                      ? "No requests match your filters"
                      : "No support requests found"}
                  </h3>
                  <p className="text-gray-600 text-lg max-w-md mx-auto">
                    {selectedStatus !== "all" || selectedPriority !== "all"
                      ? "Try adjusting your filters or clearing them to see more results."
                      : "When customers create support requests, they will appear here."}
                  </p>
                </div>
              ) : (
                <div className="divide-y divide-gray-100">
                  {supportRequests.map((request, index) => (
                    <div
                      key={request.id}
                      className="p-6 hover:bg-gray-50 transition-colors"
                    >
                      <div className="flex items-center justify-between">
                        <div className="flex-1 min-w-0">
                          {/* Request Header - More Compact */}
                          <div className="flex items-center gap-3 mb-3">
                            <div className="w-8 h-8 bg-gradient-to-r from-indigo-500 to-purple-600 rounded-lg flex items-center justify-center flex-shrink-0">
                              <span className="text-white font-bold text-xs">
                                {index + 1}
                              </span>
                            </div>

                            <div className="flex-1 min-w-0">
                              <h3 className="text-lg font-bold text-gray-900 truncate mb-1">
                                {request.title}
                              </h3>

                              <div className="flex items-center gap-2 text-sm text-gray-600">
                                <span>👤 {request.customerName}</span>
                                <span>•</span>
                                <span>📅 {formatDate(request.createdAt)}</span>
                                {request.lastReplyAt && (
                                  <>
                                    <span>•</span>
                                    <span>
                                      💬 {formatDate(request.lastReplyAt)}
                                    </span>
                                  </>
                                )}
                              </div>
                            </div>

                            <div className="flex items-center gap-2">
                              <span
                                className={`px-3 py-1 rounded-full text-xs font-semibold ${
                                  statusColors[
                                    request.status as keyof typeof statusColors
                                  ]
                                }`}
                              >
                                {request.status === "Pending"
                                  ? "⏳ Pending"
                                  : request.status === "InProgress"
                                  ? "👨‍💻 In Progress"
                                  : request.status === "Processed"
                                  ? "✅ Processed"
                                  : "🔒 Closed"}
                              </span>

                              <span
                                className={`px-3 py-1 rounded-full text-xs font-semibold ${
                                  request.priority === "Low"
                                    ? "bg-gray-100 text-gray-700"
                                    : request.priority === "Medium"
                                    ? "bg-blue-100 text-blue-700"
                                    : request.priority === "High"
                                    ? "bg-orange-100 text-orange-700"
                                    : "bg-red-100 text-red-700"
                                }`}
                              >
                                {request.priority === "Low"
                                  ? "🟢 Low"
                                  : request.priority === "Medium"
                                  ? "🟡 Medium"
                                  : request.priority === "High"
                                  ? "🟠 High"
                                  : "🔴 Urgent"}
                              </span>
                            </div>
                          </div>

                          {/* Request Description - Truncated */}
                          <div className="mb-3">
                            <p className="text-gray-600 text-sm line-clamp-2 leading-relaxed">
                              {request.description}
                            </p>
                          </div>

                          {/* Assignment Section - Compact */}
                          {request.status !== "Closed" && (
                            <div className="mb-3">
                              {request.assignedSalesUserId ? (
                                <div className="inline-flex items-center gap-2 px-3 py-1 bg-blue-50 border border-blue-200 text-blue-700 rounded-lg text-xs">
                                  <span className="font-semibold">
                                    👤 {request.assignedSalesUserName}
                                  </span>
                                  {request.assignedSalesUserId ===
                                    salesUserId && (
                                    <span className="text-green-600 font-bold">
                                      (You)
                                    </span>
                                  )}
                                </div>
                              ) : (
                                <div className="inline-flex items-center gap-1 px-3 py-1 bg-orange-50 border border-orange-200 text-orange-700 rounded-lg text-xs">
                                  <span className="font-semibold">
                                    ⚡ Not assigned
                                  </span>
                                </div>
                              )}
                            </div>
                          )}

                          {/* Action Buttons - Compact */}
                          <div className="flex flex-wrap gap-2">
                            <button
                              onClick={() =>
                                navigate(`/sale/support/${request.id}`)
                              }
                              className="px-4 py-2 bg-gradient-to-r from-indigo-600 to-purple-600 text-white rounded-lg hover:from-indigo-700 hover:to-purple-700 transition-all duration-200 flex items-center gap-1 font-medium text-sm shadow-md hover:shadow-lg"
                            >
                              <FaComments className="text-xs" />
                              View Details
                            </button>

                            {(!request.assignedSalesUserId ||
                              request.assignedSalesUserId === salesUserId) && (
                              <>
                                {/* Status Update Buttons - Compact */}
                                {request.status === "Pending" && (
                                  <button
                                    onClick={() =>
                                      handleStatusUpdate(
                                        request.id,
                                        "InProgress"
                                      )
                                    }
                                    className="px-4 py-2 bg-gradient-to-r from-blue-500 to-blue-600 text-white rounded-lg hover:from-blue-600 hover:to-blue-700 transition-all duration-200 font-medium text-sm shadow-md hover:shadow-lg"
                                  >
                                    🚀 Start
                                  </button>
                                )}

                                {request.status === "InProgress" && (
                                  <button
                                    onClick={() =>
                                      handleStatusUpdate(
                                        request.id,
                                        "Processed"
                                      )
                                    }
                                    className="px-4 py-2 bg-gradient-to-r from-green-500 to-green-600 text-white rounded-lg hover:from-green-600 hover:to-green-700 transition-all duration-200 font-medium text-sm shadow-md hover:shadow-lg"
                                  >
                                    ✅ Complete
                                  </button>
                                )}

                                {(request.status === "Processed" ||
                                  request.status === "InProgress") && (
                                  <button
                                    onClick={() =>
                                      handleStatusUpdate(request.id, "Closed")
                                    }
                                    className="px-4 py-2 bg-gradient-to-r from-gray-500 to-gray-600 text-white rounded-lg hover:from-gray-600 hover:to-gray-700 transition-all duration-200 font-medium text-sm shadow-md hover:shadow-lg"
                                  >
                                    🔒 Close
                                  </button>
                                )}
                              </>
                            )}
                          </div>
                        </div>
                      </div>
                    </div>
                  ))}
                </div>
              )}

              {/* Pagination */}
              {showList &&
                totalElements > pageSize &&
                Math.ceil(totalElements / pageSize) > 1 && (
                  <div className="bg-white p-6 border-t border-gray-200">
                    <div className="flex justify-between items-center">
                      <div className="flex items-center gap-2">
                        <span className="text-sm text-gray-600">Show:</span>
                        <select
                          value={pageSize}
                          onChange={handlePageSizeChange}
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
                        totalPage={Math.ceil(totalElements / pageSize)}
                        pageSize={pageSize}
                        onPageClick={setCurrentPage}
                      />
                    </div>
                  </div>
                )}
            </>
          )}
        </div>
      </div>
    </div>
  );
};

export default SalesSupportPage;
