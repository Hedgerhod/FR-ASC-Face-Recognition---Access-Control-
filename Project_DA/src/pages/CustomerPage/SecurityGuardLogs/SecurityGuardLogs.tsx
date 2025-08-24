import LoadingData from "@/common/LoadingData";
import FilterPanel from "@/components/customer/SecurityGuardLogs/FilterPanel";
import HeaderSecurityGuardLogs from "@/components/customer/SecurityGuardLogs/HeaderSecurityGuardLogs";
import Pagination from "@/components/customer/SecurityGuardLogs/Pagination";
import SecurityGuardLogItem from "@/components/customer/SecurityGuardLogs/SecurityGuardLogItem";
import SubHeaderTable from "@/components/customer/SecurityGuardLogs/SubHeaderTable";
import type { AppDispatch } from "@/store/store";
import type { ISecurityGuardLoginLogFilters } from "@/types/securityGuard.type";
import { AnimatePresence } from "framer-motion";
import { useEffect, useState } from "react";
import { FaUserShield } from "react-icons/fa";
import { IoMdArrowRoundBack } from "react-icons/io";
import { useDispatch, useSelector } from "react-redux";
import { useNavigate, useParams } from "react-router";
import { toast } from "react-toastify";
import {
  resetFilters,
  restoreFilters,
  selectSecurityGuardLoginLogs,
  selectSecurityGuardLogsError,
  selectSecurityGuardLogsLoading,
  selectSecurityGuardLogsState,
  setFilters,
} from "./SecurityGuardLogs.slice";
import {
  fetchSecurityGuardLoginLogsByCustomerPackageThunk,
} from "./SecurityGuardLogs.thunk";

