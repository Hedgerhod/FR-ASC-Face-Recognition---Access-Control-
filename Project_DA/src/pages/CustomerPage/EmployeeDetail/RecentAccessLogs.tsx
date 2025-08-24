import { useSelector } from "react-redux";
import { selectDataAccessLogByPersonId } from "../LogManagement/LogManagement.slice";
import { formatedHHMMDDMMYYYY } from "@/utils/utils";
import { FaDoorOpen } from "react-icons/fa";

const RecentAccessLogs = () => {
    const logs = useSelector(selectDataAccessLogByPersonId);

    return (
        <div className="mb-10">
            <h4 className="text-lg font-semibold mb-4 text-gray-800">
                Recent Access Logs{" "}
                <span className="text-sm text-gray-500">({logs.length})</span>
            </h4>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                {logs.map((log, idx) => (
                    <div
                        key={idx}
                        className="flex items-center gap-4 bg-white ring-1 ring-gray-200 rounded-xl p-4 shadow-sm text-sm text-gray-700 transition hover:shadow-md"
                    >
                        <FaDoorOpen className="text-indigo-500 w-5 h-5" />

                        <div className="flex-1">
                            <div className="font-medium text-gray-800">
                                {formatedHHMMDDMMYYYY(log.accessTime)} –{" "}
                                {log.controlPointName}
                            </div>
                            <div className="mt-1">
                                <span
                                    className={`inline-block px-2 py-0.5 rounded-full text-xs font-semibold ring-1 ${
                                        log.accessResult === "GRANTED"
                                            ? "bg-green-100 text-green-700 ring-green-300"
                                            : "bg-red-100 text-red-700 ring-red-300"
                                    }`}
                                >
                                    {log.accessResult}
                                </span>
                            </div>
                        </div>
                    </div>
                ))}
            </div>
        </div>
    );
};

export default RecentAccessLogs;
