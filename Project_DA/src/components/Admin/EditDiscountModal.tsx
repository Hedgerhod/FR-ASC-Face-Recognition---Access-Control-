import React, { useEffect, useState } from "react";
import type {
  DiscountCodeResponseDTO,
  DiscountCodeUpdateDTO,
} from "@/types/discount.type";
import {
  FaTimes,
  FaSave,
  FaPercent,
  FaMoneyBillWave,
  FaCalendarAlt,
  FaInfoCircle,
} from "react-icons/fa";
import { MdEdit } from "react-icons/md";

interface EditDiscountModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSubmit: (id: number, data: DiscountCodeUpdateDTO) => void;
  discountCode: DiscountCodeResponseDTO | null;
  loading: boolean;
}

const EditDiscountModal: React.FC<EditDiscountModalProps> = ({
  isOpen,
  onClose,
  onSubmit,
  discountCode,
  loading,
}) => {
  const [formData, setFormData] = useState<DiscountCodeUpdateDTO>({
    code: "",
    description: "",
    discountType: "PERCENTAGE",
    discountValue: 0,
    maxUsage: undefined,
    expiryDate: "",
  });

  useEffect(() => {
    if (discountCode) {
      setFormData({
        code: discountCode.code,
        description: discountCode.description || "",
        discountType: discountCode.discountType,
        discountValue: discountCode.discountValue,
        maxUsage: discountCode.maxUsage,
        expiryDate: discountCode.expiryDate || "",
      });
    }
  }, [discountCode]);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (discountCode) {
      onSubmit(discountCode.id, formData);
    }
  };

  const handleInputChange = (
    e: React.ChangeEvent<
      HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement
    >
  ) => {
    const { name, value } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]:
        name === "discountValue" || name === "maxUsage" ? Number(value) : value,
    }));
  };

  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 backdrop-blur-sm flex items-center justify-center z-50 outline-none">
      <div className="bg-white rounded-xl shadow-2xl w-full max-w-md mx-auto border border-gray-200">
        {/* Header */}
        <div className="flex items-center justify-between p-6 border-b border-gray-200">
          <div className="flex items-center space-x-3">
            <div className="p-2 bg-blue-100 rounded-lg">
              <MdEdit className="w-5 h-5 text-blue-600" />
            </div>
            <div>
              <h2 className="text-xl font-semibold text-gray-900">
                Edit Discount Code
              </h2>
              <p className="text-sm text-gray-500">
                Update discount code information
              </p>
            </div>
          </div>
          <button
            onClick={onClose}
            className="p-2 text-gray-400 hover:text-gray-600 hover:bg-gray-100 rounded-lg transition-colors"
          >
            <FaTimes className="w-5 h-5" />
          </button>
        </div>

        {/* Form */}
        <form onSubmit={handleSubmit} className="p-6 space-y-6">
          {/* Code Field */}
          <div>
            <label
              htmlFor="code"
              className="block text-sm font-medium text-gray-700 mb-2"
            >
              <div className="flex items-center space-x-2">
                <span className="w-2 h-2 bg-blue-500 rounded-full"></span>
                Discount Code *
              </div>
            </label>
            <input
              type="text"
              id="code"
              name="code"
              value={formData.code}
              onChange={handleInputChange}
              required
              className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-colors"
              placeholder="Enter discount code"
            />
          </div>

          {/* Description Field */}
          <div>
            <label
              htmlFor="description"
              className="block text-sm font-medium text-gray-700 mb-2"
            >
              <div className="flex items-center space-x-2">
                <FaInfoCircle className="w-4 h-4 text-gray-400" />
                <span>Description</span>
              </div>
            </label>
            <textarea
              id="description"
              name="description"
              value={formData.description}
              onChange={handleInputChange}
              rows={3}
              className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-colors resize-none"
              placeholder="Enter description (optional)"
            />
          </div>

          {/* Discount Type and Value Row */}
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label
                htmlFor="discountType"
                className="block text-sm font-medium text-gray-700 mb-2"
              >
                <div className="flex items-center space-x-2">
                  <span className="w-2 h-2 bg-green-500 rounded-full"></span>
                  Discount Type *
                </div>
              </label>
              <select
                id="discountType"
                name="discountType"
                value={formData.discountType}
                onChange={handleInputChange}
                required
                className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-colors"
              >
                <option value="PERCENTAGE">Percentage</option>
                <option value="FIXED">Fixed Amount</option>
              </select>
            </div>

            <div>
              <label
                htmlFor="discountValue"
                className="block text-sm font-medium text-gray-700 mb-2"
              >
                <div className="flex items-center space-x-2">
                  {formData.discountType === "PERCENTAGE" ? (
                    <FaPercent className="w-4 h-4 text-blue-500" />
                  ) : (
                    <FaMoneyBillWave className="w-4 h-4 text-green-500" />
                  )}
                  <span>Value *</span>
                </div>
              </label>
              <input
                type="number"
                id="discountValue"
                name="discountValue"
                value={formData.discountValue}
                onChange={handleInputChange}
                required
                min="0"
                step={formData.discountType === "PERCENTAGE" ? "1" : "1000"}
                className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-colors"
                placeholder={
                  formData.discountType === "PERCENTAGE"
                    ? "Enter percentage"
                    : "Enter amount"
                }
              />
            </div>
          </div>

          {/* Max Usage and Expiry Date Row */}
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label
                htmlFor="maxUsage"
                className="block text-sm font-medium text-gray-700 mb-2"
              >
                <div className="flex items-center space-x-2">
                  <span className="w-2 h-2 bg-purple-500 rounded-full"></span>
                  Max Usage
                </div>
              </label>
              <input
                type="number"
                id="maxUsage"
                name="maxUsage"
                value={formData.maxUsage || ""}
                onChange={handleInputChange}
                min="1"
                className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-colors"
                placeholder="Enter max usage (optional)"
              />
            </div>

            <div>
              <label
                htmlFor="expiryDate"
                className="block text-sm font-medium text-gray-700 mb-2"
              >
                <div className="flex items-center space-x-2">
                  <FaCalendarAlt className="w-4 h-4 text-orange-500" />
                  <span>Expiry Date</span>
                </div>
              </label>
              <input
                type="date"
                id="expiryDate"
                name="expiryDate"
                value={formData.expiryDate}
                onChange={handleInputChange}
                className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-colors"
              />
            </div>
          </div>

          {/* Action Buttons */}
          <div className="flex justify-end space-x-3 pt-6 border-t border-gray-200">
            <button
              type="button"
              onClick={onClose}
              className="px-6 py-3 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200 transition-colors font-medium"
              disabled={loading}
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={loading}
              className="px-6 py-3 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors font-medium disabled:opacity-50 disabled:cursor-not-allowed flex items-center space-x-2"
            >
              {loading ? (
                <>
                  <div className="animate-spin rounded-full h-4 w-4 border-b-2 border-white"></div>
                  <span>Updating...</span>
                </>
              ) : (
                <>
                  <FaSave className="w-4 h-4" />
                  <span>Update</span>
                </>
              )}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default EditDiscountModal;
