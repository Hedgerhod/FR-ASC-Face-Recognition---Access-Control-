import React, { useState, useEffect } from "react";
import type { IGroupedPackage } from "@/types/common.type";

interface RegisterPackageForm {
  packageId: number;
  locationName: string;
  area: string;
}

interface RegisterPackageModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSubmit: (data: RegisterPackageForm) => void;
  loading: boolean;
  packages: IGroupedPackage[];
  selectedPackageTypeId?: number;
}

const RegisterPackageModal: React.FC<RegisterPackageModalProps> = ({
  isOpen,
  onClose,
  onSubmit,
  loading,
  packages,
  selectedPackageTypeId,
}) => {
  const [form, setForm] = useState<RegisterPackageForm>({
    packageId: selectedPackageTypeId || 0,
    locationName: "",
    area: "",
  });

  useEffect(() => {
    setForm({
      packageId: selectedPackageTypeId || 0,
      locationName: "",
      area: "",
    });
  }, [isOpen, selectedPackageTypeId]);

  if (!isOpen) return null;

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setForm((prev) => ({
      ...prev,
      [name]: value,
    }));
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (form.packageId && form.locationName && form.area) {
      onSubmit(form);
    }
  };

  // Tìm package tổng được chọn
  const selectedPackage = packages.find(
    (pkg) => pkg.packageTypeId === selectedPackageTypeId
  );

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black bg-opacity-20 backdrop-blur-sm">
      <div className="bg-white rounded-xl shadow-2xl p-8 w-full max-w-lg relative mx-4">
        <button
          className="absolute top-4 right-4 text-gray-400 hover:text-gray-600 text-2xl font-bold"
          onClick={onClose}
          disabled={loading}
        >
          &times;
        </button>
        <h2 className="text-2xl font-bold mb-6 text-gray-800">
          Register Package
        </h2>
        {selectedPackage && (
          <div className="mb-6 p-4 bg-blue-50 rounded-lg border border-blue-200">
            <h3 className="font-semibold text-blue-900 mb-2">
              Selected Package: {selectedPackage.packageName}
            </h3>
            <p className="text-sm text-blue-700">
              Package ID: {selectedPackage.packageTypeId}
            </p>
            <p className="text-sm text-blue-700">
              Max Users: {selectedPackage.maxUsers}
            </p>
          </div>
        )}
        <form onSubmit={handleSubmit} className="space-y-6">
          <div>
            <label className="block text-gray-700 font-medium mb-2">
              Location Name
            </label>
            <input
              type="text"
              name="locationName"
              value={form.locationName}
              onChange={handleChange}
              placeholder="Enter location name..."
              className="w-full border border-gray-300 rounded-lg px-4 py-3 focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-colors"
              required
            />
          </div>
          <div>
            <label className="block text-gray-700 font-medium mb-2">Area</label>
            <input
              type="text"
              name="area"
              value={form.area}
              onChange={handleChange}
              placeholder="Enter area description..."
              className="w-full border border-gray-300 rounded-lg px-4 py-3 focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-colors"
              required
            />
          </div>
          <div className="flex justify-end gap-3 pt-4">
            <button
              type="button"
              className="px-6 py-3 bg-gray-100 text-gray-700 rounded-lg hover:bg-gray-200 transition-colors font-medium"
              onClick={onClose}
              disabled={loading}
            >
              Cancel
            </button>
            <button
              type="submit"
              className="px-6 py-3 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors font-medium disabled:opacity-50"
              disabled={loading || !form.locationName || !form.area}
            >
              {loading ? (
                <span className="flex items-center">
                  <svg
                    className="animate-spin -ml-1 mr-3 h-5 w-5 text-white"
                    xmlns="http://www.w3.org/2000/svg"
                    fill="none"
                    viewBox="0 0 24 24"
                  >
                    <circle
                      className="opacity-25"
                      cx="12"
                      cy="12"
                      r="10"
                      stroke="currentColor"
                      strokeWidth="4"
                    ></circle>
                    <path
                      className="opacity-75"
                      fill="currentColor"
                      d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"
                    ></path>
                  </svg>
                  Registering...
                </span>
              ) : (
                "Register Package"
              )}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default RegisterPackageModal;
