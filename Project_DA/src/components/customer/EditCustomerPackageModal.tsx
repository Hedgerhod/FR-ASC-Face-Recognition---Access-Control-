import React, { useEffect, useState } from "react";
import { FaTimes, FaSave, FaMapMarkerAlt } from "react-icons/fa";
import { MdEdit, MdLocationOn } from "react-icons/md";
import type {
  IDataChildrenBERegisterPackage,
  IUpdateCustomerPackageRequest,
} from "@/types/servicePacket";

interface EditCustomerPackageModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSubmit: (
    customerPackageId: number,
    updateData: IUpdateCustomerPackageRequest
  ) => void;
  packageData: IDataChildrenBERegisterPackage | null;
  loading: boolean;
}

const EditCustomerPackageModal: React.FC<EditCustomerPackageModalProps> = ({
  isOpen,
  onClose,
  onSubmit,
  packageData,
  loading,
}) => {
  const [formData, setFormData] = useState<IUpdateCustomerPackageRequest>({
    locationName: "",
    area: "",
  });

  const [errors, setErrors] = useState<{ [key: string]: string }>({});

  useEffect(() => {
    if (packageData) {
      setFormData({
        locationName: packageData.locationName || "",
        area: packageData.area || "",
      });
      setErrors({});
    }
  }, [packageData]);

  const validateForm = (): boolean => {
    const newErrors: { [key: string]: string } = {};

    if (!formData.locationName?.trim()) {
      newErrors.locationName = "Location name is required";
    } else if (formData.locationName.length > 255) {
      newErrors.locationName = "Location name must not exceed 255 characters";
    }

    if (!formData.area?.trim()) {
      newErrors.area = "Area is required";
    } else if (formData.area.length > 255) {
      newErrors.area = "Area must not exceed 255 characters";
    }

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();

    if (!validateForm() || !packageData) {
      return;
    }

    // Remove undefined values and trim strings
    const cleanFormData = Object.fromEntries(
      Object.entries(formData)
        .filter(([, value]) => value !== undefined && value !== "")
        .map(([key, value]) => [
          key,
          typeof value === "string" ? value.trim() : value,
        ])
    ) as IUpdateCustomerPackageRequest;

    onSubmit(packageData.id, cleanFormData);
  };

  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;

    setFormData((prev) => ({
      ...prev,
      [name]: value,
    }));

    // Clear error when user starts typing
    if (errors[name]) {
      setErrors((prev) => {
        const newErrors = { ...prev };
        delete newErrors[name];
        return newErrors;
      });
    }
  };

  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 bg-black/60 backdrop-blur-sm flex items-center justify-center z-50 p-4">
      <div className="bg-white rounded-3xl shadow-2xl w-full max-w-lg transform transition-all duration-300 scale-100">
        {/* Header with gradient */}
        <div className="relative bg-gradient-to-r from-indigo-600 to-purple-600 rounded-t-3xl p-6 text-white">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-4">
              <div className="p-3 bg-white/20 rounded-2xl backdrop-blur-sm">
                <MdEdit className="w-6 h-6" />
              </div>
              <div>
                <h2 className="text-2xl font-bold">Edit Package Location</h2>
                <p className="text-indigo-100 text-sm">
                  Update your package details
                </p>
              </div>
            </div>
            <button
              onClick={onClose}
              className="p-2 hover:bg-white/20 rounded-xl transition-colors"
              disabled={loading}
            >
              <FaTimes className="w-5 h-5" />
            </button>
          </div>

          {/* Package Info Banner */}
          <div className="mt-4 p-4 bg-white/10 rounded-2xl backdrop-blur-sm">
            <div className="flex items-center justify-between">
              <div>
                <h3 className="font-semibold text-lg">
                  {packageData?.packageName}
                </h3>
                <p className="text-indigo-200 text-sm">
                  Customer: {packageData?.customerName}
                </p>
              </div>
              <div className="text-right">
                <p className="text-2xl font-bold">
                  {packageData?.fee?.toLocaleString()} VND
                </p>
                <p className="text-indigo-200 text-sm">Monthly Fee</p>
              </div>
            </div>
          </div>
        </div>

        {/* Form */}
        <form onSubmit={handleSubmit} className="p-8 space-y-6">
          {/* Location Name */}
          <div className="space-y-2">
            <label className="flex items-center gap-3 text-sm font-semibold text-gray-700">
              <div className="p-2 bg-indigo-100 rounded-lg">
                <MdLocationOn className="w-4 h-4 text-indigo-600" />
              </div>
              Location Name
            </label>
            <input
              type="text"
              name="locationName"
              value={formData.locationName || ""}
              onChange={handleInputChange}
              maxLength={255}
              className={`w-full px-4 py-4 border-2 rounded-2xl focus:ring-4 focus:ring-indigo-500/20 focus:border-indigo-500 transition-all duration-200 bg-gray-50 hover:bg-white ${
                errors.locationName
                  ? "border-red-500 bg-red-50"
                  : "border-gray-200"
              }`}
              placeholder="Enter the location name (e.g., Main Office, Branch A)"
              disabled={loading}
            />
            <div className="flex justify-between items-center">
              {errors.locationName && (
                <p className="text-red-500 text-sm font-medium">
                  {errors.locationName}
                </p>
              )}
              <p className="text-gray-400 text-xs ml-auto">
                {formData.locationName?.length || 0}/255 characters
              </p>
            </div>
          </div>

          {/* Area */}
          <div className="space-y-2">
            <label className="flex items-center gap-3 text-sm font-semibold text-gray-700">
              <div className="p-2 bg-purple-100 rounded-lg">
                <FaMapMarkerAlt className="w-4 h-4 text-purple-600" />
              </div>
              Area
            </label>
            <input
              type="text"
              name="area"
              value={formData.area || ""}
              onChange={handleInputChange}
              maxLength={255}
              className={`w-full px-4 py-4 border-2 rounded-2xl focus:ring-4 focus:ring-purple-500/20 focus:border-purple-500 transition-all duration-200 bg-gray-50 hover:bg-white ${
                errors.area ? "border-red-500 bg-red-50" : "border-gray-200"
              }`}
              placeholder="Enter the area (e.g., Downtown, Industrial Zone)"
              disabled={loading}
            />
            <div className="flex justify-between items-center">
              {errors.area && (
                <p className="text-red-500 text-sm font-medium">
                  {errors.area}
                </p>
              )}
              <p className="text-gray-400 text-xs ml-auto">
                {formData.area?.length || 0}/255 characters
              </p>
            </div>
          </div>

          {/* Actions */}
          <div className="flex items-center gap-4 pt-6">
            <button
              type="button"
              onClick={onClose}
              className="flex-1 px-6 py-4 text-gray-700 bg-gray-100 hover:bg-gray-200 rounded-2xl font-semibold transition-all duration-200 hover:scale-105"
              disabled={loading}
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={loading}
              className="flex-1 px-6 py-4 bg-gradient-to-r from-indigo-600 to-purple-600 hover:from-indigo-700 hover:to-purple-700 text-white rounded-2xl font-semibold flex items-center justify-center gap-3 transition-all duration-200 hover:scale-105 disabled:opacity-50 disabled:cursor-not-allowed disabled:hover:scale-100 shadow-lg hover:shadow-xl"
            >
              {loading ? (
                <>
                  <div className="w-5 h-5 border-2 border-white border-t-transparent rounded-full animate-spin" />
                  Updating...
                </>
              ) : (
                <>
                  <FaSave className="w-4 h-4" />
                  Update Package
                </>
              )}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default EditCustomerPackageModal;
