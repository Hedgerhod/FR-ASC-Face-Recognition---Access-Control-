import React, { useState } from "react";
import { useDispatch, useSelector } from "react-redux";
import { toast } from "react-toastify";
import {
  handleActivateUserThunk,
  handleDeactivateUserThunk,
  handleGetUserListThunk,
} from "@/pages/AdminPage/Admin.thunk";
import type { AppDispatch } from "@/store/store";
import type { IUser } from "@/types/admin.type";
import { selectAdminPagination } from "@/pages/AdminPage/Admin.slice";
import UserDetailModal from "./UserDetailModal";

interface UserTableProps {
  users: IUser[];
  showList: boolean;
  isLoading: boolean;
  onViewAll: () => void;
  onHide: () => void;
}

interface ThunkError {
  general?: string[];
}

const UserTable: React.FC<UserTableProps> = ({
  users,
  showList,
  isLoading,
}) => {
  const dispatch = useDispatch<AppDispatch>();
  const pagination = useSelector(selectAdminPagination);
  const [selectedUser, setSelectedUser] = useState<IUser | null>(null);
  const [isModalOpen, setIsModalOpen] = useState(false);

  const refetchUserList = () => {
    if (pagination) {
      dispatch(
        handleGetUserListThunk({
          page: pagination.pageNo,
          size: pagination.pageSize,
        })
      );
    }
  };

  const handleActivateUser = async (userId: string) => {
    try {
      await dispatch(handleActivateUserThunk(userId)).unwrap();
      refetchUserList();
    } catch (error: unknown) {
      const thunkError = error as ThunkError;
      toast.error(
        thunkError?.general?.[0] || "An error occurred, please try again."
      );
    }
  };

  const handleDeactivateUser = async (userId: string) => {
    try {
      await dispatch(handleDeactivateUserThunk(userId)).unwrap();
      refetchUserList();
    } catch (error: unknown) {
      const thunkError = error as ThunkError;
      toast.error(
        thunkError?.general?.[0] || "An error occurred, please try again."
      );
    }
  };

  const handleUserClick = (user: IUser) => {
    setSelectedUser(user);
    setIsModalOpen(true);
  };

  const handleCloseModal = () => {
    setIsModalOpen(false);
    setSelectedUser(null);
  };

  return (
    <>
      <div className="overflow-x-auto">
        <table className="min-w-full divide-y divide-gray-200">
          <thead className="bg-gray-50">
            <tr>
              <th className="px-6 py-3 text-center text-xs font-medium text-gray-500 uppercase tracking-wider">
                STT
              </th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                User Information
              </th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                Role
              </th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                Status
              </th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                Actions
              </th>
            </tr>
          </thead>
          <tbody className="bg-white divide-y divide-gray-200">
            {!showList ? (
              <tr>
                <td
                  colSpan={5}
                  className="py-10 text-center text-gray-500 text-base"
                >
                  Click View All to display the list of users.
                </td>
              </tr>
            ) : isLoading ? (
              <tr>
                <td
                  colSpan={5}
                  className="py-10 text-center text-gray-500 text-base"
                >
                  Loading...
                </td>
              </tr>
            ) : users.length === 0 ? (
              <tr>
                <td
                  colSpan={5}
                  className="py-10 text-center text-gray-500 text-base"
                >
                  No users found.
                </td>
              </tr>
            ) : (
              <React.Fragment>
                {users.map((user, index) => (
                  <tr
                    key={user.userID}
                    className="hover:bg-gray-50 cursor-pointer"
                    onClick={() => handleUserClick(user)}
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
                          {user.fullName || "N/A"}
                        </div>
                        <div className="text-sm text-gray-500">
                          {user.email}
                        </div>
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-blue-100 text-blue-800">
                        {user.roleName || "N/A"}
                      </span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span
                        className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium ${
                          user.isActive
                            ? "bg-green-100 text-green-800"
                            : "bg-red-100 text-red-800"
                        }`}
                      >
                        {user.isActive === null
                          ? "Undefined"
                          : user.isActive
                          ? "Active"
                          : "Inactive"}
                      </span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm font-medium">
                      {user.isActive ? (
                        <button
                          onClick={(e) => {
                            e.stopPropagation();
                            handleDeactivateUser(user.userID);
                          }}
                          className="text-red-600 hover:text-red-900 mr-3"
                        >
                          Deactivate
                        </button>
                      ) : (
                        <button
                          onClick={(e) => {
                            e.stopPropagation();
                            handleActivateUser(user.userID);
                          }}
                          className="text-green-600 hover:text-green-900 mr-3"
                        >
                          Activate
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </React.Fragment>
            )}
          </tbody>
        </table>
      </div>

      <UserDetailModal
        user={selectedUser}
        isOpen={isModalOpen}
        onClose={handleCloseModal}
      />
    </>
  );
};

export default UserTable;
