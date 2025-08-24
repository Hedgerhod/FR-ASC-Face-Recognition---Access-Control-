import React, { useEffect, useState } from "react";
import { FaTimes, FaSave, FaUsers, FaEye } from "react-icons/fa";
import { MdEdit } from "react-icons/md";
import type { IGroupedPackage } from "@/types/common.type";

interface EditPackageModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSubmit: (
    packageTypeId: number,
    updateData: {
      packageName?: string;
      maxUsers?: number;
      maxFacesScansPerMonth?: number;
      packages?: Array<{
        id?: number; // Optional for new packages
        durationMonths: number;
        fee: number;
        status: string;
      }>;
    }
  ) => void;
  packageData: IGroupedPackage | null;
  loading: boolean;
}

const EditPackageModal: React.FC<EditPackageModalProps> = ({
  isOpen,
  onClose,
  onSubmit,
  packageData,
  loading,
}) => {
  const [formData, setFormData] = useState({
    packageName: "",
    maxUsers: 0,
    maxFacesScansPerMonth: 0,
    packages: [] as Array<{
      id?: number; // Optional for new packages
      durationMonths: number;
      fee: number;
      status: string;
    }>,
  });

  useEffect(() => {
    if (packageData) {
      setFormData({
        packageName: packageData.packageName || "",
        maxUsers: packageData.maxUsers || 0,
        maxFacesScansPerMonth: packageData.maxFacesScansPerMonth || 0,
        packages: packageData.options.map((option) => ({
          id: option.id, // Existing packages have id
          durationMonths: option.durationMonths,
          fee: option.fee,
          status: option.status,
        })),
      });
    }
  }, [packageData]);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (packageData) {
      // Filter packages: existing ones with id, new ones without id
      const existingPackages = formData.packages.filter(
        (pkg) => pkg.id !== undefined
      );
      const newPackages = formData.packages.filter(
        (pkg) => pkg.id === undefined
      );

      const updateData = {
        ...formData,
        packages: [...existingPackages, ...newPackages],
      };

      onSubmit(packageData.packageTypeId, updateData);
    }
  };

  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]:
        name === "maxUsers" || name === "maxFacesScansPerMonth"
          ? parseInt(value) || 0
          : value,
    }));
  };

  const handlePackageChange = (
    index: number,
    field: string,
    value: string | number
  ) => {
    setFormData((prev) => ({
      ...prev,
      packages: prev.packages.map((pkg, i) =>
        i === index
          ? {
              ...pkg,
              [field]:
                field === "durationMonths" || field === "fee"
                  ? parseInt(value as string) || 0
                  : value,
            }
          : pkg
      ),
    }));
  };

  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 backdrop-blur-sm flex items-center justify-center z-50 outline-none">
      <div className="bg-white rounded-xl shadow-2xl w-full max-w-4xl mx-auto border border-gray-200 max-h-[90vh] overflow-y-auto">
        {/* Header */}
        <div className="flex items-center justify-between p-6 border-b border-gray-200">
          <div className="flex items-center space-x-3">
            <div className="p-2 bg-blue-100 rounded-lg">
              <MdEdit className="w-5 h-5 text-blue-600" />
            </div>
            <div>
              <h2 className="text-xl font-semibold text-gray-900">
                Edit Package Type
              </h2>
              <p className="text-sm text-gray-500">
                Update package type information and options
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
          {/* Package Type Details */}
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Package Name
              </label>
              <input
                type="text"
                name="packageName"
                value={formData.packageName}
                onChange={handleInputChange}
                className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-colors"
                placeholder="Enter package name"
                required
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Max Users
              </label>
              <div className="relative">
                <FaUsers className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 w-4 h-4" />
                <input
                  type="number"
                  name="maxUsers"
                  value={formData.maxUsers}
                  onChange={handleInputChange}
                  className="w-full pl-10 pr-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-colors"
                  placeholder="Enter max users"
                  min="1"
                  required
                />
              </div>
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Max Face Scans Per Month
              </label>
              <div className="relative">
                <FaEye className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 w-4 h-4" />
                <input
                  type="number"
                  name="maxFacesScansPerMonth"
                  value={formData.maxFacesScansPerMonth}
                  onChange={handleInputChange}
                  className="w-full pl-10 pr-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-colors"
                  placeholder="Enter max face scans"
                  min="1"
                  required
                />
              </div>
            </div>
          </div>

          {/* Package Options */}
          <div className="mt-8">
            <div className="flex items-center justify-between mb-2">
              <h3 className="text-lg font-semibold text-gray-800">
                Package Options
              </h3>
              <button
                type="button"
                className="px-4 py-2 bg-blue-500 text-white rounded hover:bg-blue-600"
                onClick={() =>
                  setFormData((prev) => ({
                    ...prev,
                    packages: [
                      ...prev.packages,
                      {
                        // No id for new packages
                        durationMonths: 1,
                        fee: 0,
                        status: "ACTIVE",
                      },
                    ],
                  }))
                }
              >
                + Add Option
              </button>
            </div>
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6 mt-4">
              {formData.packages.map((option, idx) => {
                const isNew = option.id === undefined;
                return (
                  <div
                    key={option.id || `new-${idx}`}
                    className="bg-white border border-blue-200 rounded-xl shadow-md p-6 flex flex-col gap-3 hover:shadow-lg transition-all relative"
                  >
                    {isNew && (
                      <button
                        type="button"
                        className="absolute top-2 right-2 text-red-500 hover:text-white hover:bg-red-500 border border-red-200 rounded-full w-7 h-7 flex items-center justify-center transition-colors duration-150 font-bold shadow-sm z-10"
                        onClick={() =>
                          setFormData((prev) => ({
                            ...prev,
                            packages: prev.packages.filter((_, i) => i !== idx),
                          }))
                        }
                        title="Remove this option"
                      >
                        ✕
                      </button>
                    )}
                    <div className="flex items-center gap-2 mb-2">
                      <span className="inline-block w-2 h-2 rounded-full bg-blue-500"></span>
                      <span className="font-semibold text-blue-700">
                        Option {idx + 1}
                      </span>
                    </div>
                    <div>
                      <label className="block text-xs font-semibold text-gray-700 mb-1">
                        Duration (months)
                      </label>
                      <input
                        type="number"
                        value={option.durationMonths}
                        min={1}
                        onChange={(e) =>
                          handlePackageChange(
                            idx,
                            "durationMonths",
                            e.target.value
                          )
                        }
                        className="w-full border border-blue-300 rounded px-2 py-1 focus:ring-2 focus:ring-blue-200"
                      />
                    </div>
                    <div>
                      <label className="block text-xs font-semibold text-gray-700 mb-1">
                        Fee (VND)
                      </label>
                      <input
                        type="number"
                        value={option.fee}
                        min={0}
                        onChange={(e) =>
                          handlePackageChange(idx, "fee", e.target.value)
                        }
                        className="w-full border border-blue-300 rounded px-2 py-1 focus:ring-2 focus:ring-blue-200"
                      />
                    </div>
                    <div>
                      <label className="block text-xs font-semibold text-gray-700 mb-1">
                        Status
                      </label>
                      <input
                        type="text"
                        value={option.status}
                        onChange={(e) =>
                          handlePackageChange(idx, "status", e.target.value)
                        }
                        className="w-full border border-blue-300 rounded px-2 py-1 focus:ring-2 focus:ring-blue-200"
                      />
                    </div>
                  </div>
                );
              })}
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
                  <span>Update Package</span>
                </>
              )}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default EditPackageModal;
