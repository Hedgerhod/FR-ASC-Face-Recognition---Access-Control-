import React, { useState } from "react";
import type { DiscountCodeResponseDTO } from "@/types/discount.type";
import {
  FaToggleOn,
  FaToggleOff,
  FaEye,
  FaEyeSlash,
  FaTimes,
  FaExclamationTriangle,
} from "react-icons/fa";
import { MdEdit, MdDelete } from "react-icons/md";

interface DiscountTableProps {
  discountCodes: DiscountCodeResponseDTO[];
  onToggleStatus: (id: number, active: boolean) => void;
  onEdit: (discountCode: DiscountCodeResponseDTO) => void;
  onDelete: (id: number) => void;
  showList: boolean;
  isLoading: boolean;
  onViewAll: () => void;
  onHide: () => void;
}

const DiscountTable: React.FC<DiscountTableProps> = ({
  discountCodes,
  onToggleStatus,
  onEdit,
  onDelete,
  showList,
  isLoading,
}) => {
  const [deleteConfirm, setDeleteConfirm] = useState<{
    show: boolean;
    id: number | null;
    code: string;
  }>({
    show: false,
    id: null,
    code: "",
  });

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString("en-GB");
  };

  const formatCurrency = (value: number) => {
    return new Intl.NumberFormat("en-US", {
      style: "currency",
      currency: "VND",
      minimumFractionDigits: 0,
    }).format(value);
  };

  const handleDelete = (id: number, code: string) => {
    setDeleteConfirm({ show: true, id, code });
  };

  const confirmDelete = () => {
    if (deleteConfirm.id) {
      onDelete(deleteConfirm.id);
      setDeleteConfirm({ show: false, id: null, code: "" });
    }
  };

  const cancelDelete = () => {
    setDeleteConfirm({ show: false, id: null, code: "" });
  };

  return (
    <>
      <div className="overflow-x-auto">
        <table className="min-w-full bg-white border border-gray-200 rounded-lg shadow-sm">
          <thead className="bg-gradient-to-r from-blue-50 to-indigo-50">
            <tr>
              <th className="px-6 py-4 text-center text-xs font-semibold text-gray-600 uppercase tracking-wider">
                #
              </th>
              <th className="px-6 py-4 text-left text-xs font-semibold text-gray-600 uppercase tracking-wider">
                Code
              </th>
              <th className="px-6 py-4 text-left text-xs font-semibold text-gray-600 uppercase tracking-wider">
                Description
              </th>
              <th className="px-6 py-4 text-center text-xs font-semibold text-gray-600 uppercase tracking-wider">
                Type
              </th>
              <th className="px-6 py-4 text-center text-xs font-semibold text-gray-600 uppercase tracking-wider">
                Value
              </th>
              <th className="px-6 py-4 text-center text-xs font-semibold text-gray-600 uppercase tracking-wider">
                Usage
              </th>
              <th className="px-6 py-4 text-center text-xs font-semibold text-gray-600 uppercase tracking-wider">
                Expiry
              </th>
              <th className="px-6 py-4 text-center text-xs font-semibold text-gray-600 uppercase tracking-wider">
                Status
              </th>
              <th className="px-6 py-4 text-center text-xs font-semibold text-gray-600 uppercase tracking-wider">
                Actions
              </th>
            </tr>
          </thead>
          <tbody className="bg-white divide-y divide-gray-100">
            {!showList ? (
              <tr>
                <td
                  colSpan={9}
                  className="py-12 text-center text-gray-500 text-base"
                >
                  <div className="flex flex-col items-center">
                    <FaEye className="w-8 h-8 text-gray-300 mb-2" />
                    <p>No discount codes loaded yet.</p>
                    <p className="text-sm text-gray-400">
                      Click "View All" to see the list
                    </p>
                  </div>
                </td>
              </tr>
            ) : isLoading ? (
              <tr>
                <td
                  colSpan={9}
                  className="py-12 text-center text-gray-500 text-base"
                >
                  <div className="flex flex-col items-center">
                    <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600 mb-2"></div>
                    <p>Loading discount codes...</p>
                  </div>
                </td>
              </tr>
            ) : discountCodes.length === 0 ? (
              <tr>
                <td
                  colSpan={9}
                  className="py-12 text-center text-gray-500 text-base"
                >
                  <div className="flex flex-col items-center">
                    <FaEyeSlash className="w-8 h-8 text-gray-300 mb-2" />
                    <p>No discount codes found.</p>
                    <p className="text-sm text-gray-400">
                      Create your first discount code
                    </p>
                  </div>
                </td>
              </tr>
            ) : (
              <React.Fragment>
                {discountCodes.map((discount, index) => (
                  <tr
                    key={discount.id}
                    className="hover:bg-gray-50 transition-colors duration-150"
                  >
                    <td className="px-6 py-4 whitespace-nowrap text-center font-medium text-gray-900">
                      {index + 1}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="flex items-center">
                        <span className="font-mono font-semibold text-gray-900 bg-gray-100 px-2 py-1 rounded text-sm">
                          {discount.code}
                        </span>
                      </div>
                    </td>
                    <td className="px-6 py-4 max-w-xs">
                      <div
                        className="text-gray-700 truncate"
                        title={discount.description || ""}
                      >
                        {discount.description || (
                          <span className="text-gray-400 italic">
                            No description
                          </span>
                        )}
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-center">
                      <span
                        className={`inline-flex items-center px-3 py-1 rounded-full text-xs font-medium ${
                          discount.discountType === "PERCENTAGE"
                            ? "bg-blue-100 text-blue-800 border border-blue-200"
                            : "bg-green-100 text-green-800 border border-green-200"
                        }`}
                      >
                        {discount.discountType === "PERCENTAGE" ? (
                          <>
                            <span className="w-2 h-2 bg-blue-500 rounded-full mr-2"></span>
                            Percentage
                          </>
                        ) : (
                          <>
                            <span className="w-2 h-2 bg-green-500 rounded-full mr-2"></span>
                            Fixed
                          </>
                        )}
                      </span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-center">
                      <span className="font-semibold text-gray-900">
                        {discount.discountType === "PERCENTAGE"
                          ? `${discount.discountValue}%`
                          : formatCurrency(discount.discountValue)}
                      </span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-center">
                      <div className="flex items-center justify-center">
                        <span className="text-sm text-gray-600">
                          {discount.usedCount}
                        </span>
                        <span className="mx-1 text-gray-400">/</span>
                        <span className="text-sm font-medium text-gray-900">
                          {discount.maxUsage || "∞"}
                        </span>
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-center">
                      <span className="text-sm text-gray-600">
                        {discount.expiryDate ? (
                          formatDate(discount.expiryDate)
                        ) : (
                          <span className="text-gray-400 italic">
                            No expiry
                          </span>
                        )}
                      </span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-center">
                      <span
                        className={`inline-flex items-center px-3 py-1 rounded-full text-xs font-medium ${
                          discount.isActive
                            ? "bg-green-100 text-green-800 border border-green-200"
                            : "bg-red-100 text-red-800 border border-red-200"
                        }`}
                      >
                        {discount.isActive ? (
                          <>
                            <span className="w-2 h-2 bg-green-500 rounded-full mr-2"></span>
                            Active
                          </>
                        ) : (
                          <>
                            <span className="w-2 h-2 bg-red-500 rounded-full mr-2"></span>
                            Inactive
                          </>
                        )}
                      </span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-center">
                      <div className="flex items-center justify-center space-x-1">
                        <button
                          onClick={() => onEdit(discount)}
                          className="p-2 text-blue-600 hover:text-blue-800 hover:bg-blue-50 rounded-lg transition-colors duration-150"
                          title="Edit discount code"
                        >
                          <MdEdit className="w-4 h-4" />
                        </button>
                        <button
                          onClick={() =>
                            handleDelete(discount.id, discount.code)
                          }
                          className="p-2 text-red-600 hover:text-red-800 hover:bg-red-50 rounded-lg transition-colors duration-150"
                          title="Delete discount code"
                        >
                          <MdDelete className="w-4 h-4" />
                        </button>
                        <button
                          onClick={() =>
                            onToggleStatus(discount.id, !discount.isActive)
                          }
                          className={`p-2 rounded-lg transition-colors duration-150 ${
                            discount.isActive
                              ? "text-orange-600 hover:text-orange-800 hover:bg-orange-50"
                              : "text-green-600 hover:text-green-800 hover:bg-green-50"
                          }`}
                          title={discount.isActive ? "Deactivate" : "Activate"}
                        >
                          {discount.isActive ? (
                            <FaToggleOff className="w-4 h-4" />
                          ) : (
                            <FaToggleOn className="w-4 h-4" />
                          )}
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </React.Fragment>
            )}
          </tbody>
        </table>
      </div>

      {/* Delete Confirmation Modal */}
      {deleteConfirm.show && (
        <div className="fixed inset-0 backdrop-blur-sm flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-xl shadow-2xl w-full max-w-md mx-auto border border-gray-200">
            <div className="flex items-center justify-between p-6 border-b border-gray-200">
              <div className="flex items-center space-x-3">
                <div className="p-2 bg-red-100 rounded-lg">
                  <FaExclamationTriangle className="w-5 h-5 text-red-600" />
                </div>
                <div>
                  <h2 className="text-xl font-semibold text-gray-900">
                    Confirm Delete
                  </h2>
                  <p className="text-sm text-gray-500">
                    This action cannot be undone
                  </p>
                </div>
              </div>
              <button
                onClick={cancelDelete}
                className="p-2 text-gray-400 hover:text-gray-600 hover:bg-gray-100 rounded-lg transition-colors"
              >
                <FaTimes className="w-5 h-5" />
              </button>
            </div>

            <div className="p-6">
              <div className="mb-6">
                <p className="text-gray-700 mb-2">
                  Are you sure you want to delete this discount code?
                </p>
                <div className="bg-gray-50 rounded-lg p-3">
                  <span className="font-mono font-semibold text-gray-900">
                    {deleteConfirm.code}
                  </span>
                </div>
              </div>

              <div className="flex justify-end space-x-3">
                <button
                  onClick={cancelDelete}
                  className="px-6 py-3 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200 transition-colors font-medium"
                >
                  Cancel
                </button>
                <button
                  onClick={confirmDelete}
                  className="px-6 py-3 bg-red-600 text-white rounded-lg hover:bg-red-700 transition-colors font-medium flex items-center space-x-2"
                >
                  <MdDelete className="w-4 h-4" />
                  <span>Delete</span>
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </>
  );
};

export default DiscountTable;
