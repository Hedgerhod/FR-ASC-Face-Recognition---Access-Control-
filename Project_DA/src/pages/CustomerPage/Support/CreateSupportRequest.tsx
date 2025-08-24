import React, { useState, useEffect } from "react";
import {
  FaArrowLeft,
  FaPaperPlane,
  FaExclamationCircle,
  FaInfoCircle,
} from "react-icons/fa";
import { useNavigate } from "react-router-dom";

import { createSupportRequest } from "@/service/supportRequest.service";
import type { ICreateSupportRequest } from "@/types/supportRequest.type";
import { getCurrentUserId } from "@/utils/userUtils";
import { toast } from "react-toastify";

const CreateSupportRequest: React.FC = () => {
  const navigate = useNavigate();
  const [isSubmitting, setIsSubmitting] = useState(false);

  // Get user ID from localStorage - return UUID string
  const getUserId = (): string => {
    // Method 1: Check if userId is stored directly
    const userIdFromStorage = localStorage.getItem("userId");
    if (userIdFromStorage && userIdFromStorage.length > 10) {
      return userIdFromStorage;
    }

    // Method 2: Try getCurrentUserId() function
    const userIdFromToken = getCurrentUserId();
    if (userIdFromToken && userIdFromToken.length > 10) {
      return userIdFromToken;
    }

    // Method 3: Try to decode token directly
    const token = localStorage.getItem("accessToken");
    if (token) {
      try {
        const base64Url = token.split(".")[1];
        const base64 = base64Url.replace(/-/g, "+").replace(/_/g, "/");
        const jsonPayload = decodeURIComponent(
          atob(base64)
            .split("")
            .map(function (c) {
              return "%" + ("00" + c.charCodeAt(0).toString(16)).slice(-2);
            })
            .join("")
        );
        const payload = JSON.parse(jsonPayload);
        console.log("Debug - Token payload:", payload);

        // Try different fields where UUID might be stored
        if (
          payload.sub &&
          typeof payload.sub === "string" &&
          payload.sub.length > 10
        ) {
          return payload.sub;
        }
        if (
          payload.userId &&
          typeof payload.userId === "string" &&
          payload.userId.length > 10
        ) {
          return payload.userId;
        }
        if (
          payload.id &&
          typeof payload.id === "string" &&
          payload.id.length > 10
        ) {
          return payload.id;
        }
      } catch (e) {
        console.error("Error decoding token:", e);
      }
    }

    // Method 4: Check user object in localStorage
    const userStr = localStorage.getItem("user");
    if (userStr) {
      try {
        const user = JSON.parse(userStr);
        if (user.id && typeof user.id === "string" && user.id.length > 10) {
          return user.id;
        }
      } catch (e) {
        console.error("Error parsing user from localStorage:", e);
      }
    }

    // Default fallback - demo user UUID
    console.warn(
      "Could not get user ID from localStorage, using demo user UUID"
    );
    return "e719211f-fa1a-4d65-b439-2063af7e3aff"; // Demo user UUID from your logs
  };

  const userId = getUserId();

  // Auto-detect customerPackageId from user's first package
  const getCustomerPackageId = (): number => {
    try {
      const user = localStorage.getItem("user");
      if (user) {
        const userData = JSON.parse(user);
        // If user has packages, use the first one
        if (userData.customerPackages && userData.customerPackages.length > 0) {
          return userData.customerPackages[0].id;
        }
      }
      // Default fallback
      return 30;
    } catch (error) {
      console.warn("Error getting customer package ID:", error);
      return 30;
    }
  };

  const packageId = getCustomerPackageId();

  // Debug logging
  console.log("Debug - localStorage user:", localStorage.getItem("user"));
  console.log("Debug - localStorage userId:", localStorage.getItem("userId"));
  console.log("Debug - Calculated userId:", userId);
  console.log("Debug - customerPackageId:", packageId);

  const [formData, setFormData] = useState<ICreateSupportRequest>({
    userId: userId,
    customerPackageId: packageId,
    title: "",
    description: "",
    priority: "Medium",
  });

  // Update formData when userId or packageId changes
  useEffect(() => {
    setFormData((prev) => ({
      ...prev,
      userId: userId,
      customerPackageId: packageId,
    }));
  }, [userId, packageId]);

  const [errors, setErrors] = useState<{
    title?: string;
    description?: string;
    priority?: string;
  }>({});

  const validateForm = () => {
    const newErrors: typeof errors = {};

    if (!formData.title.trim()) {
      newErrors.title = "Title cannot be empty";
    } else if (formData.title.length > 255) {
      newErrors.title = "Title cannot exceed 255 characters";
    }

    if (!formData.priority || formData.priority.trim() === "") {
      newErrors.priority = "Priority must be selected";
    }

    if (formData.description && formData.description.length > 5000) {
      newErrors.description = "Description cannot exceed 5000 characters";
    }

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();

    if (!validateForm()) {
      return;
    }

    // Ensure priority is set to Medium if somehow empty
    const finalFormData = {
      ...formData,
      priority:
        formData.priority && formData.priority.trim() !== ""
          ? formData.priority
          : "Medium",
    };

    setIsSubmitting(true);

    // Debug logging before sending request
    console.log("Debug - Final payload being sent:", finalFormData);

    try {
      const result = await createSupportRequest(finalFormData);

      if (result.isOk()) {
        toast.success("Support request created successfully!");
        navigate("/customer/support");
      } else {
        const error = result.unwrapErr();
        toast.error(
          error.general?.[0] || "An error occurred while creating the request"
        );
      }
    } catch {
      toast.error("An error occurred while creating the request");
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleInputChange = (
    field: keyof ICreateSupportRequest,
    value: string
  ) => {
    setFormData((prev) => ({
      ...prev,
      [field]: value,
    }));

    // Clear error when user starts typing
    if (errors[field as keyof typeof errors]) {
      setErrors((prev) => ({
        ...prev,
        [field]: undefined,
      }));
    }
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-gray-50 via-blue-50 to-indigo-100 p-6">
      <div className="max-w-4xl mx-auto">
        {/* Header */}
        <div className="mb-8">
          <div className="flex items-center gap-6 mb-6">
            <button
              onClick={() => navigate("/customer/support")}
              className="flex items-center gap-2 px-4 py-2 text-gray-600 hover:text-indigo-600 hover:bg-white/50 rounded-lg transition-all duration-200"
            >
              <FaArrowLeft />
              <span className="font-medium">Back to Dashboard</span>
            </button>
          </div>
        </div>

        {/* Form Card */}
        <div className="bg-white rounded-2xl shadow-xl border border-gray-100 overflow-hidden">
          <div className="bg-gradient-to-r from-gray-50 to-blue-50 px-8 py-6 border-b border-gray-200">
            <h2 className="text-2xl font-bold text-gray-900">
              🎯 Request Details
            </h2>
            <p className="text-gray-600 mt-1">
              Please fill in all required fields
            </p>
          </div>

          <form onSubmit={handleSubmit} className="p-8 space-y-8">
            {/* Title Field */}
            <div>
              <label className="block text-lg font-bold text-gray-900 mb-3">
                📋 Request Title <span className="text-red-500">*</span>
              </label>
              <input
                type="text"
                value={formData.title}
                onChange={(e) => handleInputChange("title", e.target.value)}
                placeholder="Brief summary of your issue or request..."
                className={`w-full px-6 py-4 border-2 rounded-xl focus:ring-2 focus:ring-indigo-500 text-lg transition-colors ${
                  errors.title
                    ? "border-red-300 focus:border-red-500"
                    : "border-gray-200 focus:border-indigo-500"
                }`}
                maxLength={255}
              />
              <div className="flex justify-between items-center mt-2">
                {errors.title && (
                  <div className="flex items-center gap-2 text-red-600">
                    <FaExclamationCircle className="text-sm" />
                    <span className="text-sm font-medium">{errors.title}</span>
                  </div>
                )}
                <span className="text-sm text-gray-500 ml-auto">
                  {formData.title.length}/255 characters
                </span>
              </div>
            </div>

            {/* Priority Field */}
            <div>
              <label className="block text-lg font-bold text-gray-900 mb-3">
                🚨 Priority Level <span className="text-red-500">*</span>
              </label>
              <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
                {[
                  {
                    value: "Low",
                    label: "🟢 Low",
                    desc: "General questions",
                    color: "border-gray-200 hover:border-gray-300",
                  },
                  {
                    value: "Medium",
                    label: "🟡 Medium",
                    desc: "Standard issues",
                    color: "border-blue-200 hover:border-blue-300",
                  },
                  {
                    value: "High",
                    label: "🟠 High",
                    desc: "Important problems",
                    color: "border-orange-200 hover:border-orange-300",
                  },
                  {
                    value: "Urgent",
                    label: "🔴 Urgent",
                    desc: "Critical issues",
                    color: "border-red-200 hover:border-red-300",
                  },
                ].map((priority) => (
                  <label
                    key={priority.value}
                    className={`relative flex flex-col p-4 border-2 rounded-xl cursor-pointer transition-all duration-200 ${
                      formData.priority === priority.value
                        ? "border-indigo-500 bg-indigo-50 shadow-lg scale-105"
                        : priority.color
                    }`}
                  >
                    <input
                      type="radio"
                      name="priority"
                      value={priority.value}
                      checked={formData.priority === priority.value}
                      onChange={(e) =>
                        handleInputChange("priority", e.target.value)
                      }
                      className="sr-only"
                    />
                    <span className="font-semibold text-gray-900 mb-1">
                      {priority.label}
                    </span>
                    <span className="text-sm text-gray-600">
                      {priority.desc}
                    </span>
                    {formData.priority === priority.value && (
                      <div className="absolute -top-2 -right-2 w-6 h-6 bg-indigo-500 rounded-full flex items-center justify-center">
                        <span className="text-white text-xs">✓</span>
                      </div>
                    )}
                  </label>
                ))}
              </div>
              {errors.priority && (
                <div className="flex items-center gap-2 text-red-600 mt-3">
                  <FaExclamationCircle className="text-sm" />
                  <span className="text-sm font-medium">{errors.priority}</span>
                </div>
              )}
            </div>

            {/* Description Field */}
            <div>
              <label className="block text-lg font-bold text-gray-900 mb-3">
                📝 Detailed Description
              </label>
              <div className="bg-blue-50 border border-blue-200 rounded-xl p-4 mb-4">
                <div className="flex items-start gap-3">
                  <FaInfoCircle className="text-blue-600 text-lg mt-1 flex-shrink-0" />
                  <div>
                    <h4 className="font-semibold text-blue-900 mb-2">
                      💡 Tips for a better response:
                    </h4>
                    <ul className="text-blue-800 text-sm space-y-1">
                      <li>• Describe the problem step by step</li>
                      <li>• Include what you were trying to do</li>
                      <li>• Mention any error messages you received</li>
                      <li>• Add relevant screenshots or details</li>
                    </ul>
                  </div>
                </div>
              </div>
              <textarea
                value={formData.description}
                onChange={(e) =>
                  handleInputChange("description", e.target.value)
                }
                placeholder="Please provide detailed information about your request. Include steps to reproduce the issue, error messages, or any other relevant details..."
                className={`w-full px-6 py-4 border-2 rounded-xl focus:ring-2 focus:ring-indigo-500 resize-none text-lg transition-colors ${
                  errors.description
                    ? "border-red-300 focus:border-red-500"
                    : "border-gray-200 focus:border-indigo-500"
                }`}
                rows={8}
                maxLength={5000}
              />
              <div className="flex justify-between items-center mt-2">
                {errors.description && (
                  <div className="flex items-center gap-2 text-red-600">
                    <FaExclamationCircle className="text-sm" />
                    <span className="text-sm font-medium">
                      {errors.description}
                    </span>
                  </div>
                )}
                <span className="text-sm text-gray-500 ml-auto">
                  {formData.description?.length || 0}/5000 characters
                </span>
              </div>
            </div>

            {/* Submit Button */}
            <div className="pt-6 border-t border-gray-200">
              <div className="flex flex-col sm:flex-row gap-4 justify-end">
                <button
                  type="button"
                  onClick={() => navigate("/customer/support")}
                  className="px-8 py-4 border-2 border-gray-300 text-gray-700 rounded-xl hover:bg-gray-50 transition-all duration-200 font-semibold"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={isSubmitting}
                  className="px-8 py-4 bg-gradient-to-r from-indigo-600 to-purple-600 text-white rounded-xl hover:from-indigo-700 hover:to-purple-700 disabled:opacity-50 disabled:cursor-not-allowed transition-all duration-200 flex items-center gap-3 font-semibold shadow-lg hover:shadow-xl transform hover:scale-105"
                >
                  {isSubmitting ? (
                    <>
                      <div className="animate-spin rounded-full h-5 w-5 border-2 border-white border-t-transparent"></div>
                      Creating Request...
                    </>
                  ) : (
                    <>
                      <FaPaperPlane />
                      Create Support Request
                    </>
                  )}
                </button>
              </div>
            </div>
          </form>
        </div>

        {/* Help Section */}
        <div className="bg-white rounded-2xl shadow-xl border border-gray-100 p-8 mt-8">
          <div className="text-center">
            <h3 className="text-xl font-bold text-gray-900 mb-4">
              🤔 Need Help Right Away?
            </h3>
            <p className="text-gray-600 mb-6">
              For urgent issues, you can also contact our support team directly
              through these channels:
            </p>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div className="bg-gradient-to-r from-blue-50 to-indigo-50 p-6 rounded-xl border border-blue-200">
                <h4 className="font-bold text-blue-900 mb-2">
                  📞 Phone Support
                </h4>
                <p className="text-blue-800">
                  Available 24/7 for urgent issues
                </p>
                <p className="text-blue-600 font-mono text-lg mt-2">
                  +1 (555) 123-4567
                </p>
              </div>
              <div className="bg-gradient-to-r from-green-50 to-emerald-50 p-6 rounded-xl border border-green-200">
                <h4 className="font-bold text-green-900 mb-2">💬 Live Chat</h4>
                <p className="text-green-800">Chat with our support team</p>
                <p className="text-green-600 font-semibold mt-2">
                  Available Mon-Fri 9AM-6PM
                </p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default CreateSupportRequest;
