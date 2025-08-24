import type {
    IDataChildrenBERegisterPackage,
    IDataUpdatePackage,
    IPackageComparison,
} from "@/types/servicePacket";
import { formatDateValueDDMMYYYY } from "@/utils/utils";
import { ArrowRight } from "lucide-react";
import { FaMoneyBillWave, FaRegCalendarAlt } from "react-icons/fa";
import { MdAccessTime, MdPeople, MdTitle } from "react-icons/md";
interface IStep1ContentUpdateProps {
    dataDetail: IDataChildrenBERegisterPackage;
    dataInfoUpdate: IDataUpdatePackage;
}
const Step1ContentUpdate = ({
    dataDetail,
    dataInfoUpdate,
}: IStep1ContentUpdateProps) => {
    const dataComparison: IPackageComparison[] = [
        {
            icon: <MdTitle />,
            label: "Name",
            oldValue: dataDetail.packageName,
            newValue: dataInfoUpdate.newPackageName,
        },
        {
            icon: <MdPeople />,
            label: "Max Users",
            oldValue: String(dataDetail.maxUsers),
            newValue: String(dataInfoUpdate.newMaxUsers),
        },
        {
            icon: <FaRegCalendarAlt />,
            label: "End Date",
            oldValue: String(formatDateValueDDMMYYYY(dataDetail.endDate)),
            newValue: String(
                formatDateValueDDMMYYYY(dataInfoUpdate.newEndDate)
            ),
        },
        {
            icon: <FaMoneyBillWave />,
            label: "Fee",
            oldValue: `${dataDetail.fee.toLocaleString()} VNĐ`,
            newValue: `${dataInfoUpdate.newPackageFee.toLocaleString()} VNĐ`,
        },
        {
            icon: <MdAccessTime />,
            label: "Duration",
            oldValue: `${
                +new Date(dataDetail.endDate).getMonth() -
                +new Date(dataDetail.startDate).getMonth()
            } month(s)`,
            newValue: `${dataInfoUpdate.newDurationMonths} month(s)`,
        },
    ];
    return (
        <>
            <div className="bg-gray-50 rounded-lg px-5 py-2 mb-6">
                <h3 className="text-lg font-semibold text-gray-900 mb-4 pb-2 border-b border-gray-200">
                    Package Upgrade Details
                </h3>

                <div className="space-y-4">
                    {dataComparison.map(
                        ({
                            icon,
                            label,
                            oldValue,
                            newValue,
                        }: IPackageComparison) => (
                            <div
                                key={label}
                                className="flex items-center justify-between bg-white rounded-xl shadow-sm px-4 py-3 border border-gray-100 hover:shadow-md transition"
                            >
                                <div className="flex items-center space-x-2 w-1/4">
                                    <div className="text-indigo-500 text-xl">
                                        {icon}
                                    </div>
                                    <div className="text-gray-700 font-medium">
                                        {label}
                                    </div>
                                </div>

                                <div className="text-right w-1/4 text-gray-400 line-through">
                                    {oldValue}
                                </div>

                                <div className="flex justify-center w-1/12">
                                    <ArrowRight className="text-gray-400 w-4 h-4" />
                                </div>

                                <div className="text-left w-1/4 text-indigo-600 font-semibold">
                                    {newValue}
                                </div>
                            </div>
                        )
                    )}
                </div>
            </div>
            <div className="bg-gray-50 rounded-lg px-5 py-4 mb-6">
                <h3 className="text-lg font-semibold text-gray-900 mb-4 pb-2 border-b border-gray-200">
                    Payment Summary
                </h3>

                <div className="space-y-3">
                    <div className="flex justify-between">
                        <span className="text-gray-600">Remaining Value:</span>
                        <span>
                            {dataInfoUpdate.remainingValue.toLocaleString()}₫
                        </span>
                    </div>
                    <div className="flex justify-between">
                        <span className="text-gray-600">Upgrade Amount:</span>
                        <span>
                            {dataInfoUpdate.upgradeAmount.toLocaleString()}₫
                        </span>
                    </div>
                    <div className="flex justify-between pt-2 border-t border-gray-200">
                        <span className="font-medium">Final Amount:</span>
                        <span className="text-red-600 font-semibold">
                            {dataInfoUpdate.finalAmount.toLocaleString()}₫
                        </span>
                    </div>
                </div>
            </div>

            <div className="border border-blue-100 bg-blue-50 p-4 rounded-lg text-sm text-gray-700 leading-relaxed mb-6">
                <strong className="text-blue-800 block mb-1">Note:</strong>
                {dataInfoUpdate.notes}
            </div>
        </>
    );
};

export default Step1ContentUpdate;
