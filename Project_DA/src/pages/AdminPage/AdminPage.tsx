import React, { useEffect, useState } from "react";
import { useDispatch, useSelector } from "react-redux";
import { toast } from "react-toastify";
import { FaFileExcel, FaUserPlus, FaEye, FaEyeSlash } from "react-icons/fa";
import {
    selectAdminUsers,
    selectAdminLoading,
    selectAdminError,
    selectAdminMessage,
    clearAdminMessage,
    selectAdminPagination,
} from "./Admin.slice";
import { handleGetUserListThunk, handleExportExcelThunk } from "./Admin.thunk";
import type { AppDispatch } from "@/store/store";
import Pagination from "@/common/Pagination";
import UserTable from "@/components/Admin/UserTable";
import RegisterSalerModal from "@/components/Admin/RegisterSalerModal";
import { useRef } from "react";

const AdminPage: React.FC = () => {
    const dispatch = useDispatch<AppDispatch>();
    const users = useSelector(selectAdminUsers);
    const isLoading = useSelector(selectAdminLoading);
    const error = useSelector(selectAdminError);
    const message = useSelector(selectAdminMessage);
    const pagination = useSelector(selectAdminPagination);

    const [currentPage, setCurrentPage] = useState(1);
    const [pageSize, setPageSize] = useState(5);
    const [isRegisterModalOpen, setIsRegisterModalOpen] = useState(false);
    const [showList, setShowList] = useState(false);

    const [search, setSearch] = useState("");
    const [statusFilter, setStatusFilter] = useState(""); // "" | "true" | "false"
    const searchTimeout = useRef<NodeJS.Timeout | null>(null);

    const handleSearchChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        setSearch(e.target.value);
        setCurrentPage(1);
    };

    const handleStatusFilterChange = (
        e: React.ChangeEvent<HTMLSelectElement>
    ) => {
        setStatusFilter(e.target.value);
        setCurrentPage(1);
    };

    useEffect(() => {
        if (!showList) return;
        if (searchTimeout.current) clearTimeout(searchTimeout.current);
        searchTimeout.current = setTimeout(() => {
            const searchParam =
                search.trim() === "" ? undefined : search.trim();
            const isActiveParam =
                statusFilter === "" ? undefined : statusFilter === "true";
            dispatch(
                handleGetUserListThunk({
                    page: 0,
                    size: pageSize,
                    search: searchParam,
                    isActive: isActiveParam,
                })
            );
        }, 400);
        // eslint-disable-next-line
    }, [search, statusFilter, pageSize, showList]);

    useEffect(() => {
        if (showList) {
            const searchParam =
                search.trim() === "" ? undefined : search.trim();
            const isActiveParam =
                statusFilter === "" ? undefined : statusFilter === "true";
            dispatch(
                handleGetUserListThunk({
                    page: currentPage - 1,
                    size: pageSize,
                    search: searchParam,
                    isActive: isActiveParam,
                })
            );
        }
    }, [dispatch, currentPage, pageSize, showList]);

    useEffect(() => {
        if (message && !isRegisterModalOpen) {
            toast.success(message);
            dispatch(clearAdminMessage());
        }
    }, [message, dispatch, isRegisterModalOpen]);

    useEffect(() => {
        if (error.isSome() && !isRegisterModalOpen) {
            const errorMessage = error.unwrap();
            if (errorMessage.general) {
                toast.error(errorMessage.general[0]);
            }
        }
    }, [error, isRegisterModalOpen]);

    const handleExportExcel = () => {
        dispatch(handleExportExcelThunk());
    };

    const handleRegisterSaler = () => {
        setIsRegisterModalOpen(true);
    };

    const handlePageSizeChange = (e: React.ChangeEvent<HTMLSelectElement>) => {
        setPageSize(Number(e.target.value));
        setCurrentPage(1);
    };

    const handleCloseRegisterModal = () => {
        setIsRegisterModalOpen(false);
    };

    const handleSuccessRegisterModal = () => {
        setIsRegisterModalOpen(false);
        dispatch(
            handleGetUserListThunk({ page: currentPage - 1, size: pageSize })
        );
    };

    return (
        <div className="min-h-screen bg-gray-50 p-6">
            <div className="max-w-7xl mx-auto">
                <div className="mb-6">
                    <h1 className="text-3xl font-bold text-gray-900">
                        User Management
                    </h1>
                </div>
                <div className="bg-white rounded-lg shadow p-6">
                    <div className="flex justify-between items-center mb-6">
                        <div>
                            <h2 className="text-xl font-semibold text-gray-900">
                                User List
                            </h2>
                            <p className="text-gray-600">
                                Total: {pagination?.totalElements || 0} users
                            </p>
                        </div>
                        <div className="flex items-center gap-3">
                            <button
                                onClick={handleExportExcel}
                                className="flex items-center gap-2 px-4 py-2 bg-yellow-400 text-white rounded-lg hover:bg-yellow-500 transition-colors"
                            >
                                <FaFileExcel className="w-4 h-4" />
                                Export
                            </button>
                            <button
                                onClick={handleRegisterSaler}
                                className="flex items-center gap-2 px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors"
                            >
                                <FaUserPlus className="w-4 h-4" />
                                Add
                            </button>
                            {!showList ? (
                                <button
                                    onClick={() => setShowList(true)}
                                    className="flex items-center gap-2 px-4 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 transition-colors"
                                >
                                    <FaEye className="w-4 h-4" />
                                    View All
                                </button>
                            ) : (
                                <button
                                    onClick={() => setShowList(false)}
                                    className="flex items-center gap-2 px-4 py-2 bg-gray-600 text-white rounded-lg hover:bg-gray-700 transition-colors"
                                >
                                    <FaEyeSlash className="w-4 h-4" />
                                    Hide
                                </button>
                            )}
                        </div>
                    </div>
                    {showList && (
                        <>
                            {/* Thanh search và filter đẹp, tự động search */}
                            <div className="flex flex-wrap items-center gap-4 mb-6">
                                <input
                                    type="text"
                                    value={search}
                                    onChange={handleSearchChange}
                                    placeholder="Search by name or email…"
                                    className="px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 w-64 shadow-sm"
                                />
                                <select
                                    value={statusFilter}
                                    onChange={handleStatusFilterChange}
                                    className="px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 shadow-sm"
                                >
                                    <option value="">Status</option>
                                    <option value="true">Active</option>
                                    <option value="false">Inactive</option>
                                </select>
                            </div>
                        </>
                    )}

                    <div className="overflow-x-auto">
                        <UserTable
                            users={users}
                            showList={showList}
                            isLoading={isLoading}
                            onViewAll={() => setShowList(true)}
                            onHide={() => setShowList(false)}
                        />
                    </div>

                    {showList && pagination && pagination.totalPages > 1 && (
                        <div className="mt-6 flex justify-between items-center">
                            <div className="flex items-center gap-2">
                                <span className="text-sm text-gray-600">
                                    Show:
                                </span>
                                <select
                                    value={pageSize}
                                    onChange={handlePageSizeChange}
                                    className="px-2 py-1 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
                                >
                                    {[5, 15, 30, 50, 100].map((size) => (
                                        <option key={size} value={size}>
                                            {size}
                                        </option>
                                    ))}
                                </select>
                            </div>
                            <Pagination
                                currentPage={currentPage}
                                totalPage={pagination.totalPages}
                                pageSize={pagination.pageSize}
                                onPageClick={setCurrentPage}
                            />
                        </div>
                    )}
                </div>
            </div>
            <RegisterSalerModal
                isOpen={isRegisterModalOpen}
                onClose={handleCloseRegisterModal}
                onSuccess={handleSuccessRegisterModal}
            />
        </div>
    );
};

export default AdminPage;
