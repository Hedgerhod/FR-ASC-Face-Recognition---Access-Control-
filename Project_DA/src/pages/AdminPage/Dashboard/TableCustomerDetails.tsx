import type { IAverageRetention } from "@/types/dashboard.type";
import { formatDateValueDDMMYYYY } from "@/utils/utils";
import { Calendar } from "lucide-react";
interface ITableCustomerDetails {
    data: IAverageRetention[];
}
const TableCustomerDetails = ({ data }: ITableCustomerDetails) => {
    return (
        <div className="bg-white rounded-xl shadow-sm border border-gray-100 p-6">
            <h3 className="text-lg font-semibold text-gray-900 mb-4 flex items-center">
                <Calendar className="h-5 w-5 text-blue-600 mr-2" />
                Retention Days
            </h3>
            <div className="overflow-x-auto">
                <table className="w-full text-sm">
                    <thead>
                        <tr className="border-b border-gray-200">
                            <th className="text-left py-3 font-medium text-gray-700">
                                Customer ID
                            </th>
                            <th className="text-left py-3 font-medium text-gray-700">
                                First Payment
                            </th>
                            <th className="text-left py-3 font-medium text-gray-700">
                                Last Payment
                            </th>
                            <th className="text-center py-3 font-medium text-gray-700">
                                Retention Days (Day)
                            </th>
                        </tr>
                    </thead>
                    <tbody>
                        {data.map((item, index) => (
                            <tr
                                key={index}
                                className="border-b border-gray-100 hover:bg-gray-50"
                            >
                                <td className="py-3 font-medium text-gray-900">
                                    #{item.customerId}
                                </td>
                                <td className="py-3 text-gray-600">
                                    {item.firstPayment
                                        ? formatDateValueDDMMYYYY(
                                              item.firstPayment
                                          )
                                        : "N/A"}
                                </td>
                                <td className="py-3 text-gray-600">
                                    {item.lastPayment
                                        ? formatDateValueDDMMYYYY(
                                              item.lastPayment
                                          )
                                        : "N/A"}
                                </td>
                                <td className="py-3 text-center">
                                    <span
                                        className={`px-2 py-1 rounded-full text-xs font-medium ${
                                            item.retentionDays >= 20
                                                ? "bg-green-100 text-green-800"
                                                : item.retentionDays >= 14
                                                ? "bg-yellow-100 text-yellow-800"
                                                : "bg-red-100 text-red-800"
                                        }`}
                                    >
                                        {item.retentionDays} ngày
                                    </span>
                                </td>
                            </tr>
                        ))}
                    </tbody>
                </table>
            </div>
        </div>
    );
};

export default TableCustomerDetails;
