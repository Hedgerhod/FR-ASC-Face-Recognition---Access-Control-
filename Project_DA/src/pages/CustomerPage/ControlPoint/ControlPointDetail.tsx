import { useEffect, useState } from "react";
import type {
    IBECreateControlPoint,
    IRuleByControlPoint,
} from "@/types/controlPoint.type";
import { controlPointApi } from "@/service/customer/controlPoint.service";
import { FaTimes, FaMapMarkerAlt, FaRegListAlt, FaPlus } from "react-icons/fa";

interface ControlPointDetailProps {
    controlPoint: IBECreateControlPoint;
    onClose: () => void;
}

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

const ControlPointDetail = ({
    controlPoint,
    onClose,
}: ControlPointDetailProps) => {
    const [rules, setRules] = useState<IRuleByControlPoint[]>([]);
    const [loading, setLoading] = useState(false);
    const [showCreateRule, setShowCreateRule] = useState(false);
    const [ruleForm, setRuleForm] = useState({ ...defaultRuleForm });
    const [creating, setCreating] = useState(false);

    useEffect(() => {
        const fetchRules = async () => {
            setLoading(true);
            try {
                const res = await controlPointApi.get(
                    `control-point-rules/by-control-point/${controlPoint.id}`,
                    { withCredentials: true }
                );
                const arr = res.data?.data ?? res.data;
                setRules(Array.isArray(arr) ? arr : []);
            } catch {
                setRules([]);
            } finally {
                setLoading(false);
            }
        };
        fetchRules();
    }, [controlPoint.id]);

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
            await controlPointApi.post(
                "control-point-rules",
                {
                    controlPointId: controlPoint.id,
                    ...ruleForm,
                },
                {
                    withCredentials: true,
                    headers: {
                        "Content-Type": "application/json",
                    },
                }
            );
            setShowCreateRule(false);
            // Reload rules
            const res = await controlPointApi.get(
                `control-point-rules/by-control-point/${controlPoint.id}`,
                { withCredentials: true }
            );
            const arr = res.data?.data ?? res.data;
            setRules(Array.isArray(arr) ? arr : []);
        } catch {
            // handle error (toast...)
        } finally {
            setCreating(false);
        }
    };

    return (
        <div className="fixed inset-0 z-50 bg-black/40 flex justify-center items-center px-2">
            <div className="bg-white rounded-2xl shadow-2xl p-8 w-full max-w-3xl relative animate-fade-in">
                <button
                    className="absolute top-4 right-4 text-gray-400 hover:text-red-500 text-2xl"
                    onClick={onClose}
                    title="Close"
                >
                    <FaTimes />
                </button>
                <div className="flex items-center gap-3 mb-4">
                    <FaMapMarkerAlt className="text-indigo-500 text-2xl" />
                    <h2 className="text-2xl font-bold text-gray-800">
                        Control Point Details
                    </h2>
                </div>
                <div className="bg-gray-50 rounded-lg p-4 flex flex-col gap-2 mb-4">
                    <div className="font-semibold text-gray-700">Name:</div>
                    <div className="text-gray-900 text-lg">
                        {controlPoint.name}
                    </div>
                    <div className="font-semibold text-gray-700 mt-2">
                        Location:
                    </div>
                    <div className="text-gray-900">{controlPoint.location}</div>
                    <div className="font-semibold text-gray-700 mt-2">
                        Description:
                    </div>
                    <div className="text-gray-900">
                        {controlPoint.description}
                    </div>
                </div>
                <div className="mt-4">
                    <div className="flex items-center gap-2 mb-2">
                        <FaRegListAlt className="text-blue-500 text-xl" />
                        <span className="font-semibold text-gray-700 text-lg">
                            Control Point Rules
                        </span>
                        <button
                            className="ml-auto flex items-center gap-2 px-3 py-1 bg-indigo-600 text-white rounded hover:bg-indigo-700 transition text-sm"
                            onClick={handleOpenCreateRule}
                        >
                            <FaPlus /> Create
                        </button>
                    </div>
                    {showCreateRule && (
                        <form
                            className="bg-indigo-50 p-4 rounded-lg mb-4"
                            onSubmit={handleSubmitRule}
                        >
                            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                                <div>
                                    <label className="block text-sm font-medium mb-1">
                                        Rule Type
                                    </label>
                                    <select
                                        name="ruleType"
                                        value={ruleForm.ruleType}
                                        onChange={handleChangeRuleForm}
                                        className="w-full border rounded px-2 py-1"
                                    >
                                        <option value="TIME_BASED">
                                            TIME_BASED
                                        </option>
                                        <option value="24/7_ACCESS">
                                            24/7_ACCESS
                                        </option>
                                    </select>
                                </div>
                                <div>
                                    <label className="block text-sm font-medium mb-1">
                                        Rule Details
                                    </label>
                                    <input
                                        name="ruleDetails"
                                        value={ruleForm.ruleDetails}
                                        onChange={handleChangeRuleForm}
                                        className="w-full border rounded px-2 py-1"
                                        required
                                    />
                                </div>
                                <div>
                                    <label className="block text-sm font-medium mb-1">
                                        Start Date
                                    </label>
                                    <input
                                        type="date"
                                        name="startDate"
                                        value={ruleForm.startDate}
                                        onChange={handleChangeRuleForm}
                                        className="w-full border rounded px-2 py-1"
                                    />
                                </div>
                                <div>
                                    <label className="block text-sm font-medium mb-1">
                                        End Date
                                    </label>
                                    <input
                                        type="date"
                                        name="endDate"
                                        value={ruleForm.endDate}
                                        onChange={handleChangeRuleForm}
                                        className="w-full border rounded px-2 py-1"
                                    />
                                </div>
                                <div>
                                    <label className="block text-sm font-medium mb-1">
                                        Start Time
                                    </label>
                                    <input
                                        type="time"
                                        name="startTime"
                                        value={ruleForm.startTime}
                                        onChange={handleChangeRuleForm}
                                        className="w-full border rounded px-2 py-1"
                                    />
                                </div>
                                <div>
                                    <label className="block text-sm font-medium mb-1">
                                        End Time
                                    </label>
                                    <input
                                        type="time"
                                        name="endTime"
                                        value={ruleForm.endTime}
                                        onChange={handleChangeRuleForm}
                                        className="w-full border rounded px-2 py-1"
                                    />
                                </div>
                                <div className="md:col-span-2">
                                    <label className="block text-sm font-medium mb-1">
                                        Days of Week (e.g. MON,TUE,WED)
                                    </label>
                                    <input
                                        name="daysOfWeek"
                                        value={ruleForm.daysOfWeek}
                                        onChange={handleChangeRuleForm}
                                        className="w-full border rounded px-2 py-1"
                                    />
                                </div>
                                <div className="flex items-center gap-2 md:col-span-2">
                                    <input
                                        type="checkbox"
                                        name="isActive"
                                        checked={ruleForm.isActive}
                                        onChange={handleChangeRuleForm}
                                    />
                                    <label className="text-sm">Active</label>
                                </div>
                            </div>
                            <div className="flex gap-2 mt-4">
                                <button
                                    type="submit"
                                    className="bg-indigo-600 text-white px-4 py-2 rounded hover:bg-indigo-700 transition"
                                    disabled={creating}
                                >
                                    {creating ? "Creating..." : "Create"}
                                </button>
                                <button
                                    type="button"
                                    className="bg-gray-200 text-gray-700 px-4 py-2 rounded hover:bg-gray-300 transition"
                                    onClick={handleCloseCreateRule}
                                    disabled={creating}
                                >
                                    Cancel
                                </button>
                            </div>
                        </form>
                    )}
                    {loading ? (
                        <div className="text-gray-500 italic">Loading...</div>
                    ) : rules.length === 0 ? (
                        <div className="text-gray-400 italic">
                            No rules found.
                        </div>
                    ) : (
                        <div className="overflow-x-auto">
                            <table className="w-full text-sm border mt-2 rounded-lg overflow-hidden">
                                <thead className="bg-indigo-50">
                                    <tr>
                                        <th className="py-2 px-3 text-left">
                                            STT
                                        </th>
                                        <th className="py-2 px-3 text-left">
                                            Rule Type
                                        </th>
                                        <th className="py-2 px-3 text-left">
                                            Details
                                        </th>
                                        <th className="py-2 px-3 text-left">
                                            Start Date
                                        </th>
                                        <th className="py-2 px-3 text-left">
                                            End Date
                                        </th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {rules.map((rule, idx) => (
                                        <tr
                                            key={rule.id}
                                            className="even:bg-gray-50"
                                        >
                                            <td className="py-1 px-3">
                                                {idx + 1}
                                            </td>
                                            <td className="py-1 px-3 font-semibold">
                                                {rule.ruleType}
                                            </td>
                                            <td className="py-1 px-3">
                                                {rule.ruleDetails}
                                            </td>
                                            <td className="py-1 px-3">
                                                {rule.startDate}
                                            </td>
                                            <td className="py-1 px-3">
                                                {rule.endDate}
                                            </td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>
                    )}
                </div>
            </div>
        </div>
    );
};

export default ControlPointDetail;
