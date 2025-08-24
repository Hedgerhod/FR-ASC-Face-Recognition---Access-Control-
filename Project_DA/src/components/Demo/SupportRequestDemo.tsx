import React, { useState } from "react";
import {
  createSupportRequest,
  getCustomerSupportRequests,
  salesReplyToSupportRequest,
  updateSupportRequestStatus,
  type ISupportRequest,
} from "@/service/supportRequest.service";
import type {
  ICreateSupportRequest,
  SupportRequestStatus,
} from "@/types/supportRequest.type";
import { toast } from "react-toastify";

const SupportRequestDemo: React.FC = () => {
  const [isLoading, setIsLoading] = useState(false);
  const [requests, setRequests] = useState<ISupportRequest[]>([]);

  // Demo data
  const demoCustomerId = 1;

  // Get real user ID for demo
  const getCurrentUserId = (): string => {
    try {
      const userStr = localStorage.getItem("user");
      if (userStr) {
        const user = JSON.parse(userStr);
        if (user?.userId) return user.userId;
      }
      const token = localStorage.getItem("accessToken");
      if (token) {
        const payload = JSON.parse(atob(token.split(".")[1]));
        return payload.sub || payload.userId || payload.id;
      }
      return "e719211f-fa1a-4d65-b439-2063af7e3aff";
    } catch {
      return "e719211f-fa1a-4d65-b439-2063af7e3aff";
    }
  };

  const createDemoRequest = async () => {
    setIsLoading(true);
    const demoRequest: ICreateSupportRequest = {
      userId: getCurrentUserId(),
      customerPackageId: 30, // Demo package ID
      title: "Demo: Không thể đăng nhập vào hệ thống",
      description:
        "Tôi đang gặp vấn đề khi đăng nhập vào hệ thống. Hệ thống báo lỗi invalid credentials dù tôi đã nhập đúng thông tin.",
      priority: "High",
    };

    try {
      const result = await createSupportRequest(demoRequest);
      if (result.isOk()) {
        toast.success("Tạo demo support request thành công!");
        loadRequests();
      } else {
        const error = result.unwrapErr();
        toast.error(error.general?.[0] || "Có lỗi xảy ra");
      }
    } catch {
      toast.error("Có lỗi xảy ra khi tạo demo request");
    } finally {
      setIsLoading(false);
    }
  };

  const loadRequests = async () => {
    try {
      const result = await getCustomerSupportRequests(demoCustomerId, 0, 5);
      if (result.isOk()) {
        const data = result.unwrap();
        setRequests(data.content);
      }
    } catch (error) {
      console.error("Error loading requests:", error);
    }
  };

  const sendDemoReply = async (requestId: number) => {
    try {
      const result = await salesReplyToSupportRequest(requestId, {
        userId: getCurrentUserId(),
        replyContent:
          "Xin chào! Chúng tôi đã nhận được yêu cầu hỗ trợ của bạn. Chúng tôi sẽ kiểm tra và phản hồi trong vòng 24h. Cảm ơn bạn đã liên hệ!",
      });

      if (result.isOk()) {
        toast.success("Gửi demo reply thành công!");
        loadRequests();
      } else {
        const error = result.unwrapErr();
        toast.error(error.general?.[0] || "Có lỗi xảy ra");
      }
    } catch {
      toast.error("Có lỗi xảy ra khi gửi reply");
    }
  };

  const updateDemoStatus = async (requestId: number, status: string) => {
    try {
      const result = await updateSupportRequestStatus(requestId, {
        status: status as SupportRequestStatus,
      });
      if (result.isOk()) {
        toast.success(`Cập nhật status thành ${status} thành công!`);
        loadRequests();
      } else {
        const error = result.unwrapErr();
        toast.error(error.general?.[0] || "Có lỗi xảy ra");
      }
    } catch {
      toast.error("Có lỗi xảy ra khi cập nhật status");
    }
  };

  React.useEffect(() => {
    loadRequests();
  }, []);

  return (
    <div className="p-6 bg-white rounded-lg shadow-sm border max-w-4xl mx-auto">
      <h2 className="text-2xl font-bold text-gray-900 mb-6">
        🚀 Demo Support Request Feature
      </h2>

      <div className="space-y-4 mb-6">
        <button
          onClick={createDemoRequest}
          disabled={isLoading}
          className="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 disabled:opacity-50"
        >
          {isLoading ? "Đang tạo..." : "Tạo Demo Support Request"}
        </button>

        <button
          onClick={loadRequests}
          className="px-4 py-2 bg-gray-600 text-white rounded-lg hover:bg-gray-700"
        >
          Tải lại danh sách
        </button>
      </div>

      <div className="space-y-4">
        <h3 className="text-lg font-semibold text-gray-900">
          Demo Support Requests:
        </h3>

        {requests.length === 0 ? (
          <p className="text-gray-500">
            Chưa có support request nào. Hãy tạo demo request!
          </p>
        ) : (
          requests.map((request) => (
            <div key={request.id} className="border rounded-lg p-4 bg-gray-50">
              <div className="flex justify-between items-start mb-2">
                <h4 className="font-semibold text-gray-900">{request.title}</h4>
                <span
                  className={`px-2 py-1 rounded text-sm ${
                    request.status === "Pending"
                      ? "bg-yellow-100 text-yellow-800"
                      : request.status === "InProgress"
                      ? "bg-blue-100 text-blue-800"
                      : request.status === "Processed"
                      ? "bg-green-100 text-green-800"
                      : "bg-gray-100 text-gray-800"
                  }`}
                >
                  {request.status}
                </span>
              </div>

              <p className="text-gray-600 text-sm mb-3">
                {request.description}
              </p>

              <div className="flex gap-2 flex-wrap">
                <button
                  onClick={() => sendDemoReply(request.id)}
                  className="px-3 py-1 bg-indigo-600 text-white rounded text-sm hover:bg-indigo-700"
                >
                  Demo Sales Reply
                </button>

                {request.status === "Pending" && (
                  <button
                    onClick={() => updateDemoStatus(request.id, "InProgress")}
                    className="px-3 py-1 bg-blue-600 text-white rounded text-sm hover:bg-blue-700"
                  >
                    Set InProgress
                  </button>
                )}

                {request.status === "InProgress" && (
                  <button
                    onClick={() => updateDemoStatus(request.id, "Processed")}
                    className="px-3 py-1 bg-green-600 text-white rounded text-sm hover:bg-green-700"
                  >
                    Set Processed
                  </button>
                )}

                <div className="text-xs text-gray-500">
                  ID: {request.id} | Replies: {request.replyCount} | Priority:{" "}
                  {request.priority}
                </div>
              </div>
            </div>
          ))
        )}
      </div>

      <div className="mt-6 p-4 bg-blue-50 rounded-lg">
        <h4 className="font-semibold text-blue-900 mb-2">🧪 Hướng dẫn test:</h4>
        <ol className="text-sm text-blue-800 space-y-1">
          <li>1. Nhấn "Tạo Demo Support Request" để tạo request mới</li>
          <li>2. Nhấn "Demo Sales Reply" để sales phản hồi</li>
          <li>3. Nhấn "Set InProgress" → "Set Processed" để thay đổi status</li>
          <li>4. Kiểm tra notifications trong database hoặc socket</li>
          <li>5. Vào trang /customer/support để xem giao diện đầy đủ</li>
        </ol>
      </div>
    </div>
  );
};

export default SupportRequestDemo;
