import { fetchAllControlPointsForFilterService } from "@/service/customer/controlPoint.service";
import { fetchAllSecurityGuardsForFilterService } from "@/service/customer/securityGuard.service";
import type { IBEControlPointFromAPI } from "@/types/controlPoint.type";
import type {
    ISecurityGuardInfoDTO,
    ISecurityGuardLoginLogFilters,
} from "@/types/securityGuard.type";
import { motion } from "framer-motion";
import { useCallback, useEffect, useRef, useState } from "react";
import { FaChevronDown, FaFilter, FaTimes, FaUserShield } from "react-icons/fa";
import { FiCalendar, FiMapPin } from "react-icons/fi";

interface FilterPanelProps {
    filters: ISecurityGuardLoginLogFilters;
    onFilterChange: (filters: Partial<ISecurityGuardLoginLogFilters>) => void;
    onApplyFilter: (
        customFilters?: Partial<ISecurityGuardLoginLogFilters>
    ) => Promise<void>;
    onResetFilter: () => void;
    isLoading?: boolean;
    customerPackageId?: number;
}

interface ControlPoint {
    id: number;
    name: string;
    location: string;
    description?: string;
    customerPackageID?: number;
}

interface SecurityGuard {
    id: number;
    fullName: string;
    email?: string;
}

