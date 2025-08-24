import LoadingData from "@/common/LoadingData";
import type { IAccessLogDetail } from "@/types/accessControl.type";
import { formatedHHMMDDMMYYYY } from "@/utils/utils";
interface ITableAccessLogProps {
    loading: boolean;
    dataLog: IAccessLogDetail[];
}

const TableAccessLog = ({ loading, dataLog }: ITableAccessLogProps) => {
    return (
        <>
            <table className="text-sm text-left text-gray-700 w-full">
                <thead className="bg-gray-100 text-gray-500 uppercase text-xs">
                    <tr className="text-center">
                        <th className="px-6 py-3r">STT</th>
                        <th className="px-6 py-3">Zone</th>
                        <th className="px-6 py-3">Access Time</th>
                        <th className="px-6 py-3">Status</th>
                    </tr>
                </thead>
                <tbody className="divide-y divide-gray-200 w-full">
                    {loading ? (
                        <tr>
                            <td colSpan={6} className="text-center py-6">
                                <LoadingData titleLoading="Loading data ..."></LoadingData>
                            </td>
                        </tr>
                    ) : dataLog.length == 0 ? (
                        <tr>
                            <td
                                colSpan={7}
                                className="text-center py-6 text-gray-400 italic"
                            >
                                <span>
                                    No log added yet or Click <b>View All</b> to
                                    get a list of Employees
                                </span>
                            </td>
                        </tr>
                    ) : (
                        dataLog.map((emp, idx) => (
                            <tr
                                key={idx}
                                className="hover:bg-gray-50 transition-colors duration-200 hover:cursor-pointer even:bg-gray-50/50 text-center"
                            >
                                <td className="px-6 py-4 font-medium text-gray-900 whitespace-nowrap text-center">
                                    {idx + 1}
                                </td>

                                <td className="px-6 py-4 text-gray-700 font-medium">
                                    {emp.controlPointName}
                                </td>

                                <td className="px-6 py-4 text-gray-500 whitespace-nowrap">
                                    {formatedHHMMDDMMYYYY(emp.accessTime)}
                                </td>

                                <td className="px-6 py-4 text-center">
                                    <span
                                        className={`text-xs font-semibold px-3 py-1 rounded-full ${
                                            emp.accessResult === "GRANTED"
                                                ? "bg-green-100 text-green-800 hover:bg-green-200"
                                                : "bg-red-100 text-red-800 hover:bg-red-200"
                                        } transition-colors duration-200`}
                                    >
                                        {emp.accessResult === "GRANTED"
                                            ? "GRANTED"
                                            : "DENIED "}
                                    </span>
                                </td>
                            </tr>
                        ))
                    )}
                </tbody>
            </table>
        </>
    );
};

export default TableAccessLog;
