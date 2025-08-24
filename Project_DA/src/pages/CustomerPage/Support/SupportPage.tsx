import React, { useEffect, useState } from "react";
import {
  FaPlus,
  FaComments,
  FaArrowLeft,
  FaEye,
  FaEyeSlash,
} from "react-icons/fa";
import { useNavigate } from "react-router-dom";
import { useSelector } from "react-redux";
import { selectUser } from "@/pages/Auth/Auth.slice";
import {
  getCustomerSupportRequestsByUserId,
  getCustomerSupportRequestsByStatusAndUserId,
  type ISupportRequest,
} from "@/service/supportRequest.service";
import { toast } from "react-toastify";

const SupportPage: React.FC = () => {
  const navigate = useNavigate();
  const user = useSelector(selectUser);
  const [supportRequests, setSupportRequests] = useState<ISupportRequest[]>([]);
  const [isLoading, setIsLoading] = useState(false);
  const [currentPage, setCurrentPage] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [selectedStatus, setSelectedStatus] = useState<string>("all");
  const [showList, setShowList] = useState(false);

  const statusColors = {
    Pending: "bg-yellow-100 text-yellow-800",
    InProgress: "bg-blue-100 text-blue-800",
    Processed: "bg-green-100 text-green-800",
    Closed: "bg-gray-100 text-gray-800",
  };

  // Get userId from user or localStorage
  const getCurrentUserId = (): string | null => {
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

      return null;
    } catch (error) {
      console.warn("Error getting user ID:", error);
      return null;
    }
  };

  const userId = getCurrentUserId();

  useEffect(() => {
    if (user && userId && showList) {
      loadSupportRequests();
    }
  }, [user, currentPage, selectedStatus, userId, showList]);

  const loadSupportRequests = async () => {
    if (!userId) return;

    setIsLoading(true);
    try {
      const result =
        selectedStatus === "all"
          ? await getCustomerSupportRequestsByUserId(userId, currentPage, 10)
          : await getCustomerSupportRequestsByStatusAndUserId(
              userId,
              selectedStatus,
              currentPage,
              10
            );

      if (result.isOk()) {
        const data = result.unwrap();
        setSupportRequests(data.content);
        setTotalElements(data.totalElements);
      } else {
        toast.error("Không thể tải danh sách yêu cầu hỗ trợ");
      }
    } catch {
      toast.error("Có lỗi xảy ra khi tải dữ liệu");
    } finally {
      setIsLoading(false);
    }
  };

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString("vi-VN", {
      year: "numeric",
      month: "short",
      day: "numeric",
      hour: "2-digit",
      minute: "2-digit",
    });
  };

  const handleCreateNew = () => {
    navigate("/customer/support/create");
  };

  const handleViewRequest = (id: number) => {
    navigate(`/customer/support/${id}`);
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-gray-50 via-blue-50 to-indigo-100 p-6">
      <div className="max-w-6xl mx-auto">
        {/* Back Button */}
        <div className="mb-6">
          <button
            onClick={() => navigate("/customer/service")}
            className="flex items-center gap-2 px-4 py-2 text-gray-600 hover:text-indigo-600 hover:bg-white/50 rounded-lg transition-all duration-200"
          >
            <FaArrowLeft />
            <span className="font-medium">Back to Dashboard</span>
          </button>
        </div>

        {/* Header */}
        <div className="mb-8">
          <div className="flex justify-between items-center">
            <div>
              <h1 className="text-4xl font-bold text-gray-900 mb-2">
                🎧 Customer Support
              </h1>
              <p className="text-gray-600 text-lg">
                Manage your support requests and get help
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
                onClick={handleCreateNew}
                className="px-8 py-4 bg-gradient-to-r from-indigo-600 to-purple-600 text-white rounded-xl hover:from-indigo-700 hover:to-purple-700 transition-all duration-200 flex items-center gap-3 font-semibold shadow-lg hover:shadow-xl transform hover:scale-105"
              >
                <FaPlus />
                Create New Request
              </button>
            </div>
          </div>
        </div>

        {/* Filter Tabs */}
        {showList && (
          <div className="bg-white rounded-2xl shadow-xl border border-gray-100 p-6 mb-8">
            <h2 className="text-xl font-bold text-gray-900 mb-4">
              🔍 Filter Requests
            </h2>
            <div className="flex flex-wrap gap-3">
              {[
                {
                  key: "all",
                  label: "🔄 All",
                  color: "bg-gray-100 text-gray-700 hover:bg-gray-200",
                },
                {
                  key: "Pending",
                  label: "⏳ Pending",
                  color: "bg-yellow-100 text-yellow-700 hover:bg-yellow-200",
                },
                {
                  key: "InProgress",
                  label: "👨‍💻 In Progress",
                  color: "bg-blue-100 text-blue-700 hover:bg-blue-200",
                },
                {
                  key: "Processed",
                  label: "✅ Processed",
                  color: "bg-green-100 text-green-700 hover:bg-green-200",
                },
                {
                  key: "Closed",
                  label: "🔒 Closed",
                  color: "bg-gray-100 text-gray-700 hover:bg-gray-200",
                },
              ].map((status) => (
                <button
                  key={status.key}
                  onClick={() => {
                    setSelectedStatus(status.key);
                    setCurrentPage(0);
                  }}
                  className={`px-6 py-3 rounded-xl text-sm font-semibold transition-all duration-200 ${
                    selectedStatus === status.key
                      ? "bg-indigo-600 text-white shadow-lg scale-105"
                      : status.color
                  }`}
                >
                  {status.label}
                </button>
              ))}
            </div>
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
                🎧 Customer Support
              </h3>
              <p className="text-gray-600 mb-8 max-w-md mx-auto text-lg">
                Click "View All" to view and manage all your support requests.
                You can filter by status and track the progress of your
                requests.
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
                    Loading your support requests...
                  </p>
                </div>
              ) : supportRequests.length === 0 ? (
                <div className="p-16 text-center">
                  <div className="inline-flex items-center justify-center w-20 h-20 bg-gray-100 rounded-full mb-6">
                    <FaComments className="w-10 h-10 text-gray-400" />
                  </div>
                  <h3 className="text-2xl font-bold text-gray-900 mb-3">
                    No support requests found
                  </h3>
                  <p className="text-gray-600 text-lg mb-8 max-w-md mx-auto">
                    {selectedStatus === "all"
                      ? "You haven't created any support requests yet. Create your first request to get help!"
                      : `No ${selectedStatus.toLowerCase()} requests found. Try changing the filter.`}
                  </p>
                  <button
                    onClick={handleCreateNew}
                    className="px-8 py-4 bg-gradient-to-r from-indigo-600 to-purple-600 text-white rounded-xl hover:from-indigo-700 hover:to-purple-700 transition-all duration-200 font-semibold shadow-lg hover:shadow-xl"
                  >
                    Create Your First Request
                  </button>
                </div>
              ) : (
                <div className="divide-y divide-gray-100">
                  {supportRequests.map((request, index) => (
                    <div
                      key={request.id}
                      className="p-6 hover:bg-gray-50 cursor-pointer transition-colors"
                      onClick={() => handleViewRequest(request.id)}
                    >
                      <div className="flex items-center justify-between">
                        <div className="flex-1 min-w-0">
                          {/* Request Header - Compact */}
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

                          {/* Assignment Info */}
                          {request.assignedSalesUserName && (
                            <div className="mb-3">
                              <div className="inline-flex items-center gap-2 px-3 py-1 bg-blue-50 border border-blue-200 text-blue-700 rounded-lg text-xs">
                                <span className="font-semibold">
                                  🎧 Assigned to:{" "}
                                  {request.assignedSalesUserName}
                                </span>
                              </div>
                            </div>
                          )}

                          {/* View Button */}
                          <div className="flex items-center gap-2">
                            <div className="px-4 py-2 bg-gradient-to-r from-indigo-600 to-purple-600 text-white rounded-lg font-medium text-sm shadow-md flex items-center gap-1">
                              <FaComments className="text-xs" />
                              View Details
                            </div>

                            {request.status === "Closed" && (
                              <div className="px-3 py-1 bg-gray-100 text-gray-600 rounded-lg text-xs font-medium">
                                🔒 Completed
                              </div>
                            )}
                          </div>
                        </div>
                      </div>
                    </div>
                  ))}
                </div>
              )}

              {/* Pagination */}
              {showList && totalElements > 10 && (
                <div className="bg-white p-6 border-t border-gray-200">
                  <div className="flex items-center justify-between">
                    <div className="text-sm text-gray-600">
                      Showing {currentPage * 10 + 1} to{" "}
                      {Math.min((currentPage + 1) * 10, totalElements)} of{" "}
                      {totalElements} requests
                    </div>
                    <div className="flex items-center gap-2">
                      <button
                        onClick={() =>
                          setCurrentPage(Math.max(0, currentPage - 1))
                        }
                        disabled={currentPage === 0}
                        className="px-4 py-2 border border-gray-300 rounded-lg disabled:opacity-50 disabled:cursor-not-allowed hover:bg-gray-50 transition-colors"
                      >
                        Previous
                      </button>
                      <span className="px-4 py-2 bg-indigo-600 text-white rounded-lg font-medium">
                        Page {currentPage + 1} of{" "}
                        {Math.ceil(totalElements / 10)}
                      </span>
                      <button
                        onClick={() => setCurrentPage(currentPage + 1)}
                        disabled={(currentPage + 1) * 10 >= totalElements}
                        className="px-4 py-2 border border-gray-300 rounded-lg disabled:opacity-50 disabled:cursor-not-allowed hover:bg-gray-50 transition-colors"
                      >
                        Next
                      </button>
                    </div>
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

export default SupportPage;