const SecurityGuardLogs = () => {
    const dispatch = useDispatch<AppDispatch>();
    const loginLogs = useSelector(selectSecurityGuardLoginLogs);
    const isLoading = useSelector(selectSecurityGuardLogsLoading);
    const error = useSelector(selectSecurityGuardLogsError);
    const logsState = useSelector(selectSecurityGuardLogsState);
    const filters = logsState.filters; // Get filters from Redux state
    
    const [showFilter, setShowFilter] = useState<boolean>(true);
    const params = useParams();
    const { customerPackageId } = params;
    const navigate = useNavigate();

    const handleToggleFilter = () => {
        setShowFilter((prev) => !prev);
    };

    const fetchAllDataSecurityGuardLogs = async (): Promise<void> => {
        await handleApplyFilter();
    };

    const handleFilterChange = (newFilters: Partial<ISecurityGuardLoginLogFilters>) => {
        console.log("Filter change received:", newFilters);
        console.log("Current filters before change:", logsState.filters);
        dispatch(setFilters(newFilters));
        console.log("Filters dispatched to Redux");
        
        // Only auto-apply filter for login status changes (radio buttons)
        // For dropdown selections (Security Guard, Control Point), the apply will be handled manually
        if (newFilters.loginStatus !== undefined) {
            console.log("Auto-applying filter due to login status change");
            setTimeout(async () => {
                await handleApplyFilter();
            }, 100);
        }
    };

    const handleApplyFilter = async (customFilters?: Partial<ISecurityGuardLoginLogFilters>) => {
        if (!customerPackageId) return;
        
        try {
            // If customFilters provided, use them directly merged with current state
            // If not provided, use current state from Redux
            const filtersToUse = customFilters 
                ? { ...logsState.filters, ...customFilters } 
                : logsState.filters;
                
            console.log("Applying filters:", filtersToUse);
            console.log("Custom filters passed:", customFilters);
            console.log("Current Redux state filters:", logsState.filters);
            console.log("Customer Package ID:", customerPackageId);
            
            const result = await dispatch(
                fetchSecurityGuardLoginLogsByCustomerPackageThunk({
                    customerPackageId: +customerPackageId,
                    filters: filtersToUse,
                })
            );
            
            if (fetchSecurityGuardLoginLogsByCustomerPackageThunk.rejected.match(result)) {
                toast.error("Failed to fetch security guard login logs");
            } else {
                console.log("Filter applied successfully");
            }
        } catch (error) {
            toast.error(`Error fetching data: ${error}`);
        }
    };

    const handleResetFilter = async () => {
        // Only reset actual filter fields, preserve search, sort, and page size
        dispatch(resetFilters());
        localStorage.removeItem('security-guard-logs-filters');
        await handleApplyFilter();
    };

    const handlePageChange = async (page: number) => {
        // Update filters with new page and fetch data immediately
        dispatch(setFilters({ page }));
        await handleApplyFilter({ page });
    };

    const handlePageSizeChange = async (size: number) => {
        // Reset to first page when changing page size
        dispatch(setFilters({ page: 0, size }));
        await handleApplyFilter({ page: 0, size });
    };

    const handleSortToggle = async () => {
        const newSortDirection = logsState.filters.sortDirection === "desc" ? "asc" : "desc";
        const newFilters = { 
            sortBy: "loginTime",
            sortDirection: newSortDirection 
        };
        
        dispatch(setFilters(newFilters));
        await handleApplyFilter(newFilters);
    };

    // Restore filter state from localStorage on component mount
    useEffect(() => {
        const savedFilters = localStorage.getItem('security-guard-logs-filters');
        if (savedFilters) {
            try {
                const parsedFilters = JSON.parse(savedFilters);
                dispatch(restoreFilters(parsedFilters));
            } catch (error) {
                console.error('Error parsing saved filters:', error);
                localStorage.removeItem('security-guard-logs-filters');
            }
        }
    }, [dispatch]);

    useEffect(() => {
        if (customerPackageId) {
            console.log("Filters changed, auto-fetching data:", logsState.filters);
            fetchAllDataSecurityGuardLogs();
        }
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [customerPackageId, logsState.filters.guardPersonId, logsState.filters.controlPointId, logsState.filters.loginStatus, logsState.filters.startDate, logsState.filters.endDate]);

    // Save filter state to localStorage whenever filters change
    useEffect(() => {
        localStorage.setItem('security-guard-logs-filters', JSON.stringify(filters));
    });

    // Show error toast when error occurs
    useEffect(() => {
        if (error && error.isSome()) {
            const errorData = error.unwrap();
            const errorMessage = errorData.general?.[0] || "An error occurred";
            toast.error(errorMessage);
        }
    }, [error]);

    return (
        <div className="flex-1 ml-5 max-[1600px]:p-3 font-[roboto] min-[1600px]:px-28">
            <button
                onClick={() => navigate("/customer/service")}
                className="hover:cursor-pointer mt-3 flex items-center gap-2 text-sm font-medium text-gray-600 hover:text-indigo-600 transition mb-6 group"
            >
                <IoMdArrowRoundBack className="w-5 h-5 transition-transform group-hover:-translate-x-1" />
                <span>Back</span>
            </button>

            <HeaderSecurityGuardLogs
                onShowFilter={handleToggleFilter}
                reloadData={fetchAllDataSecurityGuardLogs}
                showFilter={showFilter}
                isLoading={isLoading}
            />

            <main className="flex flex-col lg:flex-row gap-6">
                <AnimatePresence>
                    {showFilter && (
                        <FilterPanel
                            filters={logsState.filters}
                            onFilterChange={handleFilterChange}
                            onApplyFilter={handleApplyFilter}
                            onResetFilter={handleResetFilter}
                            isLoading={isLoading}
                            customerPackageId={customerPackageId ? +customerPackageId : undefined}
                        />
                    )}
                </AnimatePresence>
                <div className="flex-1 flex flex-col">
                    {/* Search Bar */}
                    <SubHeaderTable
                        titleSubHeader="Security Guard Login Logs"
                        classNameProps="bg-white border-b border-gray-100 p-4 flex items-center justify-between"
                        elementFilter={logsState.filters}
                        onChangeFilter={handleFilterChange}
                        handleFilter={handleApplyFilter}
                        placeholderSearch="Search security guards..."
                        onSortToggle={handleSortToggle}
                        sortDirection={logsState.filters.sortDirection}
                    />

                    {/* Main Content */}
                    <div className="flex-1">
                        {isLoading ? (
                            <div className="bg-white rounded-xl shadow-sm border border-gray-100 p-6">
                                <LoadingData titleLoading="Loading Security Guard Login Logs" />
                            </div>
                        ) : (
                            <div className="p-6 space-y-4">
                                {loginLogs.length > 0 ? (
                                    loginLogs.map((log, index) => (
                                        <SecurityGuardLogItem
                                            key={`${log.id}-${index}`}
                                            log={log}
                                        />
                                    ))
                                ) : (
                                    <div className="bg-white rounded-xl shadow-sm border border-gray-100 p-12 text-center">
                                        <div className="p-4 bg-gray-100 rounded-full w-16 h-16 mx-auto mb-4 flex items-center justify-center">
                                            <FaUserShield className="w-8 h-8 text-gray-400" />
                                        </div>
                                        <h3 className="text-lg font-medium text-gray-900 mb-2">
                                            No login logs found
                                        </h3>
                                        <p className="text-gray-600 mb-4">
                                            There are no security guard login logs for this customer package with the current filters.
                                        </p>
                                        <button
                                            onClick={handleResetFilter}
                                            className="px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 transition-colors"
                                        >
                                            Clear Filters
                                        </button>
                                    </div>
                                )}
                            </div>
                        )}
                        
                        {/* Pagination */}
                        {!isLoading && loginLogs.length > 0 && (
                            <div className="p-6 pt-0">
                                <Pagination
                                    currentPage={logsState.currentPage}
                                    totalPages={logsState.totalPages}
                                    totalElements={logsState.totalElements}
                                    pageSize={logsState.pageSize}
                                    hasNext={logsState.hasNext}
                                    hasPrevious={logsState.hasPrevious}
                                    onPageChange={handlePageChange}
                                    onPageSizeChange={handlePageSizeChange}
                                    isLoading={isLoading}
                                />
                            </div>
                        )}
                    </div>
                </div>
            </main>
        </div>
    );
};

export default SecurityGuardLogs;