const FilterPanel: React.FC<FilterPanelProps> = ({
    filters,
    onFilterChange,
    onApplyFilter,
    onResetFilter,
    isLoading = false,
    customerPackageId,
}) => {
    const [controlPoints, setControlPoints] = useState<ControlPoint[]>([]);
    const [securityGuards, setSecurityGuards] = useState<SecurityGuard[]>([]);
    const [isLoadingData, setIsLoadingData] = useState(false);
    const [isControlPointDropdownOpen, setIsControlPointDropdownOpen] =
        useState(false);
    const [isSecurityGuardDropdownOpen, setIsSecurityGuardDropdownOpen] =
        useState(false);
    const controlPointDropdownRef = useRef<HTMLDivElement>(null);
    const securityGuardDropdownRef = useRef<HTMLDivElement>(null);

    const hasActiveFilters = !!(
        filters.guardPersonId ||
        filters.controlPointId ||
        filters.loginStatus ||
        filters.startDate ||
        filters.endDate
    );

    const fetchFilterData = useCallback(async () => {
        setIsLoadingData(true);
        try {
            // Fetch real control points data
            let fetchedControlPoints: ControlPoint[] = [];
            if (customerPackageId) {
                const controlPointResult =
                    await fetchAllControlPointsForFilterService(
                        customerPackageId
                    );
                if (controlPointResult.isOk()) {
                    fetchedControlPoints = controlPointResult
                        .unwrap()
                        .data.map((cp: IBEControlPointFromAPI) => ({
                            id: cp.id,
                            name: cp.name,
                            location: cp.location,
                            description: cp.description,
                            customerPackageID: cp.customerPackageID,
                        }));
                } else {
                    console.error(
                        "Error fetching control points:",
                        controlPointResult.unwrapErr()
                    );
                    // Fallback to empty array if API fails
                    fetchedControlPoints = [];
                }
            }

            // Fetch real security guards data
            let fetchedSecurityGuards: SecurityGuard[] = [];
            if (customerPackageId) {
                const result = await fetchAllSecurityGuardsForFilterService(
                    customerPackageId.toString()
                );
                console.log("Security Guards API result:", result);
                if (result.isOk()) {
                    const apiData = result.unwrap();
                    console.log("Security Guards API data:", apiData);
                    fetchedSecurityGuards = apiData.data.map(
                        (guard: ISecurityGuardInfoDTO) => ({
                            id: guard.id,
                            fullName: guard.fullName,
                            email: guard.email,
                        })
                    );
                    console.log(
                        "Mapped Security Guards:",
                        fetchedSecurityGuards
                    );
                } else {
                    console.error(
                        "Error fetching security guards:",
                        result.unwrapErr()
                    );
                    // Fallback to empty array if API fails
                    fetchedSecurityGuards = [];
                }
            }

            setControlPoints(fetchedControlPoints);
            setSecurityGuards(fetchedSecurityGuards);
        } catch (error) {
            console.error("Error fetching filter data:", error);
            // Fallback to empty arrays if error occurs
            setControlPoints([]);
            setSecurityGuards([]);
        } finally {
            setIsLoadingData(false);
        }
    }, [customerPackageId]);

    // Fetch control points and security guards on mount
    useEffect(() => {
        if (customerPackageId) {
            fetchFilterData();
        }
    }, [customerPackageId, fetchFilterData]);

    // Close dropdowns when clicking outside
    useEffect(() => {
        const handleClickOutside = (event: MouseEvent) => {
            if (
                controlPointDropdownRef.current &&
                !controlPointDropdownRef.current.contains(event.target as Node)
            ) {
                setIsControlPointDropdownOpen(false);
            }
            if (
                securityGuardDropdownRef.current &&
                !securityGuardDropdownRef.current.contains(event.target as Node)
            ) {
                setIsSecurityGuardDropdownOpen(false);
            }
        };

        document.addEventListener("mousedown", handleClickOutside);
        return () => {
            document.removeEventListener("mousedown", handleClickOutside);
        };
    }, []);

    // Debug effect to log filter changes
    useEffect(() => {
        console.log("FilterPanel - Current filters:", filters);
        console.log(
            "FilterPanel - Security guards loaded:",
            securityGuards.length
        );
        console.log(
            "FilterPanel - guardPersonId filter value:",
            filters.guardPersonId
        );
    }, [filters, securityGuards]);

    // Helper function to format date for date input (YYYY-MM-DD)
    const formatDateLocal = (date: Date): string => {
        const year = date.getFullYear();
        const month = String(date.getMonth() + 1).padStart(2, "0");
        const day = String(date.getDate()).padStart(2, "0");

        return `${year}-${month}-${day}`;
    };

    // Helper function to convert date input to backend format (YYYY-MM-DD)
    const formatDateForBackend = (dateValue: string): string => {
        if (!dateValue) return "";

        try {
            // If it's already in YYYY-MM-DD format, return as is
            if (dateValue.match(/^\d{4}-\d{2}-\d{2}$/)) {
                return dateValue;
            }

            // If it's in datetime-local format, extract just the date part
            if (dateValue.includes("T")) {
                const datePart = dateValue.split("T")[0];
                return datePart;
            }

            return dateValue;
        } catch (error) {
            console.error("Error formatting date for backend:", error);
            return "";
        }
    };

    // Helper function to convert backend format back to date for input display
    const formatDateForInput = (backendDateValue: string): string => {
        if (!backendDateValue) return "";

        try {
            // If it's already in YYYY-MM-DD format, return as is
            if (backendDateValue.match(/^\d{4}-\d{2}-\d{2}$/)) {
                return backendDateValue;
            }

            // If it's in datetime-local format, extract just the date part
            if (backendDateValue.includes("T")) {
                const datePart = backendDateValue.split("T")[0];
                return datePart;
            }

            return "";
        } catch (error) {
            console.error("Error formatting date for input:", error);
            return "";
        }
    };

    // Helper to validate date range
    const handleDateChange = async (
        field: "startDate" | "endDate",
        value: string
    ) => {
        if (!value) {
            const newFilters = { [field]: undefined };
            onFilterChange(newFilters);
            setTimeout(async () => {
                await onApplyFilter(newFilters);
            }, 50);
            return;
        }

        const selectedDate = new Date(value);
        const currentDate = new Date();

        // Don't allow future dates
        if (selectedDate > currentDate) {
            return;
        }

        // Validate date range
        if (field === "startDate" && filters.endDate) {
            const endDate = new Date(filters.endDate);
            if (selectedDate > endDate) {
                return;
            }
        }

        if (field === "endDate" && filters.startDate) {
            const startDate = new Date(filters.startDate);
            if (selectedDate < startDate) {
                return;
            }
        }

        // Convert to backend format before sending
        const backendDateFormat = formatDateForBackend(value);
        console.log(
            `Date conversion - Input: ${value}, Backend format: ${backendDateFormat}`
        );

        const newFilters = { [field]: backendDateFormat };
        onFilterChange(newFilters);
        setTimeout(async () => {
            await onApplyFilter(newFilters);
        }, 50);
    };

    // Quick preset functions
    const setToday = async () => {
        const today = new Date();
        const todayStr = formatDateLocal(today);

        const newFilters = {
            startDate: todayStr,
            endDate: todayStr,
        };

        onFilterChange(newFilters);
        setTimeout(async () => {
            await onApplyFilter(newFilters);
        }, 50);
    };

    const setLast24Hours = async () => {
        const today = new Date();
        const yesterday = new Date(today.getTime() - 24 * 60 * 60 * 1000);

        const yesterdayStr = formatDateLocal(yesterday);
        const todayStr = formatDateLocal(today);

        const newFilters = {
            startDate: yesterdayStr,
            endDate: todayStr,
        };

        onFilterChange(newFilters);
        setTimeout(async () => {
            await onApplyFilter(newFilters);
        }, 50);
    };

    const setThisWeek = async () => {
        const now = new Date();
        const startOfWeek = new Date(
            now.getFullYear(),
            now.getMonth(),
            now.getDate() - now.getDay()
        );

        const startOfWeekStr = formatDateLocal(startOfWeek);
        const todayStr = formatDateLocal(now);

        const newFilters = {
            startDate: startOfWeekStr,
            endDate: todayStr,
        };

        onFilterChange(newFilters);
        setTimeout(async () => {
            await onApplyFilter(newFilters);
        }, 50);
    };

    return (
        <motion.aside
            initial={{ x: -100, opacity: 0 }}
            animate={{ x: 0, opacity: 1 }}
            exit={{ x: -100, opacity: 0 }}
            transition={{ duration: 0.3, ease: "easeInOut" }}
            className="lg:w-80 bg-white border-r border-gray-100 p-6 hidden lg:block h-fit"
        >
            <div className="flex items-center justify-between mb-6">
                <div className="flex items-center space-x-3">
                    <FaFilter className="text-blue-600 text-lg" />
                    <h2 className="text-lg font-semibold text-gray-800">
                        Filters
                    </h2>
                    {hasActiveFilters && (
                        <span className="ml-2 px-2 py-1 bg-blue-100 text-blue-800 text-xs rounded-full font-medium">
                            Active
                        </span>
                    )}
                </div>
            </div>

            <div className="space-y-6">
                <div className="bg-gray-50 rounded-xl p-3 border border-gray-200">
                    <div className="flex items-center justify-between mb-3">
                        <h3 className="text-sm font-medium text-gray-700 flex items-center">
                            <span className="w-2 h-2 bg-blue-500 rounded-full mr-2"></span>
                            Login Status
                        </h3>
                        {filters.loginStatus && (
                            <button
                                type="button"
                                onClick={async () => {
                                    console.log("Clearing loginStatus filter");
                                    const newFilters = {
                                        loginStatus: undefined,
                                    };
                                    onFilterChange(newFilters);
                                    setTimeout(async () => {
                                        await onApplyFilter(newFilters);
                                    }, 50);
                                }}
                                className="text-xs text-gray-500 hover:text-gray-700 underline"
                            >
                                Clear
                            </button>
                        )}
                    </div>
                    <div className="space-y-1">
                        <label className="flex items-center space-x-3 p-2 rounded-lg hover:bg-gray-100 transition-colors cursor-pointer">
                            <div className="relative">
                                <input
                                    type="radio"
                                    name="loginStatus"
                                    value="SUCCESS"
                                    checked={filters.loginStatus === "SUCCESS"}
                                    onChange={async () => {
                                        console.log(
                                            "LOGIN STATUS - Success selected, current value:",
                                            filters.loginStatus
                                        );
                                        const newStatus =
                                            filters.loginStatus === "SUCCESS"
                                                ? undefined
                                                : "SUCCESS";
                                        const newFilters = {
                                            loginStatus: newStatus,
                                        };
                                        console.log(
                                            "Setting loginStatus to:",
                                            newStatus
                                        );
                                        onFilterChange(newFilters);
                                        // Apply filter immediately
                                        setTimeout(async () => {
                                            console.log(
                                                "Auto-applying SUCCESS filter with value:",
                                                newStatus
                                            );
                                            await onApplyFilter(newFilters);
                                        }, 100);
                                    }}
                                />
                            </div>
                            <span className="text-sm font-medium text-gray-700">
                                Success
                            </span>
                            <span className="ml-auto bg-emerald-100 text-emerald-800 text-xs px-2 py-1 rounded-full">
                                {/* You can add count here if available */}
                            </span>
                        </label>
                        <label className="flex items-center space-x-3 p-2 rounded-lg hover:bg-gray-100 transition-colors cursor-pointer">
                            <div className="relative">
                                <input
                                    type="radio"
                                    name="loginStatus"
                                    value="FAILED"
                                    checked={filters.loginStatus === "FAILED"}
                                    onChange={async () => {
                                        console.log(
                                            "LOGIN STATUS - Failed selected, current value:",
                                            filters.loginStatus
                                        );
                                        const newStatus =
                                            filters.loginStatus === "FAILED"
                                                ? undefined
                                                : "FAILED";
                                        const newFilters = {
                                            loginStatus: newStatus,
                                        };
                                        console.log(
                                            "Setting loginStatus to:",
                                            newStatus
                                        );
                                        onFilterChange(newFilters);
                                        // Apply filter immediately
                                        setTimeout(async () => {
                                            console.log(
                                                "Auto-applying FAILED filter with value:",
                                                newStatus
                                            );
                                            await onApplyFilter(newFilters);
                                        }, 100);
                                    }}
                                />
                            </div>
                            <span className="text-sm font-medium text-gray-700">
                                Failed
                            </span>
                            <span className="ml-auto bg-rose-100 text-rose-800 text-xs px-2 py-1 rounded-full">
                                {/* You can add count here if available */}
                            </span>
                        </label>
                    </div>
                </div>

                <div className="bg-gray-50 rounded-xl p-3 border border-gray-200">
                    <h3 className="text-sm font-medium text-gray-700 mb-3 flex items-center">
                        <span className="w-2 h-2 bg-purple-500 rounded-full mr-2"></span>
                        Control Point
                    </h3>
                    <div className="relative" ref={controlPointDropdownRef}>
                        <button
                            type="button"
                            onClick={() =>
                                setIsControlPointDropdownOpen(
                                    !isControlPointDropdownOpen
                                )
                            }
                            className="w-full flex items-center justify-between p-3 border border-gray-300 rounded-lg bg-white text-sm hover:border-blue-400 focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-all"
                        >
                            <div className="flex items-center gap-2">
                                <FiMapPin className="text-gray-400" />
                                <span className="text-gray-700">
                                    {filters.controlPointId
                                        ? controlPoints.find(
                                              (cp) =>
                                                  cp.id ===
                                                  filters.controlPointId
                                          )?.name || "Control Point Selected"
                                        : "All Control Points"}
                                </span>
                            </div>
                            <FaChevronDown
                                className={`text-gray-400 text-xs transition-transform ${
                                    isControlPointDropdownOpen
                                        ? "rotate-180"
                                        : ""
                                }`}
                            />
                        </button>

                        {isControlPointDropdownOpen && (
                            <div className="absolute top-full left-0 right-0 mt-1 bg-white border border-gray-200 rounded-lg shadow-lg z-10 max-h-48 overflow-y-auto">
                                <button
                                    type="button"
                                    onClick={async () => {
                                        console.log(
                                            "Clearing controlPointId filter"
                                        );

                                        // Apply filter immediately with cleared control point ID
                                        const newFilters = {
                                            controlPointId: undefined,
                                        };
                                        onFilterChange(newFilters);
                                        setIsControlPointDropdownOpen(false);

                                        // Apply filter immediately with cleared control point ID
                                        console.log(
                                            "Auto-applying filter with cleared controlPointId"
                                        );
                                        setTimeout(async () => {
                                            await onApplyFilter(newFilters);
                                        }, 50);
                                    }}
                                    className="w-full flex items-center gap-3 p-3 hover:bg-gray-50 text-left text-sm"
                                >
                                    <FiMapPin className="text-gray-400" />
                                    <span className="text-gray-700">
                                        All Control Points
                                    </span>
                                </button>
                                {isLoadingData ? (
                                    <div className="text-sm text-gray-500 p-3">
                                        Loading control points...
                                    </div>
                                ) : controlPoints.length > 0 ? (
                                    controlPoints.map((controlPoint) => (
                                        <button
                                            key={controlPoint.id}
                                            type="button"
                                            onClick={async () => {
                                                console.log(
                                                    "Control Point selected:",
                                                    controlPoint
                                                );

                                                // Apply filter immediately with the new control point ID
                                                const newFilters = {
                                                    controlPointId:
                                                        controlPoint.id,
                                                };
                                                onFilterChange(newFilters);
                                                setIsControlPointDropdownOpen(
                                                    false
                                                );

                                                // Apply filter immediately with the specific control point ID
                                                console.log(
                                                    "Auto-applying filter with controlPointId:",
                                                    controlPoint.id
                                                );
                                                setTimeout(async () => {
                                                    await onApplyFilter(
                                                        newFilters
                                                    );
                                                }, 50);
                                            }}
                                            className={`w-full flex items-center gap-3 p-3 hover:bg-gray-50 text-left text-sm ${
                                                filters.controlPointId ===
                                                controlPoint.id
                                                    ? "bg-blue-50 text-blue-700"
                                                    : ""
                                            }`}
                                        >
                                            <FiMapPin className="text-gray-400" />
                                            <div className="flex-1 min-w-0">
                                                <div className="font-medium text-gray-700 truncate">
                                                    {controlPoint.name}
                                                </div>
                                                {controlPoint.location && (
                                                    <div className="text-xs text-gray-500 truncate">
                                                        {controlPoint.location}
                                                    </div>
                                                )}
                                            </div>
                                        </button>
                                    ))
                                ) : (
                                    <div className="text-sm text-gray-500 p-3">
                                        No control points available
                                    </div>
                                )}
                            </div>
                        )}
                    </div>
                </div>

                <div className="bg-gray-50 rounded-xl p-3 border border-gray-200">
                    <h3 className="text-sm font-medium text-gray-700 mb-3 flex items-center">
                        <span className="w-2 h-2 bg-green-500 rounded-full mr-2"></span>
                        Security Guard
                    </h3>
                    <div className="relative" ref={securityGuardDropdownRef}>
                        <button
                            type="button"
                            onClick={() =>
                                setIsSecurityGuardDropdownOpen(
                                    !isSecurityGuardDropdownOpen
                                )
                            }
                            className="w-full flex items-center justify-between p-3 border border-gray-300 rounded-lg bg-white text-sm hover:border-blue-400 focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-all"
                        >
                            <div className="flex items-center gap-2">
                                <FaUserShield className="text-gray-400" />
                                <span className="text-gray-700">
                                    {filters.guardPersonId
                                        ? (() => {
                                              const selectedGuard =
                                                  securityGuards.find(
                                                      (sg) =>
                                                          sg.id ===
                                                          filters.guardPersonId
                                                  );
                                              console.log(
                                                  "Looking for guard with ID:",
                                                  filters.guardPersonId,
                                                  "Found:",
                                                  selectedGuard
                                              );
                                              return (
                                                  selectedGuard?.fullName ||
                                                  `Guard ID: ${filters.guardPersonId}`
                                              );
                                          })()
                                        : "All Security Guards"}
                                </span>
                            </div>
                            <FaChevronDown
                                className={`text-gray-400 text-xs transition-transform ${
                                    isSecurityGuardDropdownOpen
                                        ? "rotate-180"
                                        : ""
                                }`}
                            />
                        </button>

                        {isSecurityGuardDropdownOpen && (
                            <div className="absolute top-full left-0 right-0 mt-1 bg-white border border-gray-200 rounded-lg shadow-lg z-10 max-h-48 overflow-y-auto">
                                <button
                                    type="button"
                                    onClick={async () => {
                                        console.log(
                                            "Clearing guardPersonId filter"
                                        );

                                        // Apply filter immediately with cleared guard ID
                                        const newFilters = {
                                            guardPersonId: undefined,
                                        };
                                        onFilterChange(newFilters);
                                        setIsSecurityGuardDropdownOpen(false);

                                        // Apply filter immediately with cleared guard ID
                                        console.log(
                                            "Auto-applying filter with cleared guardPersonId"
                                        );
                                        setTimeout(async () => {
                                            await onApplyFilter(newFilters);
                                        }, 50);
                                    }}
                                    className="w-full flex items-center gap-3 p-3 hover:bg-gray-50 text-left text-sm"
                                >
                                    <FaUserShield className="text-gray-400" />
                                    <span className="text-gray-700">
                                        All Security Guards
                                    </span>
                                </button>
                                {isLoadingData ? (
                                    <div className="text-sm text-gray-500 p-3">
                                        Loading security guards...
                                    </div>
                                ) : securityGuards.length > 0 ? (
                                    securityGuards.map((guard) => (
                                        <button
                                            key={guard.id}
                                            type="button"
                                            onClick={async () => {
                                                console.log(
                                                    "Security Guard selected:",
                                                    guard
                                                );
                                                console.log(
                                                    "Setting guardPersonId to:",
                                                    guard.id
                                                );

                                                // Apply filter immediately with the new guard ID
                                                const newFilters = {
                                                    guardPersonId: guard.id,
                                                };
                                                onFilterChange(newFilters);
                                                setIsSecurityGuardDropdownOpen(
                                                    false
                                                );

                                                // Apply filter immediately with the specific guard ID
                                                console.log(
                                                    "Auto-applying filter with guardPersonId:",
                                                    guard.id
                                                );
                                                setTimeout(async () => {
                                                    await onApplyFilter(
                                                        newFilters
                                                    );
                                                }, 50);
                                            }}
                                            className={`w-full flex items-center gap-3 p-3 hover:bg-gray-50 text-left text-sm ${
                                                filters.guardPersonId ===
                                                guard.id
                                                    ? "bg-blue-50 text-blue-700"
                                                    : ""
                                            }`}
                                        >
                                            <FaUserShield className="text-gray-400" />
                                            <div className="flex-1 min-w-0">
                                                <div className="font-medium text-gray-700 truncate">
                                                    {guard.fullName}
                                                </div>
                                                {guard.email && (
                                                    <div className="text-xs text-gray-500 truncate">
                                                        {guard.email}
                                                    </div>
                                                )}
                                            </div>
                                        </button>
                                    ))
                                ) : (
                                    <div className="text-sm text-gray-500 p-3">
                                        No security guards available
                                    </div>
                                )}
                            </div>
                        )}
                    </div>
                </div>

                <div className="bg-gray-50 rounded-xl p-4 border border-gray-200">
                    <h3 className="text-sm font-medium text-gray-700 mb-4 flex items-center">
                        <span className="w-2 h-2 bg-amber-500 rounded-full mr-2"></span>
                        Date Range
                    </h3>

                    {/* Quick preset buttons */}
                    <div className="mb-4">
                        <p className="text-xs text-gray-500 mb-2">
                            Quick presets:
                        </p>
                        <div className="flex flex-wrap gap-2">
                            <button
                                type="button"
                                onClick={setToday}
                                className="px-2 py-1 text-xs bg-blue-50 text-blue-700 rounded-md hover:bg-blue-100 transition-colors"
                            >
                                Today
                            </button>
                            <button
                                type="button"
                                onClick={setLast24Hours}
                                className="px-2 py-1 text-xs bg-blue-50 text-blue-700 rounded-md hover:bg-blue-100 transition-colors"
                            >
                                Last 24h
                            </button>
                            <button
                                type="button"
                                onClick={setThisWeek}
                                className="px-2 py-1 text-xs bg-blue-50 text-blue-700 rounded-md hover:bg-blue-100 transition-colors"
                            >
                                This Week
                            </button>
                        </div>
                    </div>

                    <div className="space-y-4">
                        <div className="flex flex-col space-y-2">
                            <label
                                htmlFor="start-date"
                                className="text-sm font-medium text-gray-700 flex items-center"
                            >
                                <FiCalendar className="mr-2 text-gray-400" />
                                Start Date
                            </label>
                            <div className="relative">
                                <input
                                    id="start-date"
                                    type="date"
                                    name="startDate"
                                    onChange={(e) =>
                                        handleDateChange(
                                            "startDate",
                                            e.target.value
                                        )
                                    }
                                    value={formatDateForInput(
                                        filters.startDate ?? ""
                                    )}
                                    max={formatDateLocal(new Date())} // Don't allow future dates
                                    className="w-full pl-3 pr-3 py-3 border border-gray-300 rounded-lg bg-white text-sm focus:ring-2 focus:ring-blue-500 focus:border-blue-500 hover:border-blue-400 transition-all shadow-sm"
                                    placeholder="mm/dd/yyyy"
                                />
                            </div>
                        </div>

                        <div className="flex flex-col space-y-2">
                            <label
                                htmlFor="end-date"
                                className="text-sm font-medium text-gray-700 flex items-center"
                            >
                                <FiCalendar className="mr-2 text-gray-400" />
                                End Date
                            </label>
                            <div className="relative">
                                <input
                                    id="end-date"
                                    type="date"
                                    name="endDate"
                                    onChange={(e) =>
                                        handleDateChange(
                                            "endDate",
                                            e.target.value
                                        )
                                    }
                                    value={formatDateForInput(
                                        filters.endDate ?? ""
                                    )}
                                    min={formatDateForInput(
                                        filters.startDate ?? ""
                                    )} // Don't allow end date before start date
                                    max={formatDateLocal(new Date())} // Don't allow future dates
                                    className="w-full pl-3 pr-3 py-3 border border-gray-300 rounded-lg bg-white text-sm focus:ring-2 focus:ring-blue-500 focus:border-blue-500 hover:border-blue-400 transition-all shadow-sm"
                                    placeholder="mm/dd/yyyy"
                                />
                            </div>
                        </div>
                    </div>
                </div>

                <div className="grid grid-cols-2 gap-3">
                    <button
                        className="hover:cursor-pointer w-full bg-white border border-gray-300 text-gray-700 py-2.5 px-4 rounded-lg text-sm font-medium hover:bg-gray-50 hover:border-gray-400 transition-colors flex items-center justify-center"
                        onClick={onResetFilter}
                    >
                        <FaTimes className="mr-2" />
                        Reset
                    </button>
                    <button
                        className="hover:cursor-pointer w-full bg-blue-600 text-white py-2.5 px-4 rounded-lg text-sm font-medium hover:bg-blue-700 transition-colors flex items-center justify-center"
                        onClick={() => onApplyFilter()}
                        disabled={isLoading}
                    >
                        <FaFilter className="mr-2" />
                        {isLoading ? "Applying..." : "Apply"}
                    </button>
                </div>
            </div>
        </motion.aside>
    );
};

export default FilterPanel;
