import LoadingData from "@/common/LoadingData";
import type { IDataChildrenBERegisterPackage } from "@/types/servicePacket";
import { memo } from "react";
import { MdEditSquare } from "react-icons/md";

export interface IServicePackageProps {
    loading: boolean;
    listPackagePurchased: IDataChildrenBERegisterPackage[];
    classNameProps?: string;
}
const ServicePackageTable = memo(
    ({
        loading,
        listPackagePurchased,
        classNameProps,
    }: IServicePackageProps) => {
        return (
            <table
                className={`text-sm text-left text-gray-700 w-full ${classNameProps}`}
            >
                <thead className="bg-gray-100 text-gray-500 uppercase text-xs">
                    <tr>
                        <th className="px-6 py-3 w-12 text-center">STT</th>
                        <th className="px-6 py-3 min-w-[100px]">
                            Package Name
                        </th>
                        <th className="px-6 py-3 min-w-[120px]">
                            Location Name
                        </th>
                        <th className="px-6 py-3 min-w-[120px]">Start Date</th>
                        <th className="px-6 py-3 min-w-[120px]">End Date</th>
                        <th className="px-6 py-3 w-24 text-center">Users</th>
                        <th className="px-6 py-3 min-w-[100px] text-center">
                            Price
                        </th>
                        <th className="px-6 py-3 w-28">Status</th>
                        <th className="px-6 py-3 min-w-[140px] text-center">
                            Discount Code
                        </th>
                        <th className="px-6 py-3 w-20 text-center">Action</th>
                    </tr>
                </thead>
                <tbody className="divide-y divide-gray-200 w-full">
                    {loading ? (
                        <tr>
                            <td colSpan={10} className="text-center py-6">
                                <LoadingData titleLoading="Loading package..."></LoadingData>
                            </td>
                        </tr>
                    ) : listPackagePurchased.length == 0 ? (
                        <tr>
                            <td
                                colSpan={10}
                                className="text-center py-6 text-gray-400 italic"
                            >
                                <span>
                                    No Package Service added yet or Click{" "}
                                    <b>View All</b> to get a list of Package
                                    Service Purchased.
                                </span>
                            </td>
                        </tr>
                    ) : (
                        listPackagePurchased.map(
                            (
                                packagePurchased: IDataChildrenBERegisterPackage,
                                idx
                            ) => (
                                <tr
                                    key={idx}
                                    className="hover:bg-gray-50 transition-colors duration-200 even:bg-gray-50/50"
                                >
                                    <td className="px-6 py-4 font-medium text-gray-900 whitespace-nowrap text-center">
                                        {idx + 1}
                                    </td>
                                    <td className="px-6 py-4 font-semibold text-blue-700 whitespace-nowrap">
                                        {packagePurchased.packageName}
                                    </td>
                                    <td className="px-6 py-4 text-gray-800 whitespace-nowrap">
                                        {packagePurchased.locationName}
                                    </td>
                                    <td className="px-6 py-4 text-gray-600 whitespace-nowrap">
                                        <span className="bg-blue-100 text-blue-800 rounded-xl px-2 py-1 text-sm font-medium">
                                            {packagePurchased.startDate}
                                        </span>
                                    </td>
                                    <td className="px-6 py-4 text-gray-600 whitespace-nowrap">
                                        <span className="bg-rose-100 text-rose-800 rounded-xl px-2 py-1 text-sm font-medium">
                                            {packagePurchased.endDate}
                                        </span>
                                    </td>

                                    <td className="px-6 py-4 text-gray-700 text-center">
                                        {packagePurchased.maxUsers}
                                    </td>
                                    <td className="px-6 py-4 text-green-600 text-center">
                                        {packagePurchased.fee.toLocaleString()}{" "}
                                        VND / Month
                                    </td>
                                    <td className="px-6 py-4 text-sm font-semibold whitespace-nowrap">
                                        <span
                                            className={`px-2 py-1 rounded-full text-white ${
                                                packagePurchased.status.toUpperCase() ===
                                                "ACTIVE"
                                                    ? "bg-green-500"
                                                    : "bg-red-500"
                                            }`}
                                        >
                                            {packagePurchased.status}
                                        </span>
                                    </td>
                                    <td className="px-6 py-4 italic text-gray-500 whitespace-nowrap text-center">
                                        {packagePurchased.discountCodeName ||
                                            "None"}
                                    </td>
                                    <td className="px-6 py-4 text-center">
                                        <button
                                            className="hover:cursor-pointer text-indigo-600 hover:text-indigo-900 transition-colors duration-200 p-1 rounded-md hover:bg-indigo-50"
                                            title="Edit"
                                        >
                                            <MdEditSquare className="h-5 w-5" />
                                        </button>
                                    </td>
                                </tr>
                            )
                        )
                    )}
                </tbody>
            </table>
        );
    }
);

export default ServicePackageTable;
