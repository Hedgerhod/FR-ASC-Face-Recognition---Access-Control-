import React, { useState } from "react";
import type { IUser } from "@/types/admin.type";
import UserDetailModal from "@/components/Admin/UserDetailModal";

interface CustomerTableProps {
  customers: IUser[];
  showList: boolean;
  isLoading: boolean;
  pagination?: {
    pageNo: number;
    pageSize: number;
    totalElements: number;
    totalPages: number;
  } | null;
}

const CustomerTable: React.FC<CustomerTableProps> = ({
  customers,
  showList,
  isLoading,
  pagination,
}) => {
  const [selectedCustomer, setSelectedCustomer] = useState<IUser | null>(null);
  const [isModalOpen, setIsModalOpen] = useState(false);

  const handleCustomerClick = (customer: IUser) => {
    setSelectedCustomer(customer);
    setIsModalOpen(true);
  };

  const handleCloseModal = () => {
    setIsModalOpen(false);
    setSelectedCustomer(null);
  };

  if (!showList) {
    return null;
  }

  return (
    <>
      <div className="bg-white shadow-lg rounded-lg overflow-hidden">
        <div className="overflow-x-auto">
          <table className="min-w-full bg-white">
            <thead className="bg-gradient-to-r from-blue-500 to-purple-600 text-white">
              <tr>
                <th className="px-6 py-3 text-center text-xs font-medium uppercase tracking-wider">
                  #
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium uppercase tracking-wider">
                  Customer Info
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium uppercase tracking-wider">
                  Company
                </th>
                <th className="px-6 py-3 text-center text-xs font-medium uppercase tracking-wider">
                  Status
                </th>
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-200">
              {isLoading ? (
                <tr>
                  <td
                    colSpan={4}
                    className="px-6 py-4 whitespace-nowrap text-center"
                  >
                    <div className="flex justify-center items-center">
                      <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-indigo-600"></div>
                      <span className="ml-2 text-gray-600">
                        Loading customers...
                      </span>
                    </div>
                  </td>
                </tr>
              ) : customers.length === 0 ? (
                <tr>
                  <td
                    colSpan={4}
                    className="px-6 py-4 whitespace-nowrap text-center text-gray-500"
                  >
                    No customers found
                  </td>
                </tr>
              ) : (
                <>
                  {customers.map((customer, index) => (
                    <tr
                      key={customer.userID}
                      className="hover:bg-gray-50 cursor-pointer transition-colors duration-150"
                      onClick={() => handleCustomerClick(customer)}
                    >
                      <td className="px-6 py-4 whitespace-nowrap text-center font-medium text-gray-900">
                        {(pagination?.pageNo || 0) *
                          (pagination?.pageSize || 10) +
                          index +
                          1}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap">
                        <div>
                          <div className="text-sm font-medium text-gray-900">
                            {customer.fullName || "N/A"}
                          </div>
                          <div className="text-sm text-gray-500">
                            {customer.email}
                          </div>
                          {customer.phone && (
                            <div className="text-xs text-gray-400">
                              📞 {customer.phone}
                            </div>
                          )}
                        </div>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap">
                        <div>
                          <div className="text-sm font-medium text-gray-900">
                            {customer.companyName || "N/A"}
                          </div>
                          {customer.representativeName && (
                            <div className="text-xs text-gray-500">
                              Rep: {customer.representativeName}
                            </div>
                          )}
                        </div>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-center">
                        <span
                          className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium ${
                            customer.isActive
                              ? "bg-green-100 text-green-800"
                              : "bg-red-100 text-red-800"
                          }`}
                        >
                          {customer.isActive ? "Active" : "Inactive"}
                        </span>
                        {customer.createdAt && (
                          <div className="text-xs text-gray-400 mt-1">
                            {new Date(customer.createdAt).toLocaleDateString(
                              "vi-VN"
                            )}
                          </div>
                        )}
                      </td>
                    </tr>
                  ))}
                </>
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* Customer Detail Modal */}
      <UserDetailModal
        isOpen={isModalOpen}
        user={selectedCustomer}
        onClose={handleCloseModal}
      />
    </>
  );
};

export default CustomerTable;
