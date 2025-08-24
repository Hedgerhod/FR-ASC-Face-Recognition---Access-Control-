import React, { useEffect, useState } from "react";
import {
  FaArrowLeft,
  FaPaperPlane,
  FaUser,
  FaHeadset,
  FaLock,
  FaExclamationTriangle,
  FaComments,
} from "react-icons/fa";
import { useNavigate, useParams } from "react-router-dom";
import {
  getSupportRequestById,
  getRepliesBySupportRequestId,
  salesReplyToSupportRequest,
  updateSupportRequestStatus,
  type ISupportRequest,
  type ISupportRequestReply,
} from "@/service/supportRequest.service";
import type { SupportRequestStatus } from "@/types/supportRequest.type";
import { toast } from "react-toastify";

const SalesSupportDetail: React.FC = () => {
  const navigate = useNavigate();
  const { id } = useParams<{ id: string }>();
  const [supportRequest, setSupportRequest] = useState<ISupportRequest | null>(
    null
  );
  const [replies, setReplies] = useState<ISupportRequestReply[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [isLoadingReplies, setIsLoadingReplies] = useState(false);
  const [isSending, setIsSending] = useState(false);
  const [newReply, setNewReply] = useState("");

  // Get userId from user or localStorage
  const getCurrentUserId = (): string => {
    try {
      // Try localStorage userId first
      const userId = localStorage.getItem("userId");
      if (userId) return userId;

      // Try user object from localStorage
      const userStr = localStorage.getItem("user");
      if (userStr) {
        const user = JSON.parse(userStr);
        if (user?.userId) return user.userId;
      }

      // Fallback: Parse JWT token
      const token = localStorage.getItem("accessToken");
      if (token) {
        const payload = JSON.parse(atob(token.split(".")[1]));
        return (
          payload.sub ||
          payload.userId ||
          payload.id ||
          "e719211f-fa1a-4d65-b439-2063af7e3aff"
        );
      }

      // Demo UUID fallback
      return "e719211f-fa1a-4d65-b439-2063af7e3aff";
    } catch (error) {
      console.warn("Error getting user ID:", error);
      return "e719211f-fa1a-4d65-b439-2063af7e3aff"; // Demo UUID fallback
    }
  };

  const userId = getCurrentUserId();

  const statusColors = {
    Pending: "bg-yellow-100 text-yellow-800",
    InProgress: "bg-blue-100 text-blue-800",
    Processed: "bg-green-100 text-green-800",
    Closed: "bg-gray-100 text-gray-800",
  };

  useEffect(() => {
    if (id) {
      loadSupportRequest();
      loadReplies();
    }
  }, [id]);

  const loadSupportRequest = async () => {
    if (!id) return;

    setIsLoading(true);
    try {
      const result = await getSupportRequestById(parseInt(id));
      if (result.isOk()) {
        setSupportRequest(result.unwrap());
      } else {
        toast.error("Could not load support request details");
        navigate("/sale/support");
      }
    } catch {
      toast.error("An error occurred while loading data");
      navigate("/sale/support");
    } finally {
      setIsLoading(false);
    }
  };

  const loadReplies = async () => {
    if (!id) return;

    setIsLoadingReplies(true);
    try {
      const result = await getRepliesBySupportRequestId(parseInt(id));
      if (result.isOk()) {
        setReplies(result.unwrap());
      } else {
        console.error("Cannot load replies");
      }
    } catch (error) {
      console.error("Error loading replies:", error);
    } finally {
      setIsLoadingReplies(false);
    }
  };

  const handleSendReply = async (e: React.FormEvent) => {
    e.preventDefault();

    if (!newReply.trim() || !id) return;

    setIsSending(true);
    try {
      const result = await salesReplyToSupportRequest(parseInt(id), {
        userId,
        replyContent: newReply.trim(),
      });

      if (result.isOk()) {
        setNewReply("");
        toast.success("Reply sent successfully!");
        // Reload replies to get updated list
        await loadReplies();
      } else {
        const error = result.unwrapErr();
        toast.error(
          error.general?.[0] || "An error occurred while sending the reply"
        );
      }
    } catch {
      toast.error("An error occurred while sending the reply");
    } finally {
      setIsSending(false);
    }
  };

  const handleStatusUpdate = async (newStatus: string) => {
    if (!supportRequest) return;

    try {
      const result = await updateSupportRequestStatus(supportRequest.id, {
        status: newStatus as SupportRequestStatus,
      });
      if (result.isOk()) {
        toast.success("Status updated successfully!");
        // Reload support request to get updated status
        await loadSupportRequest();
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

  if (isLoading) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-gray-50 via-blue-50 to-indigo-100 p-6">
        <div className="max-w-4xl mx-auto">
          <div className="bg-white rounded-2xl shadow-xl border border-gray-100 p-12 text-center">
            <div className="inline-flex items-center justify-center w-16 h-16 bg-indigo-100 rounded-full mb-6">
              <div className="animate-spin rounded-full h-8 w-8 border-2 border-indigo-600 border-t-transparent"></div>
            </div>
            <h2 className="text-2xl font-bold text-gray-900 mb-3">
              Loading Support Request
            </h2>
            <p className="text-gray-600 text-lg">
              Please wait while we fetch the details...
            </p>
          </div>
        </div>
      </div>
    );
  }

  if (!supportRequest) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-gray-50 via-blue-50 to-indigo-100 p-6">
        <div className="max-w-4xl mx-auto">
          <div className="bg-white rounded-2xl shadow-xl border border-gray-100 p-12 text-center">
            <div className="inline-flex items-center justify-center w-20 h-20 bg-red-100 rounded-full mb-6">
              <FaExclamationTriangle className="w-10 h-10 text-red-500" />
            </div>
            <h2 className="text-2xl font-bold text-gray-900 mb-3">
              Support Request Not Found
            </h2>
            <p className="text-gray-600 text-lg mb-8 max-w-md mx-auto">
              The support request you are looking for does not exist or has been
              deleted.
            </p>
            <button
              onClick={() => navigate("/sale/support")}
              className="px-8 py-4 bg-gradient-to-r from-indigo-600 to-purple-600 text-white rounded-xl hover:from-indigo-700 hover:to-purple-700 transition-all duration-200 font-semibold shadow-lg hover:shadow-xl"
            >
              Back to Support List
            </button>
          </div>
        </div>
      </div>
    );
  }

  // Check if the request is assigned to another sales user
  const isAssignedToOtherSales =
    supportRequest.assignedSalesUserId &&
    supportRequest.assignedSalesUserId !== userId;

  // Can reply only if not assigned to someone else
  const canReply =
    supportRequest.status !== "Closed" && !isAssignedToOtherSales;

  return (
    <div className="min-h-screen bg-gradient-to-br from-gray-50 via-blue-50 to-indigo-100 p-6">
      <div className="max-w-7xl mx-auto">
        {/* Header */}
        <div className="mb-8">
          <div className="flex items-center gap-6 mb-6">
            <button
              onClick={() => navigate("/sale/support")}
              className="flex items-center gap-2 px-4 py-2 text-gray-600 hover:text-indigo-600 hover:bg-white/50 rounded-lg transition-all duration-200"
            >
              <FaArrowLeft />
              <span className="font-medium">Back to Support List</span>
            </button>
          </div>

          <div className="bg-white rounded-2xl shadow-xl border border-gray-100 p-8">
            <div className="flex items-start gap-6">
              <div className="w-16 h-16 bg-gradient-to-r from-indigo-500 to-purple-600 rounded-2xl flex items-center justify-center flex-shrink-0">
                <span className="text-white font-bold text-xl">
                  #{supportRequest.id}
                </span>
              </div>

              <div className="flex-1">
                <h1 className="text-3xl font-bold text-gray-900 mb-4">
                  {supportRequest.title}
                </h1>

                <div className="flex flex-wrap items-center gap-4 mb-4">
                  <span
                    className={`px-4 py-2 rounded-full text-sm font-semibold ${
                      statusColors[
                        supportRequest.status as keyof typeof statusColors
                      ]
                    }`}
                  >
                    {supportRequest.status === "Pending"
                      ? "⏳ Pending"
                      : supportRequest.status === "InProgress"
                      ? "👨‍💻 In Progress"
                      : supportRequest.status === "Processed"
                      ? "✅ Processed"
                      : "🔒 Closed"}
                  </span>

                  <span
                    className={`px-4 py-2 rounded-full text-sm font-semibold ${
                      supportRequest.priority === "Low"
                        ? "bg-gray-100 text-gray-700"
                        : supportRequest.priority === "Medium"
                        ? "bg-blue-100 text-blue-700"
                        : supportRequest.priority === "High"
                        ? "bg-orange-100 text-orange-700"
                        : "bg-red-100 text-red-700"
                    }`}
                  >
                    {supportRequest.priority === "Low"
                      ? "🟢 Low Priority"
                      : supportRequest.priority === "Medium"
                      ? "🟡 Medium Priority"
                      : supportRequest.priority === "High"
                      ? "🟠 High Priority"
                      : "🔴 Urgent Priority"}
                  </span>
                </div>

                <div className="grid grid-cols-1 md:grid-cols-3 gap-4 text-sm">
                  <div className="flex items-center gap-2 text-gray-600">
                    <span className="font-semibold">👤 Customer:</span>
                    <span className="text-gray-900 font-medium">
                      {supportRequest.customerName}
                    </span>
                  </div>
                  <div className="flex items-center gap-2 text-gray-600">
                    <span className="font-semibold">📅 Created:</span>
                    <span className="text-gray-900 font-medium">
                      {formatDate(supportRequest.createdAt)}
                    </span>
                  </div>
                  {supportRequest.lastReplyAt && (
                    <div className="flex items-center gap-2 text-gray-600">
                      <span className="font-semibold">💬 Last Reply:</span>
                      <span className="text-gray-900 font-medium">
                        {formatDate(supportRequest.lastReplyAt)}
                      </span>
                    </div>
                  )}
                </div>
              </div>
            </div>
          </div>
        </div>

        {/* Two Column Layout */}
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
          {/* Left Column - Information */}
          <div className="space-y-8">
            {/* Assignment Section */}
            {supportRequest.status !== "Closed" && (
              <div className="bg-white rounded-2xl shadow-xl border border-gray-100 p-8">
                <h3 className="text-2xl font-bold text-gray-900 mb-6 flex items-center gap-2">
                  👥 Assignment Status
                </h3>
                {supportRequest.assignedSalesUserId ? (
                  <div className="flex items-center gap-4">
                    <div className="inline-flex items-center gap-3 px-6 py-3 bg-blue-50 border-2 border-blue-200 text-blue-700 rounded-xl">
                      <span className="font-semibold">👤 Assigned to:</span>
                      <span className="font-bold text-lg">
                        {supportRequest.assignedSalesUserName}
                      </span>
                      {supportRequest.assignedSalesUserId === userId && (
                        <span className="text-green-600 font-bold ml-2">
                          ✓ (You)
                        </span>
                      )}
                    </div>

                    {isAssignedToOtherSales && (
                      <div className="text-sm text-orange-600 bg-orange-50 px-4 py-2 rounded-xl border border-orange-200">
                        ⚠️ This request is assigned to another sales
                        representative
                      </div>
                    )}
                  </div>
                ) : (
                  <div className="inline-flex items-center gap-3 px-6 py-3 bg-orange-50 border-2 border-orange-200 text-orange-700 rounded-xl">
                    <span className="font-semibold">⚡ Status:</span>
                    <span className="font-bold text-lg">Not assigned</span>
                  </div>
                )}
              </div>
            )}

            {/* Request Details */}
            <div className="bg-white rounded-2xl shadow-xl border border-gray-100 p-8">
              <h2 className="text-2xl font-bold text-gray-900 mb-6 flex items-center gap-2">
                📋 Request Details
              </h2>

              <div className="bg-gradient-to-r from-gray-50 to-blue-50 rounded-2xl p-6">
                <h3 className="font-bold text-gray-900 mb-4 text-lg">
                  📝 Description
                </h3>
                <p className="text-gray-700 leading-relaxed text-lg whitespace-pre-wrap">
                  {supportRequest.description}
                </p>
              </div>
            </div>

            {/* Status Management */}
            {!isAssignedToOtherSales && supportRequest.status !== "Closed" && (
              <div className="bg-white rounded-2xl shadow-xl border border-gray-100 p-8">
                <h2 className="text-2xl font-bold text-gray-900 mb-6 flex items-center gap-2">
                  ⚙️ Status Management
                </h2>
                <div className="flex flex-wrap gap-4">
                  {supportRequest.status === "Pending" && (
                    <button
                      onClick={() => handleStatusUpdate("InProgress")}
                      className="px-8 py-4 bg-gradient-to-r from-blue-500 to-blue-600 text-white rounded-xl hover:from-blue-600 hover:to-blue-700 transition-all duration-200 font-semibold shadow-lg hover:shadow-xl"
                    >
                      🚀 Start Processing
                    </button>
                  )}
                  {supportRequest.status === "InProgress" && (
                    <button
                      onClick={() => handleStatusUpdate("Processed")}
                      className="px-8 py-4 bg-gradient-to-r from-green-500 to-green-600 text-white rounded-xl hover:from-green-600 hover:to-green-700 transition-all duration-200 font-semibold shadow-lg hover:shadow-xl"
                    >
                      ✅ Mark as Processed
                    </button>
                  )}
                  {(supportRequest.status === "Processed" ||
                    supportRequest.status === "InProgress") && (
                    <button
                      onClick={() => handleStatusUpdate("Closed")}
                      className="px-8 py-4 bg-gradient-to-r from-gray-500 to-gray-600 text-white rounded-xl hover:from-gray-600 hover:to-gray-700 transition-all duration-200 font-semibold shadow-lg hover:shadow-xl"
                    >
                      🔒 Close Request
                    </button>
                  )}
                </div>
              </div>
            )}

            {/* Closed Status Info */}
            {supportRequest.status === "Closed" && (
              <div className="bg-gradient-to-r from-gray-50 to-gray-100 border-2 border-gray-200 rounded-2xl p-8">
                <div className="flex items-center gap-4">
                  <div className="w-12 h-12 bg-gray-200 rounded-full flex items-center justify-center">
                    <FaLock className="text-gray-600 text-xl" />
                  </div>
                  <div>
                    <h3 className="font-bold text-gray-900 text-xl mb-2">
                      Request Closed
                    </h3>
                    <p className="text-gray-600 text-lg">
                      This support request has been resolved and closed. No
                      further status changes are available.
                    </p>
                  </div>
                </div>
              </div>
            )}
          </div>

          {/* Right Column - Chat */}
          <div className="space-y-8">
            {/* Conversation Box with integrated reply */}
            <div className="bg-white rounded-2xl shadow-xl border border-gray-100 overflow-hidden flex flex-col h-[600px]">
              {/* Messages Area */}
              <div className="flex-1 p-8 overflow-y-auto">
                {isLoadingReplies ? (
                  <div className="text-center py-12">
                    <div className="inline-flex items-center justify-center w-16 h-16 bg-indigo-100 rounded-full mb-4">
                      <div className="animate-spin rounded-full h-8 w-8 border-2 border-indigo-600 border-t-transparent"></div>
                    </div>
                    <p className="text-gray-600 text-lg">Loading messages...</p>
                  </div>
                ) : replies.length === 0 ? (
                  <div className="text-center py-16">
                    <div className="inline-flex items-center justify-center w-20 h-20 bg-gray-100 rounded-full mb-6">
                      <FaComments className="w-10 h-10 text-gray-400" />
                    </div>
                    <h3 className="text-xl font-bold text-gray-900 mb-3">
                      No replies yet
                    </h3>
                    <p className="text-gray-600 text-lg">
                      Start the conversation by sending the first reply!
                    </p>
                  </div>
                ) : (
                  <div className="space-y-6">
                    {replies.map((reply) => (
                      <div
                        key={reply.id}
                        className={`flex gap-4 ${
                          reply.isFromCustomer ? "justify-start" : "justify-end"
                        }`}
                      >
                        {reply.isFromCustomer && (
                          <div className="w-12 h-12 bg-gradient-to-r from-gray-400 to-gray-500 rounded-full flex items-center justify-center flex-shrink-0">
                            <FaUser className="text-white text-lg" />
                          </div>
                        )}

                        <div
                          className={`max-w-[70%] p-6 rounded-2xl ${
                            reply.isFromCustomer
                              ? "bg-gray-50 border-2 border-gray-200"
                              : "bg-indigo-50 border-2 border-indigo-200"
                          }`}
                        >
                          <div className="flex items-center gap-3 mb-3">
                            <span className="font-bold text-gray-900">
                              {reply.isFromCustomer
                                ? "👤 Customer"
                                : "🎧 Sales Team"}
                            </span>
                            <span className="text-sm text-gray-500 bg-white px-2 py-1 rounded-full">
                              {formatDate(reply.createdAt)}
                            </span>
                          </div>
                          <p className="text-gray-800 leading-relaxed whitespace-pre-wrap text-lg">
                            {reply.replyContent}
                          </p>
                        </div>

                        {!reply.isFromCustomer && (
                          <div className="w-12 h-12 bg-gradient-to-r from-indigo-500 to-purple-600 rounded-full flex items-center justify-center flex-shrink-0">
                            <FaHeadset className="text-white text-lg" />
                          </div>
                        )}
                      </div>
                    ))}
                  </div>
                )}
              </div>

              {/* Reply Input Area - Fixed at bottom */}
              {canReply && (
                <div className="border-t border-gray-200 p-6 bg-gray-50 flex-shrink-0">
                  <form onSubmit={handleSendReply} className="space-y-4">
                    <div className="flex gap-3 items-stretch">
                      <div className="flex-1">
                        <textarea
                          value={newReply}
                          onChange={(e) => setNewReply(e.target.value)}
                          placeholder="Type your message..."
                          className="w-full px-4 py-3 border-2 border-gray-200 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 resize-none text-base h-[90px]"
                          maxLength={5000}
                          onKeyDown={(e) => {
                            if (e.key === "Enter" && !e.shiftKey) {
                              e.preventDefault();
                              handleSendReply(e);
                            }
                          }}
                        />
                        <p className="text-xs text-gray-500 mt-1">
                          {newReply.length}/5000 • Press Enter to send,
                          Shift+Enter for new line
                        </p>
                      </div>
                      <button
                        type="submit"
                        disabled={isSending || !newReply.trim()}
                        className="h-[90px] w-[80px] bg-gradient-to-r from-indigo-600 to-purple-600 text-white rounded-xl hover:from-indigo-700 hover:to-purple-700 disabled:opacity-50 disabled:cursor-not-allowed transition-all duration-200 flex flex-col items-center justify-center gap-1 font-semibold shadow-lg hover:shadow-xl flex-shrink-0"
                      >
                        {isSending ? (
                          <>
                            <div className="animate-spin rounded-full h-5 w-5 border-2 border-white border-t-transparent"></div>
                            <span className="text-xs">Sending</span>
                          </>
                        ) : (
                          <>
                            <FaPaperPlane className="text-lg" />
                            <span className="text-sm">Send</span>
                          </>
                        )}
                      </button>
                    </div>
                  </form>
                </div>
              )}

              {/* Closed status message in chat */}
              {!canReply && (
                <div className="border-t border-gray-200 p-6 bg-gray-100 flex-shrink-0">
                  <div className="flex items-center justify-center gap-3 text-gray-600">
                    <FaLock className="text-lg" />
                    <span className="font-medium">
                      This conversation has been closed
                    </span>
                  </div>
                </div>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default SalesSupportDetail;
