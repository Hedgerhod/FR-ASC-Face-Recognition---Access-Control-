import { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import type {
    IBECreateControlPoint,
    IRuleByControlPoint,
} from "@/types/controlPoint.type";
import { controlPointApi } from "@/service/customer/controlPoint.service";
import {
    FaTimes,
    FaMapMarkerAlt,
    FaRegListAlt,
    FaPlus,
    FaEye,
    FaToggleOn,
    FaToggleOff,
} from "react-icons/fa";
import { MdSchedule } from "react-icons/md";
import { toast } from "react-toastify";
import Pagination from "@/common/Pagination";
import GuardScheduleCalendar from "@/components/customer/GuardScheduleCalendar";
import { Delete } from "lucide-react";
import ConfirmationModal from "@/components/common/ConfirmationModal";
import { useDispatch } from "react-redux";
import type { AppDispatch } from "@/store/store";
import { handleDeleteControlPointRuleThunk } from "./ControlPoint.thunk";
import Loading from "@/common/Loading";
import { STATUS_CODE } from "@/types/common.type";

const defaultRuleForm = {
    ruleType: "TIME_BASED",
    ruleDetails: "",
    startDate: "",
    endDate: "",
    startTime: "",
    endTime: "",
    daysOfWeek: "",
    isActive: true,
};

const ControlPointDetailsPage = () => {
    const { customerPackageId, id } = useParams<{
        customerPackageId: string;
        id: string;
    }>();
    const navigate = useNavigate();
    const dispatch = useDispatch<AppDispatch>();

    const [controlPoint, setControlPoint] =
        useState<IBECreateControlPoint | null>(null);
    const [rules, setRules] = useState<IRuleByControlPoint[]>([]);
    const [loading, setLoading] = useState(false);
    const [showCreateRule, setShowCreateRule] = useState(false);
    const [ruleForm, setRuleForm] = useState({ ...defaultRuleForm });
    const [creating, setCreating] = useState(false);
    const [viewRule, setViewRule] = useState<IRuleByControlPoint | null>(null);
    const [deletingRuleId, setDeletingRuleId] = useState<number | null>(null);
    const [editMode, setEditMode] = useState(false);
    const [editRule, setEditRule] = useState<IRuleByControlPoint | null>(null);
    const [page, setPage] = useState(0);
    const pageSize = 5;
    const [totalPages, setTotalPages] = useState(1);
    const [search, setSearch] = useState("");
    const [searching, setSearching] = useState(false);
    const [startDate, setStartDate] = useState("");
    const [endDate, setEndDate] = useState("");
    const [activeTab, setActiveTab] = useState(0); // 0: Rules, 1: Schedule
    const [controlPointRuleId, setControlPointRuleId] = useState<number | null>(
        null
    );
    const [
        showModelDeleteControlPointRule,
        setShowModelDeleteControlPointRule,
    ] = useState<boolean>(false);
    // Debounce search
    useEffect(() => {
        const handler = setTimeout(() => {
            if (search.trim() !== "") {
                setSearching(true);
            } else {
                setSearching(false);
            }
        }, 400);
        return () => clearTimeout(handler);
    }, [search]);

    useEffect(() => {
        const fetchDetail = async () => {
            if (!id) return;
            setLoading(true);
            try {
                const res = await controlPointApi.get(`control-points/${id}`, {
                    withCredentials: true,
                });
                setControlPoint(res.data?.data ?? res.data);
            } catch {
                setControlPoint(null);
            } finally {
                setLoading(false);
            }
        };
        fetchDetail();
    }, [id]);

    const fetchRules = async () => {
        if (!id) return;
        setLoading(true);
        try {
            let res, data, arr;
            if ((searching && search.trim() !== "") || startDate || endDate) {
                let url = `control-point-rules/search?controlPointId=${id}&page=${page}&size=${pageSize}`;
                if (search.trim() !== "")
                    url += `&keyword=${encodeURIComponent(search)}`;
                if (startDate) url += `&startDate=${startDate}`;
                if (endDate) url += `&endDate=${endDate}`;
                res = await controlPointApi.get(url, {
                    withCredentials: true,
                });
                data = res.data?.data ?? res.data;
                arr = data?.content ?? data;
            } else {
                res = await controlPointApi.get(
                    `control-point-rules/by-control-point/${id}/paged?page=${page}&size=${pageSize}`,
                    { withCredentials: true }
                );
                data = res.data?.data ?? res.data;
                arr = data?.content ?? data;
            }
            setRules(Array.isArray(arr) ? arr : []);
            setTotalPages(data?.totalPages ?? 1);
        } catch {
            setRules([]);
            setTotalPages(1);
        } finally {
            setLoading(false);
        }
    };
    useEffect(() => {
        fetchRules();
    }, [id, page, pageSize, searching, search, startDate, endDate]);

    const handleOpenCreateRule = () => {
        setRuleForm({ ...defaultRuleForm });
        setShowCreateRule(true);
    };
    const handleCloseCreateRule = () => {
        setShowCreateRule(false);
    };
    const handleChangeRuleForm = (
        e: React.ChangeEvent<
            HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement
        >
    ) => {
        const { name, value, type } = e.target;
        setRuleForm((prev) => ({
            ...prev,
            [name]:
                type === "checkbox"
                    ? (e.target as HTMLInputElement).checked
                    : value,
        }));
    };
    const handleSubmitRule = async (e: React.FormEvent) => {
        e.preventDefault();
        setCreating(true);
        try {
            const res = await controlPointApi.post(
                "control-point-rules",
                {
                    controlPointId: Number(id),
                    ...ruleForm,
                },
                {
                    withCredentials: true,
                    headers: {
                        "Content-Type": "application/json",
                    },
                }
            );
            if (!res.data?.success || String(res.data?.statusCode)[0] !== "2") {
                toast.error(res.data?.message || "Create rule failed");
                setCreating(false);
                return;
            }
            // Show success message
            toast.success(res.data?.message || "Create rule successfully");
            setShowCreateRule(false);
            // Reload rules
            const reload = await controlPointApi.get(
                `control-point-rules/by-control-point/${id}/paged?page=${page}&size=${pageSize}`,
                { withCredentials: true }
            );
            const data = reload.data?.data ?? reload.data;
            const arr = data?.content ?? data;
            setRules(Array.isArray(arr) ? arr : []);
            setTotalPages(data?.totalPages ?? 1);
        } catch (err: unknown) {
            const axiosError = err as {
                response?: { data?: { message?: string } };
            };
            toast.error(
                axiosError.response?.data?.message || "Create rule failed"
            );
        } finally {
            setCreating(false);
        }
    };
    const handleViewRule = (rule: IRuleByControlPoint) => {
        setViewRule(rule);
    };
    const handleCloseViewRule = () => {
        setViewRule(null);
    };
    const handleToggleActiveRule = async (rule: IRuleByControlPoint) => {
        setDeletingRuleId(rule.id);
        try {
            const toggleStatus = await controlPointApi.patch(
                `control-point-rules/${
                    rule.id
                }/active?isActive=${!rule.isActive}`,
                {},
                { withCredentials: true }
            );
            if (toggleStatus.data.statusCode != STATUS_CODE.OK) {
                toast.error(toggleStatus.data.message);
                return;
            }
            // Show success message
            toast.success(
                toggleStatus.data.message || "Toggle rule status successfully"
            );
            // Reload rules
            const res = await controlPointApi.get(
                `control-point-rules/by-control-point/${id}`,
                { withCredentials: true }
            );

            const arr = res.data?.data ?? res.data;
            setRules(Array.isArray(arr) ? arr : []);
        } catch (err: unknown) {
            const axiosError = err as {
                response?: { data?: { message?: string } };
            };
            toast.error(
                axiosError.response?.data?.message ||
                    "Toggle rule status failed"
            );
        } finally {
            setDeletingRuleId(null);
        }
    };
    const handleEditRule = () => {
        setEditRule(viewRule);
        setEditMode(true);
    };
    const handleCancelEdit = () => {
        setEditMode(false);
        setEditRule(null);
    };
    const handleChangeEditRule = (
        e: React.ChangeEvent<
            HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement
        >
    ) => {
        const { name, value, type } = e.target;
        setEditRule((prev) =>
            prev
                ? {
                      ...prev,
                      [name]:
                          type === "checkbox"
                              ? (e.target as HTMLInputElement).checked
                              : value,
                  }
                : prev
        );
    };
    const handleSaveEditRule = async () => {
        if (!editRule) return;
        try {
            const res = await controlPointApi.put(
                `control-point-rules/${editRule.id}`,
                {
                    controlPointId: editRule.controlPointId,
                    ruleType: editRule.ruleType,
                    ruleDetails: editRule.ruleDetails,
                    startDate: editRule.startDate,
                    endDate: editRule.endDate,
                    startTime: editRule.startTime,
                    endTime: editRule.endTime,
                    daysOfWeek: editRule.daysOfWeek,
                    isActive: editRule.isActive,
                },
                {
                    withCredentials: true,
                    headers: {
                        "Content-Type": "application/json",
                    },
                }
            );
            if (!res.data?.success || String(res.data?.statusCode)[0] !== "2") {
                toast.error(res.data?.message || "Update rule failed");
                return;
            }
            // Show success message
            toast.success(res.data?.message || "Update rule successfully");
            setEditMode(false);
            setEditRule(null);
            setViewRule(null);
            // Reload rules
            const reload = await controlPointApi.get(
                `control-point-rules/by-control-point/${id}/paged?page=${page}&size=${pageSize}`,
                { withCredentials: true }
            );
            const data = reload.data?.data ?? reload.data;
            const arr = data?.content ?? data;
            setRules(Array.isArray(arr) ? arr : []);
            setTotalPages(data?.totalPages ?? 1);
        } catch (err: unknown) {
            const axiosError = err as {
                response?: { data?: { message?: string } };
            };
            toast.error(
                axiosError.response?.data?.message || "Update rule failed"
            );
        }
    };
    const handleOpenModelDeleteControlPointRule = (
        controlPointRuleId: number
    ) => {
        setControlPointRuleId(controlPointRuleId);
        setShowModelDeleteControlPointRule(true);
    };

    const handleConfirmDeleteControlPointRule = async () => {
        const resultAction = await dispatch(
            handleDeleteControlPointRuleThunk(controlPointRuleId!)
        );
        if (handleDeleteControlPointRuleThunk.fulfilled.match(resultAction)) {
            resultAction.payload.match({
                ok: (val) => {
                    toast.success(val.message);
                    setShowModelDeleteControlPointRule(false);
                    fetchRules();
                },
                err: (error) => {
                    toast.error(error.general[0]);
                    setShowModelDeleteControlPointRule(false);
                },
            });
        }
    };
    if (!controlPoint) return <div className="p-8 text-center">Loading...</div>;

    return (
        <div className="container mx-auto px-4 py-8">
            {loading && <Loading></Loading>}
            <div className="bg-white rounded-2xl shadow p-8 w-full">
                {/* Breadcrumb */}
                <div className="mb-6 text-sm text-gray-500">
                    <span
                        className="hover:underline cursor-pointer"
                        onClick={() =>
                            navigate(
                                `/customer/controlPoint/${customerPackageId}`
                            )
                        }
                    >
                        Control Points
                    </span>
                    <span className="mx-2">/</span>
                    <span className="text-indigo-700 font-semibold">
                        {controlPoint.name}
                    </span>
                </div>
                <div className="flex items-center gap-3 mb-4">
                    <FaMapMarkerAlt className="text-indigo-500 text-2xl" />
                    <h2 className="text-2xl font-bold text-gray-800">
                        Control Point Details
                    </h2>
                </div>
                <div className="bg-gray-50 rounded-xl p-6 flex flex-col gap-2 mb-6">
                    <div className="flex flex-col gap-1">
                        <div className="flex flex-row items-center py-1">
                            <span className="font-semibold min-w-[100px]">
                                Name:
                            </span>
                            <span className="ml-2 text-gray-800">
                                {controlPoint.name}
                            </span>
                        </div>
                        <div className="flex flex-row items-center py-1">
                            <span className="font-semibold min-w-[100px]">
                                Location:
                            </span>
                            <span className="ml-2 text-gray-800">
                                {controlPoint.location}
                            </span>
                        </div>
                        <div className="flex flex-row items-center py-1">
                            <span className="font-semibold min-w-[100px]">
                                Description:
                            </span>
                            <span className="ml-2 text-gray-800">
                                {controlPoint.description}
                            </span>
                        </div>
                    </div>
                </div>

                {/* Tabs */}
                <div className="border-b border-gray-200 mb-6">
                    <nav className="-mb-px flex space-x-8">
                        <button
                            onClick={() => setActiveTab(0)}
                            className={`py-2 px-1 border-b-2 font-medium text-sm ${
                                activeTab === 0
                                    ? "border-indigo-500 text-indigo-600"
                                    : "border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300"
                            }`}
                        >
                            <div className="flex items-center gap-2">
                                <FaRegListAlt className="text-lg" />
                                Control Point Rules
                            </div>
                        </button>
                        <button
                            onClick={() => setActiveTab(1)}
                            className={`py-2 px-1 border-b-2 font-medium text-sm ${
                                activeTab === 1
                                    ? "border-indigo-500 text-indigo-600"
                                    : "border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300"
                            }`}
                        >
                            <div className="flex items-center gap-2">
                                <MdSchedule className="text-lg" />
                                Guard Schedule
                            </div>
                        </button>
                    </nav>
                </div>

                {/* Tab Content */}
                {activeTab === 0 && (
                    <div>
                        {/* Search and Filter Section */}
                        <div className="bg-white rounded-xl border border-gray-200 p-6 mb-6 shadow-sm">
                            <div className="flex flex-col lg:flex-row gap-4 items-end">
                                {/* Search Input */}
                                <div className="flex-1 min-w-0">
                                    <label className="block text-xs font-medium text-gray-700 mb-1">
                                        Search Rules
                                    </label>
                                    <div className="relative">
                                        <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                                            <svg
                                                className="h-5 w-5 text-gray-400"
                                                fill="none"
                                                stroke="currentColor"
                                                viewBox="0 0 24 24"
                                            >
                                                <path
                                                    strokeLinecap="round"
                                                    strokeLinejoin="round"
                                                    strokeWidth={2}
                                                    d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"
                                                />
                                            </svg>
                                        </div>
                                        <input
                                            type="text"
                                            value={search}
                                            onChange={(e) => {
                                                setSearch(e.target.value);
                                                setPage(0);
                                            }}
                                            placeholder="Search rules by name, type, or details..."
                                            className="block w-full pl-10 pr-3 py-2.5 border border-gray-300 rounded-lg leading-5 bg-white placeholder-gray-500 focus:outline-none focus:placeholder-gray-400 focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 transition-all duration-200"
                                        />
                                    </div>
                                </div>

                                {/* Date Filters */}
                                <div className="flex flex-col sm:flex-row gap-3">
                                    <div className="relative">
                                        <label className="block text-xs font-medium text-gray-700 mb-1">
                                            Start Date
                                        </label>
                                        <div className="relative">
                                            <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                                                <svg
                                                    className="h-4 w-4 text-gray-400"
                                                    fill="none"
                                                    stroke="currentColor"
                                                    viewBox="0 0 24 24"
                                                >
                                                    <path
                                                        strokeLinecap="round"
                                                        strokeLinejoin="round"
                                                        strokeWidth={2}
                                                        d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z"
                                                    />
                                                </svg>
                                            </div>
                                            <input
                                                type="date"
                                                value={startDate}
                                                onChange={(e) => {
                                                    setStartDate(
                                                        e.target.value
                                                    );
                                                    setPage(0);
                                                }}
                                                className="block w-full pl-10 pr-3 py-2.5 border border-gray-300 rounded-lg leading-5 bg-white focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 transition-all duration-200"
                                            />
                                        </div>
                                    </div>

                                    <div className="relative">
                                        <label className="block text-xs font-medium text-gray-700 mb-1">
                                            End Date
                                        </label>
                                        <div className="relative">
                                            <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                                                <svg
                                                    className="h-4 w-4 text-gray-400"
                                                    fill="none"
                                                    stroke="currentColor"
                                                    viewBox="0 0 24 24"
                                                >
                                                    <path
                                                        strokeLinecap="round"
                                                        strokeLinejoin="round"
                                                        strokeWidth={2}
                                                        d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z"
                                                    />
                                                </svg>
                                            </div>
                                            <input
                                                type="date"
                                                value={endDate}
                                                onChange={(e) => {
                                                    setEndDate(e.target.value);
                                                    setPage(0);
                                                }}
                                                className="block w-full pl-10 pr-3 py-2.5 border border-gray-300 rounded-lg leading-5 bg-white focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 transition-all duration-200"
                                            />
                                        </div>
                                    </div>
                                </div>

                                {/* Clear Filters Button */}
                                {(search || startDate || endDate) && (
                                    <div className="flex flex-col">
                                        <label className="block text-xs font-medium text-gray-700 mb-1 opacity-0">
                                            &nbsp;
                                        </label>
                                        <button
                                            onClick={() => {
                                                setSearch("");
                                                setStartDate("");
                                                setEndDate("");
                                                setPage(0);
                                            }}
                                            className="px-4 py-2.5 text-sm font-medium text-gray-600 bg-gray-100 border border-gray-300 rounded-lg hover:bg-gray-200 focus:outline-none focus:ring-2 focus:ring-gray-500 focus:border-gray-500 transition-all duration-200"
                                        >
                                            Clear Filters
                                        </button>
                                    </div>
                                )}

                                {/* Create Button */}
                                <div className="flex flex-col">
                                    <label className="block text-xs font-medium text-gray-700 mb-1 opacity-0">
                                        &nbsp;
                                    </label>
                                    <button
                                        className="flex items-center gap-2 px-6 py-2.5 bg-gradient-to-r from-indigo-600 to-indigo-700 text-white rounded-lg font-semibold hover:from-indigo-700 hover:to-indigo-800 focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:ring-offset-2 transition-all duration-200 shadow-lg hover:shadow-xl transform hover:-translate-y-0.5"
                                        onClick={handleOpenCreateRule}
                                    >
                                        <FaPlus className="text-sm" />
                                        Create Rule
                                    </button>
                                </div>
                            </div>

                            {/* Active Filters Display */}
                            {(search || startDate || endDate) && (
                                <div className="mt-4 pt-4 border-t border-gray-200">
                                    <div className="flex items-center gap-2 text-sm text-gray-600">
                                        <span className="font-medium">
                                            Active filters:
                                        </span>
                                        {search && (
                                            <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-blue-100 text-blue-800">
                                                Search: "{search}"
                                            </span>
                                        )}
                                        {startDate && (
                                            <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-800">
                                                From: {startDate}
                                            </span>
                                        )}
                                        {endDate && (
                                            <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-800">
                                                To: {endDate}
                                            </span>
                                        )}
                                    </div>
                                </div>
                            )}
                        </div>
                        {showCreateRule && (
                            <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50">
                                <div className="bg-white rounded-2xl shadow-2xl p-8 w-full max-w-2xl max-h-[90vh] overflow-y-auto">
                                    <div className="flex items-center justify-between mb-6">
                                        <div className="flex items-center gap-3">
                                            <div className="p-2 bg-indigo-100 rounded-lg">
                                                <FaPlus className="text-indigo-600 text-xl" />
                                            </div>
                                            <h3 className="text-2xl font-bold text-gray-800">
                                                Create New Rule
                                            </h3>
                                        </div>
                                        <button
                                            onClick={handleCloseCreateRule}
                                            className="text-gray-400 hover:text-red-500 text-2xl transition-colors"
                                            title="Close"
                                        >
                                            <FaTimes />
                                        </button>
                                    </div>

                                    <form
                                        onSubmit={handleSubmitRule}
                                        className="space-y-6"
                                    >
                                        {/* Basic Information */}
                                        <div className="bg-gray-50 rounded-xl p-6">
                                            <h4 className="text-lg font-semibold text-gray-800 mb-4 flex items-center gap-2">
                                                <div className="w-2 h-2 bg-indigo-500 rounded-full"></div>
                                                Basic Information
                                            </h4>
                                            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                                                <div>
                                                    <label className="block text-sm font-semibold text-gray-700 mb-2">
                                                        Rule Type *
                                                    </label>
                                                    <select
                                                        name="ruleType"
                                                        value={
                                                            ruleForm.ruleType
                                                        }
                                                        onChange={
                                                            handleChangeRuleForm
                                                        }
                                                        className="w-full border-2 border-gray-200 rounded-lg px-4 py-3 focus:border-indigo-500 focus:ring-2 focus:ring-indigo-200 transition-all"
                                                    >
                                                        <option value="TIME_BASED">
                                                            Time Based Access
                                                        </option>
                                                        <option value="24/7_ACCESS">
                                                            24/7 Access
                                                        </option>
                                                    </select>
                                                </div>
                                                <div>
                                                    <label className="block text-sm font-semibold text-gray-700 mb-2">
                                                        Rule Details *
                                                    </label>
                                                    <input
                                                        name="ruleDetails"
                                                        value={
                                                            ruleForm.ruleDetails
                                                        }
                                                        onChange={
                                                            handleChangeRuleForm
                                                        }
                                                        className="w-full border-2 border-gray-200 rounded-lg px-4 py-3 focus:border-indigo-500 focus:ring-2 focus:ring-indigo-200 transition-all"
                                                        placeholder="Enter rule description..."
                                                        required
                                                    />
                                                </div>
                                            </div>
                                        </div>

                                        {/* Date & Time Settings */}
                                        <div className="bg-gray-50 rounded-xl p-6">
                                            <h4 className="text-lg font-semibold text-gray-800 mb-4 flex items-center gap-2">
                                                <div className="w-2 h-2 bg-green-500 rounded-full"></div>
                                                Date & Time Settings
                                            </h4>
                                            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                                                <div>
                                                    <label className="block text-sm font-semibold text-gray-700 mb-2">
                                                        Start Date
                                                    </label>
                                                    <input
                                                        type="date"
                                                        name="startDate"
                                                        value={
                                                            ruleForm.startDate
                                                        }
                                                        min={
                                                            new Date()
                                                                .toISOString()
                                                                .split("T")[0]
                                                        }
                                                        onChange={
                                                            handleChangeRuleForm
                                                        }
                                                        className="w-full border-2 border-gray-200 rounded-lg px-4 py-3 focus:border-indigo-500 focus:ring-2 focus:ring-indigo-200 transition-all"
                                                    />
                                                </div>
                                                <div>
                                                    <label className="block text-sm font-semibold text-gray-700 mb-2">
                                                        End Date
                                                    </label>
                                                    <input
                                                        type="date"
                                                        name="endDate"
                                                        value={ruleForm.endDate}
                                                        onChange={
                                                            handleChangeRuleForm
                                                        }
                                                        min={
                                                            new Date()
                                                                .toISOString()
                                                                .split("T")[0]
                                                        }
                                                        className="w-full border-2 border-gray-200 rounded-lg px-4 py-3 focus:border-indigo-500 focus:ring-2 focus:ring-indigo-200 transition-all"
                                                    />
                                                </div>
                                                <div>
                                                    <label className="block text-sm font-semibold text-gray-700 mb-2">
                                                        Start Time
                                                    </label>
                                                    <input
                                                        type="time"
                                                        name="startTime"
                                                        value={
                                                            ruleForm.startTime
                                                        }
                                                        onChange={
                                                            handleChangeRuleForm
                                                        }
                                                        className="w-full border-2 border-gray-200 rounded-lg px-4 py-3 focus:border-indigo-500 focus:ring-2 focus:ring-indigo-200 transition-all"
                                                    />
                                                </div>
                                                <div>
                                                    <label className="block text-sm font-semibold text-gray-700 mb-2">
                                                        End Time
                                                    </label>
                                                    <input
                                                        type="time"
                                                        name="endTime"
                                                        value={ruleForm.endTime}
                                                        onChange={
                                                            handleChangeRuleForm
                                                        }
                                                        className="w-full border-2 border-gray-200 rounded-lg px-4 py-3 focus:border-indigo-500 focus:ring-2 focus:ring-indigo-200 transition-all"
                                                    />
                                                </div>
                                            </div>
                                        </div>

                                        {/* Additional Settings */}
                                        <div className="bg-gray-50 rounded-xl p-6">
                                            <h4 className="text-lg font-semibold text-gray-800 mb-4 flex items-center gap-2">
                                                <div className="w-2 h-2 bg-purple-500 rounded-full"></div>
                                                Additional Settings
                                            </h4>
                                            <div className="space-y-6">
                                                <div>
                                                    <label className="block text-sm font-semibold text-gray-700 mb-2">
                                                        Days of Week
                                                    </label>
                                                    <input
                                                        name="daysOfWeek"
                                                        value={
                                                            ruleForm.daysOfWeek
                                                        }
                                                        onChange={
                                                            handleChangeRuleForm
                                                        }
                                                        className="w-full border-2 border-gray-200 rounded-lg px-4 py-3 focus:border-indigo-500 focus:ring-2 focus:ring-indigo-200 transition-all"
                                                        placeholder="e.g. MON,TUE,WED,THU,FRI"
                                                    />
                                                    <p className="text-xs text-gray-500 mt-1">
                                                        Separate days with
                                                        commas (MON, TUE, WED,
                                                        etc.)
                                                    </p>
                                                </div>
                                                <div className="flex items-center gap-3">
                                                    <input
                                                        type="checkbox"
                                                        name="isActive"
                                                        checked={
                                                            ruleForm.isActive
                                                        }
                                                        onChange={
                                                            handleChangeRuleForm
                                                        }
                                                        className="w-5 h-5 accent-indigo-500 rounded border-2 border-gray-300 focus:ring-2 focus:ring-indigo-200"
                                                    />
                                                    <label className="text-sm font-semibold text-gray-700">
                                                        Active Rule
                                                    </label>
                                                </div>
                                            </div>
                                        </div>

                                        {/* Action Buttons */}
                                        <div className="flex gap-4 pt-4 border-t border-gray-200">
                                            <button
                                                type="submit"
                                                className="flex-1 bg-indigo-600 text-white px-6 py-3 rounded-lg font-semibold hover:bg-indigo-700 transition-all duration-200 shadow-lg hover:shadow-xl disabled:opacity-50 disabled:cursor-not-allowed"
                                                disabled={creating}
                                            >
                                                {creating ? (
                                                    <div className="flex items-center justify-center gap-2">
                                                        <div className="w-4 h-4 border-2 border-white border-t-transparent rounded-full animate-spin"></div>
                                                        Creating...
                                                    </div>
                                                ) : (
                                                    "Create Rule"
                                                )}
                                            </button>
                                            <button
                                                type="button"
                                                className="flex-1 bg-gray-200 text-gray-700 px-6 py-3 rounded-lg font-semibold hover:bg-gray-300 transition-all duration-200"
                                                onClick={handleCloseCreateRule}
                                                disabled={creating}
                                            >
                                                Cancel
                                            </button>
                                        </div>
                                    </form>
                                </div>
                            </div>
                        )}
                        {viewRule && (
                            <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50">
                                <div className="bg-white rounded-2xl shadow-2xl p-8 w-full max-w-2xl max-h-[90vh] overflow-y-auto">
                                    <div className="flex items-center justify-between mb-6">
                                        <div className="flex items-center gap-3">
                                            <div className="p-2 bg-indigo-100 rounded-lg">
                                                <FaRegListAlt className="text-indigo-600 text-xl" />
                                            </div>
                                            <h3 className="text-2xl font-bold text-gray-800">
                                                {editMode
                                                    ? "Edit Rule"
                                                    : "Rule Details"}
                                            </h3>
                                        </div>
                                        <button
                                            onClick={handleCloseViewRule}
                                            className="text-gray-400 hover:text-red-500 text-2xl transition-colors"
                                            title="Close"
                                        >
                                            <FaTimes />
                                        </button>
                                    </div>
                                    {editMode && editRule ? (
                                        <form
                                            onSubmit={(e) => {
                                                e.preventDefault();
                                                handleSaveEditRule();
                                            }}
                                            className="space-y-6"
                                        >
                                            {/* Basic Information */}
                                            <div className="bg-gray-50 rounded-xl p-6">
                                                <h4 className="text-lg font-semibold text-gray-800 mb-4 flex items-center gap-2">
                                                    <div className="w-2 h-2 bg-indigo-500 rounded-full"></div>
                                                    Basic Information
                                                </h4>
                                                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                                                    <div>
                                                        <label className="block text-sm font-semibold text-gray-700 mb-2">
                                                            Rule Type *
                                                        </label>
                                                        <select
                                                            name="ruleType"
                                                            value={
                                                                editRule.ruleType
                                                            }
                                                            onChange={
                                                                handleChangeEditRule
                                                            }
                                                            className="w-full border-2 border-gray-200 rounded-lg px-4 py-3 focus:border-indigo-500 focus:ring-2 focus:ring-indigo-200 transition-all"
                                                        >
                                                            <option value="TIME_BASED">
                                                                Time Based
                                                                Access
                                                            </option>
                                                            <option value="24/7_ACCESS">
                                                                24/7 Access
                                                            </option>
                                                        </select>
                                                    </div>
                                                    <div>
                                                        <label className="block text-sm font-semibold text-gray-700 mb-2">
                                                            Rule Details *
                                                        </label>
                                                        <input
                                                            name="ruleDetails"
                                                            value={
                                                                editRule.ruleDetails
                                                            }
                                                            onChange={
                                                                handleChangeEditRule
                                                            }
                                                            className="w-full border-2 border-gray-200 rounded-lg px-4 py-3 focus:border-indigo-500 focus:ring-2 focus:ring-indigo-200 transition-all"
                                                            placeholder="Enter rule description..."
                                                        />
                                                    </div>
                                                </div>
                                            </div>

                                            {/* Date & Time Settings */}
                                            <div className="bg-gray-50 rounded-xl p-6">
                                                <h4 className="text-lg font-semibold text-gray-800 mb-4 flex items-center gap-2">
                                                    <div className="w-2 h-2 bg-green-500 rounded-full"></div>
                                                    Date & Time Settings
                                                </h4>
                                                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                                                    <div>
                                                        <label className="block text-sm font-semibold text-gray-700 mb-2">
                                                            Start Date
                                                        </label>
                                                        <input
                                                            name="startDate"
                                                            type="date"
                                                            min={
                                                                new Date()
                                                                    .toISOString()
                                                                    .split(
                                                                        "T"
                                                                    )[0]
                                                            }
                                                            value={
                                                                editRule.startDate ||
                                                                ""
                                                            }
                                                            onChange={
                                                                handleChangeEditRule
                                                            }
                                                            className="w-full border-2 border-gray-200 rounded-lg px-4 py-3 focus:border-indigo-500 focus:ring-2 focus:ring-indigo-200 transition-all"
                                                        />
                                                    </div>
                                                    <div>
                                                        <label className="block text-sm font-semibold text-gray-700 mb-2">
                                                            End Date
                                                        </label>
                                                        <input
                                                            name="endDate"
                                                            type="date"
                                                            value={
                                                                editRule.endDate ||
                                                                ""
                                                            }
                                                            onChange={
                                                                handleChangeEditRule
                                                            }
                                                            className="w-full border-2 border-gray-200 rounded-lg px-4 py-3 focus:border-indigo-500 focus:ring-2 focus:ring-indigo-200 transition-all"
                                                        />
                                                    </div>
                                                    <div>
                                                        <label className="block text-sm font-semibold text-gray-700 mb-2">
                                                            Start Time
                                                        </label>
                                                        <input
                                                            name="startTime"
                                                            type="time"
                                                            value={
                                                                editRule.startTime ||
                                                                ""
                                                            }
                                                            onChange={
                                                                handleChangeEditRule
                                                            }
                                                            className="w-full border-2 border-gray-200 rounded-lg px-4 py-3 focus:border-indigo-500 focus:ring-2 focus:ring-indigo-200 transition-all"
                                                        />
                                                    </div>
                                                    <div>
                                                        <label className="block text-sm font-semibold text-gray-700 mb-2">
                                                            End Time
                                                        </label>
                                                        <input
                                                            name="endTime"
                                                            type="time"
                                                            value={
                                                                editRule.endTime ||
                                                                ""
                                                            }
                                                            onChange={
                                                                handleChangeEditRule
                                                            }
                                                            className="w-full border-2 border-gray-200 rounded-lg px-4 py-3 focus:border-indigo-500 focus:ring-2 focus:ring-indigo-200 transition-all"
                                                        />
                                                    </div>
                                                </div>
                                            </div>

                                            {/* Additional Settings */}
                                            <div className="bg-gray-50 rounded-xl p-6">
                                                <h4 className="text-lg font-semibold text-gray-800 mb-4 flex items-center gap-2">
                                                    <div className="w-2 h-2 bg-purple-500 rounded-full"></div>
                                                    Additional Settings
                                                </h4>
                                                <div className="space-y-6">
                                                    <div>
                                                        <label className="block text-sm font-semibold text-gray-700 mb-2">
                                                            Days of Week
                                                        </label>
                                                        <input
                                                            name="daysOfWeek"
                                                            value={
                                                                editRule.daysOfWeek ||
                                                                ""
                                                            }
                                                            onChange={
                                                                handleChangeEditRule
                                                            }
                                                            className="w-full border-2 border-gray-200 rounded-lg px-4 py-3 focus:border-indigo-500 focus:ring-2 focus:ring-indigo-200 transition-all"
                                                            placeholder="e.g. MON,TUE,WED,THU,FRI"
                                                        />
                                                        <p className="text-xs text-gray-500 mt-1">
                                                            Separate days with
                                                            commas (MON, TUE,
                                                            WED, etc.)
                                                        </p>
                                                    </div>
                                                    <div className="flex items-center gap-3">
                                                        <input
                                                            name="isActive"
                                                            type="checkbox"
                                                            checked={
                                                                !!editRule.isActive
                                                            }
                                                            onChange={
                                                                handleChangeEditRule
                                                            }
                                                            className="w-5 h-5 accent-indigo-500 rounded border-2 border-gray-300 focus:ring-2 focus:ring-indigo-200"
                                                        />
                                                        <label className="text-sm font-semibold text-gray-700">
                                                            Active Rule
                                                        </label>
                                                        <span
                                                            className={`ml-2 px-3 py-1 rounded-full text-xs font-semibold ${
                                                                editRule.isActive
                                                                    ? "bg-green-100 text-green-700"
                                                                    : "bg-gray-100 text-gray-600"
                                                            }`}
                                                        >
                                                            {editRule.isActive
                                                                ? "Active"
                                                                : "Inactive"}
                                                        </span>
                                                    </div>
                                                </div>
                                            </div>

                                            {/* Action Buttons */}
                                            <div className="flex gap-4 pt-4 border-t border-gray-200">
                                                <button
                                                    type="submit"
                                                    className="flex-1 bg-indigo-600 text-white px-6 py-3 rounded-lg font-semibold hover:bg-indigo-700 transition-all duration-200 shadow-lg hover:shadow-xl"
                                                >
                                                    Save Changes
                                                </button>
                                                <button
                                                    type="button"
                                                    onClick={handleCancelEdit}
                                                    className="flex-1 bg-gray-200 text-gray-700 px-6 py-3 rounded-lg font-semibold hover:bg-gray-300 transition-all duration-200"
                                                >
                                                    Cancel
                                                </button>
                                            </div>
                                        </form>
                                    ) : (
                                        <div className="space-y-6">
                                            {/* Basic Information */}
                                            <div className="bg-gray-50 rounded-xl p-6">
                                                <h4 className="text-lg font-semibold text-gray-800 mb-4 flex items-center gap-2">
                                                    <div className="w-2 h-2 bg-indigo-500 rounded-full"></div>
                                                    Basic Information
                                                </h4>
                                                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                                                    <div>
                                                        <label className="block text-sm font-semibold text-gray-600 mb-1">
                                                            Rule Type
                                                        </label>
                                                        <div className="text-gray-800 font-medium">
                                                            {viewRule.ruleType}
                                                        </div>
                                                    </div>
                                                    <div>
                                                        <label className="block text-sm font-semibold text-gray-600 mb-1">
                                                            Status
                                                        </label>
                                                        <span
                                                            className={`px-3 py-1 rounded-full text-xs font-semibold ${
                                                                viewRule.isActive
                                                                    ? "bg-green-100 text-green-700"
                                                                    : "bg-gray-100 text-gray-600"
                                                            }`}
                                                        >
                                                            {viewRule.isActive
                                                                ? "Active"
                                                                : "Inactive"}
                                                        </span>
                                                    </div>
                                                    <div className="md:col-span-2">
                                                        <label className="block text-sm font-semibold text-gray-600 mb-1">
                                                            Rule Details
                                                        </label>
                                                        <div className="text-gray-800 font-medium">
                                                            {
                                                                viewRule.ruleDetails
                                                            }
                                                        </div>
                                                    </div>
                                                </div>
                                            </div>

                                            {/* Date & Time Information */}
                                            <div className="bg-gray-50 rounded-xl p-6">
                                                <h4 className="text-lg font-semibold text-gray-800 mb-4 flex items-center gap-2">
                                                    <div className="w-2 h-2 bg-green-500 rounded-full"></div>
                                                    Date & Time Settings
                                                </h4>
                                                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                                                    <div>
                                                        <label className="block text-sm font-semibold text-gray-600 mb-1">
                                                            Start Date
                                                        </label>
                                                        <div className="text-gray-800 font-medium">
                                                            {viewRule.startDate ||
                                                                "Not set"}
                                                        </div>
                                                    </div>
                                                    <div>
                                                        <label className="block text-sm font-semibold text-gray-600 mb-1">
                                                            End Date
                                                        </label>
                                                        <div className="text-gray-800 font-medium">
                                                            {viewRule.endDate ||
                                                                "Not set"}
                                                        </div>
                                                    </div>
                                                    <div>
                                                        <label className="block text-sm font-semibold text-gray-600 mb-1">
                                                            Start Time
                                                        </label>
                                                        <div className="text-gray-800 font-medium">
                                                            {viewRule.startTime ||
                                                                "Not set"}
                                                        </div>
                                                    </div>
                                                    <div>
                                                        <label className="block text-sm font-semibold text-gray-600 mb-1">
                                                            End Time
                                                        </label>
                                                        <div className="text-gray-800 font-medium">
                                                            {viewRule.endTime ||
                                                                "Not set"}
                                                        </div>
                                                    </div>
                                                    <div className="md:col-span-2">
                                                        <label className="block text-sm font-semibold text-gray-600 mb-1">
                                                            Days of Week
                                                        </label>
                                                        <div className="text-gray-800 font-medium">
                                                            {viewRule.daysOfWeek ||
                                                                "Not set"}
                                                        </div>
                                                    </div>
                                                </div>
                                            </div>

                                            {/* Action Buttons */}
                                            <div className="flex gap-4 pt-4 border-t border-gray-200">
                                                <button
                                                    onClick={handleEditRule}
                                                    className="flex-1 bg-indigo-600 text-white px-6 py-3 rounded-lg font-semibold hover:bg-indigo-700 transition-all duration-200 shadow-lg hover:shadow-xl"
                                                >
                                                    Edit Rule
                                                </button>
                                            </div>
                                        </div>
                                    )}
                                </div>
                            </div>
                        )}
                        {loading ? (
                            <div className="flex items-center justify-center py-12">
                                <div className="flex items-center gap-3 text-gray-500">
                                    <div className="w-6 h-6 border-2 border-indigo-500 border-t-transparent rounded-full animate-spin"></div>
                                    <span className="text-lg">
                                        Loading rules...
                                    </span>
                                </div>
                            </div>
                        ) : rules.length === 0 ? (
                            <div className="flex flex-col items-center justify-center py-12 text-gray-400">
                                <div className="w-16 h-16 bg-gray-100 rounded-full flex items-center justify-center mb-4">
                                    <FaRegListAlt className="text-2xl" />
                                </div>
                                <h3 className="text-lg font-semibold mb-2">
                                    No rules found
                                </h3>
                                <p className="text-sm">
                                    Create your first rule to get started
                                </p>
                            </div>
                        ) : (
                            <div className="overflow-x-auto">
                                <table className="w-full text-sm border-2 border-gray-200 mt-2 rounded-xl overflow-hidden shadow-lg">
                                    <thead className="bg-gradient-to-r from-indigo-500 to-indigo-600 text-white">
                                        <tr>
                                            <th className="py-4 px-6 text-left font-semibold">
                                                #
                                            </th>
                                            <th className="py-4 px-6 text-left font-semibold">
                                                Rule Type
                                            </th>
                                            <th className="py-4 px-6 text-left font-semibold">
                                                Details
                                            </th>
                                            <th className="py-4 px-6 text-left font-semibold">
                                                Start Date
                                            </th>
                                            <th className="py-4 px-6 text-left font-semibold">
                                                End Date
                                            </th>
                                            <th className="py-4 px-6 text-left font-semibold">
                                                Status
                                            </th>
                                            <th className="py-4 px-6 text-center font-semibold">
                                                Actions
                                            </th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        {rules.map((rule, idx) => (
                                            <tr
                                                key={rule.id}
                                                className={`border-b border-gray-100 hover:bg-gray-50 transition-colors ${
                                                    !rule.isActive
                                                        ? "bg-gray-50 opacity-75"
                                                        : ""
                                                }`}
                                            >
                                                <td className="py-4 px-6 font-medium text-gray-700">
                                                    {idx + 1}
                                                </td>
                                                <td className="py-4 px-6">
                                                    <span className="inline-flex items-center px-3 py-1 rounded-full text-xs font-semibold bg-indigo-100 text-indigo-800">
                                                        {rule.ruleType}
                                                    </span>
                                                </td>
                                                <td className="py-4 px-6 max-w-xs">
                                                    <div
                                                        className="truncate"
                                                        title={rule.ruleDetails}
                                                    >
                                                        {rule.ruleDetails}
                                                    </div>
                                                </td>
                                                <td className="py-4 px-6 text-gray-700">
                                                    {rule.startDate || "-"}
                                                </td>
                                                <td className="py-4 px-6 text-gray-700">
                                                    {rule.endDate || "-"}
                                                </td>
                                                <td className="py-4 px-6">
                                                    <span
                                                        className={`inline-flex items-center px-3 py-1 rounded-full text-xs font-semibold ${
                                                            rule.isActive
                                                                ? "bg-green-100 text-green-800"
                                                                : "bg-gray-100 text-gray-600"
                                                        }`}
                                                    >
                                                        {rule.isActive
                                                            ? "Active"
                                                            : "Inactive"}
                                                    </span>
                                                </td>
                                                <td className="py-4 px-6">
                                                    <div className="flex items-center justify-center gap-3">
                                                        <button
                                                            className="p-2 text-blue-600 hover:text-blue-800 hover:bg-blue-50 rounded-lg transition-all duration-200"
                                                            title="View details"
                                                            onClick={() =>
                                                                handleViewRule(
                                                                    rule
                                                                )
                                                            }
                                                        >
                                                            <FaEye size={16} />
                                                        </button>
                                                        <button
                                                            className={`p-2 rounded-lg transition-all duration-200 ${
                                                                rule.isActive
                                                                    ? "text-green-600 hover:text-green-800 hover:bg-green-50"
                                                                    : "text-gray-400 hover:text-green-600 hover:bg-green-50"
                                                            }`}
                                                            title={
                                                                rule.isActive
                                                                    ? "Deactivate"
                                                                    : "Activate"
                                                            }
                                                            disabled={
                                                                deletingRuleId ===
                                                                rule.id
                                                            }
                                                            onClick={() =>
                                                                handleToggleActiveRule(
                                                                    rule
                                                                )
                                                            }
                                                        >
                                                            {rule.isActive ? (
                                                                <FaToggleOn
                                                                    size={18}
                                                                />
                                                            ) : (
                                                                <FaToggleOff
                                                                    size={18}
                                                                />
                                                            )}
                                                        </button>
                                                        <button
                                                            className="p-2 text-red-600 hover:text-red-800 hover:bg-red-50 rounded-lg transition-all duration-200"
                                                            title="Delete rule"
                                                            onClick={() =>
                                                                handleOpenModelDeleteControlPointRule(
                                                                    rule.id
                                                                )
                                                            }
                                                        >
                                                            <Delete className="w-4 h-4" />
                                                        </button>
                                                    </div>
                                                </td>
                                            </tr>
                                        ))}
                                    </tbody>
                                </table>
                            </div>
                        )}
                        {totalPages > 1 && (
                            <div className="flex justify-end items-center gap-2 mt-2">
                                <Pagination
                                    currentPage={page + 1}
                                    totalPage={totalPages}
                                    pageSize={pageSize}
                                    onPageClick={(p) => setPage(p - 1)}
                                />
                            </div>
                        )}
                    </div>
                )}

                {activeTab === 1 && (
                    <div>
                        <GuardScheduleCalendar
                            controlPointId={Number(id)}
                            customerPackageId={Number(customerPackageId)}
                        />
                    </div>
                )}
            </div>

            <ConfirmationModal
                isOpen={showModelDeleteControlPointRule}
                onClose={() => setShowModelDeleteControlPointRule(false)}
                onConfirm={handleConfirmDeleteControlPointRule}
                title={`Delete Control Point Rule ?`}
                message={`Are you sure you want to delete control point rule`}
            />
        </div>
    );
};

export default ControlPointDetailsPage;
