import React, { useState } from "react";
import type { DiscountCodeCreateDTO } from "@/types/discount.type";

interface CreateDiscountModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSubmit: (discountData: DiscountCodeCreateDTO) => void;
  loading?: boolean;
}

const CreateDiscountModal: React.FC<CreateDiscountModalProps> = ({
  isOpen,
  onClose,
  onSubmit,
  loading = false,
}) => {
  const [formData, setFormData] = useState<DiscountCodeCreateDTO>({
    code: "",
    description: "",
    discountType: "PERCENTAGE",
    discountValue: 0,
    maxUsage: undefined,
    expiryDate: "",
  });

  const [errors, setErrors] = useState<Record<string, string>>({});
  const [isBackdropMouseDown, setIsBackdropMouseDown] = useState(false);

  const validateForm = () => {
    const newErrors: Record<string, string> = {};

    if (!formData.code.trim()) {
      newErrors.code = "Discount code is required";
    } else if (formData.code.length < 3) {
      newErrors.code = "Discount code must be at least 3 characters";
    } else if (!/^[A-Za-z0-9_-]+$/.test(formData.code)) {
      newErrors.code =
        "Discount code can only contain letters, numbers, underscores, and hyphens";
    }

    if (!formData.discountValue || formData.discountValue <= 0) {
      newErrors.discountValue = "Discount value must be greater than 0";
    }

    if (
      formData.discountType === "PERCENTAGE" &&
      formData.discountValue > 100
    ) {
      newErrors.discountValue = "Percentage discount cannot exceed 100%";
    }

    if (formData.maxUsage !== undefined && formData.maxUsage <= 0) {
      newErrors.maxUsage = "Max usage must be greater than 0";
    }

    if (formData.expiryDate && new Date(formData.expiryDate) <= new Date()) {
      newErrors.expiryDate = "Expiry date must be in the future";
    }

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (validateForm()) {
      const submitData = {
        ...formData,
        maxUsage: formData.maxUsage || undefined,
        expiryDate: formData.expiryDate || undefined,
      };
      onSubmit(submitData);
    }
  };

  const handleInputChange = (
    field: keyof DiscountCodeCreateDTO,
    value: string | number | undefined
  ) => {
    setFormData((prev) => ({
      ...prev,
      [field]: value,
    }));

    // Clear error when user starts typing
    if (errors[field]) {
      setErrors((prev) => ({
        ...prev,
        [field]: "",
      }));
    }
  };

  if (!isOpen) return null;

  const handleOverlayMouseDown = (e: React.MouseEvent<HTMLDivElement>) => {
    setIsBackdropMouseDown(e.target === e.currentTarget);
  };
  const handleOverlayMouseUp = (e: React.MouseEvent<HTMLDivElement>) => {
    if (e.target === e.currentTarget && isBackdropMouseDown) {
      onClose();
    }
    setIsBackdropMouseDown(false);
  };

  return (
    <div
      className="fixed inset-0 bg-black/30 backdrop-blur-sm flex items-center justify-center z-50"
      tabIndex={-1}
      onMouseDown={handleOverlayMouseDown}
      onMouseUp={handleOverlayMouseUp}
    >
      <div className="bg-white rounded-lg shadow-xl transform transition-all sm:max-w-lg w-full p-6 relative">
        <button
          className="absolute top-2 right-2 text-gray-400 hover:text-gray-700 text-xl font-bold"
          onClick={onClose}
          aria-label="Close"
          disabled={loading}
        >
          ×
        </button>
        <h3
          className="text-lg leading-6 font-medium text-gray-900 mb-6 text-center outline-none select-none"
          tabIndex={-1}
        >
          Create New Discount Code
        </h3>

        <form onSubmit={handleSubmit} className="space-y-4">
          {/* Discount Code */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Discount Code *
            </label>
            <input
              type="text"
              value={formData.code}
              onChange={(e) =>
                handleInputChange("code", e.target.value.toUpperCase())
              }
              className={`w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-indigo-500 ${
                errors.code ? "border-red-500" : "border-gray-300"
              }`}
              placeholder="E.g. SALE2024"
              disabled={loading}
            />
            {errors.code && (
              <p className="text-red-500 text-xs mt-1">{errors.code}</p>
            )}
          </div>

          {/* Description */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Description
            </label>
            <textarea
              value={formData.description}
              onChange={(e) => handleInputChange("description", e.target.value)}
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-indigo-500"
              placeholder="Description about the discount code"
              rows={2}
              disabled={loading}
            />
          </div>

          {/* Discount Type */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Discount Type *
            </label>
            <select
              value={formData.discountType}
              onChange={(e) =>
                handleInputChange("discountType", e.target.value)
              }
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-indigo-500"
              disabled={loading}
            >
              <option value="PERCENTAGE">Percentage (%)</option>
              <option value="FIXED">Fixed Amount (VND)</option>
            </select>
          </div>

          {/* Discount Value */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Discount Value *
            </label>
            <input
              type="number"
              value={formData.discountValue}
              onChange={(e) =>
                handleInputChange(
                  "discountValue",
                  parseFloat(e.target.value) || 0
                )
              }
              className={`w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-indigo-500 ${
                errors.discountValue ? "border-red-500" : "border-gray-300"
              }`}
              placeholder={
                formData.discountType === "PERCENTAGE"
                  ? "E.g. 10"
                  : "E.g. 50000"
              }
              min="0"
              step={formData.discountType === "PERCENTAGE" ? "1" : "1000"}
              disabled={loading}
            />
            {errors.discountValue && (
              <p className="text-red-500 text-xs mt-1">
                {errors.discountValue}
              </p>
            )}
          </div>

          {/* Max Usage */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Max Usage
            </label>
            <input
              type="number"
              value={formData.maxUsage || ""}
              onChange={(e) =>
                handleInputChange(
                  "maxUsage",
                  e.target.value ? parseInt(e.target.value) : undefined
                )
              }
              className={`w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-indigo-500 ${
                errors.maxUsage ? "border-red-500" : "border-gray-300"
              }`}
              placeholder="Leave blank for unlimited"
              min="1"
              disabled={loading}
            />
            {errors.maxUsage && (
              <p className="text-red-500 text-xs mt-1">{errors.maxUsage}</p>
            )}
          </div>

          {/* Expiry Date */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Expiry Date
            </label>
            <input
              type="date"
              value={formData.expiryDate}
              onChange={(e) => handleInputChange("expiryDate", e.target.value)}
              className={`w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-indigo-500 ${
                errors.expiryDate ? "border-red-500" : "border-gray-300"
              }`}
              min={new Date().toISOString().split("T")[0]}
              disabled={loading}
            />
            {errors.expiryDate && (
              <p className="text-red-500 text-xs mt-1">{errors.expiryDate}</p>
            )}
          </div>

          {/* Buttons */}
          <div className="flex justify-end space-x-3 pt-4">
            <button
              type="button"
              onClick={onClose}
              className="px-4 py-2 text-gray-700 bg-gray-200 rounded-md hover:bg-gray-300 transition-colors"
              disabled={loading}
            >
              Cancel
            </button>
            <button
              type="submit"
              className="px-4 py-2 bg-indigo-600 text-white rounded-md hover:bg-indigo-700 transition-colors disabled:opacity-50"
              disabled={loading}
            >
              {loading ? "Creating..." : "Create Discount Code"}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default CreateDiscountModal;
