import type { IDataDeactivateQuote } from "@/types/servicePacket";
import { formatDateValueDDMMYYYY } from "@/utils/utils";
import {
    AlertTriangle,
    Calendar,
    Clock,
    Package,
    TrendingUp,
    Info,
} from "lucide-react";
import { FaMoneyBill } from "react-icons/fa";
import { FaMoneyBill1 } from "react-icons/fa6";

interface IStep2ContentProps {
    packageData: IDataDeactivateQuote;
    selectedReason: string;
}

const Step2Content = ({ packageData, selectedReason }: IStep2ContentProps) => {
    return (
        <div className="space-y-6">
            <>
                <div className="text-center mb-6 font-[roboto]">
                    <h3 className="text-xl font-semibold text-gray-900 mb-2">
                        Review Package Details & Refund Information
                    </h3>
                    <p className="text-gray-600 text-sm">
                        Please review the package information and understand
                        <br />
                        the financial impact of deactivation
                    </p>
                </div>

                {packageData.eligibleForRefund ? (
                    <div className="bg-green-50 border border-green-200 rounded-lg p-4 mb-6">
                        <div className="flex items-start">
                            <TrendingUp className="w-5 h-5 text-green-600 mt-0.5 mr-3 flex-shrink-0" />
                            <div>
                                <h4 className="font-medium text-green-800">
                                    Refund Available
                                </h4>
                                <p className="text-sm text-green-700 mt-1">
                                    You are eligible for a refund of{" "}
                                    {Math.floor(
                                        packageData.finalRefundAmount
                                    ).toLocaleString()}{" "}
                                    VND ({packageData.refundPercentage} % of
                                    remaining value)
                                </p>
                            </div>
                        </div>
                    </div>
                ) : (
                    <div className="bg-red-50 border border-red-200 rounded-lg p-4 mb-6">
                        <div className="flex items-start">
                            <AlertTriangle className="w-5 h-5 text-red-600 mt-0.5 mr-3 flex-shrink-0" />
                            <div>
                                <h4 className="font-medium text-red-800">
                                    No Refund Available
                                </h4>
                                <p className="text-sm text-red-700 mt-1">
                                    {packageData.refundEligibilityReason}
                                </p>
                            </div>
                        </div>
                    </div>
                )}

                <div className="grid grid-cols-2 gap-4">
                    <div className="bg-gray-50 rounded-lg p-4">
                        <div className="flex items-center mb-2">
                            <Package className="w-5 h-5 text-gray-600 mr-2" />
                            <span className="font-medium text-gray-900">
                                Package Name
                            </span>
                        </div>
                        <span className="text-lg font-semibold text-gray-800">
                            {packageData.packageName}
                        </span>
                    </div>

                    <div className="bg-gray-50 rounded-lg p-4">
                        <div className="flex items-center mb-2">
                            <FaMoneyBill className="w-5 h-5 text-gray-600 mr-2" />
                            <span className="font-medium text-gray-900">
                                Original Fee
                            </span>
                        </div>
                        <span className="text-lg font-semibold text-gray-800">
                            {packageData.originalFee.toLocaleString()}
                        </span>
                    </div>

                    <div className="bg-gray-50 rounded-lg p-4">
                        <div className="flex items-center mb-2">
                            <Calendar className="w-5 h-5 text-gray-600 mr-2" />
                            <span className="font-medium text-gray-900">
                                Start Date
                            </span>
                        </div>
                        <span className="text-lg font-semibold text-gray-800">
                            {formatDateValueDDMMYYYY(packageData.startDate)}
                        </span>
                    </div>

                    <div className="bg-gray-50 rounded-lg p-4">
                        <div className="flex items-center mb-2">
                            <Calendar className="w-5 h-5 text-gray-600 mr-2" />
                            <span className="font-medium text-gray-900">
                                End Date
                            </span>
                        </div>
                        <span className="text-lg font-semibold text-gray-800">
                            {formatDateValueDDMMYYYY(packageData.endDate)}
                        </span>
                    </div>
                </div>

                <div className="bg-blue-50 border border-blue-200 rounded-lg p-4">
                    <h4 className="font-medium text-blue-800 mb-3 flex items-center">
                        <Clock className="w-5 h-5 mr-2" />
                        Usage Summary
                    </h4>
                    <div className="grid grid-cols-3 gap-4">
                        <div className="text-center">
                            <div className="text-2xl font-bold text-blue-600">
                                {packageData.usedDays}
                            </div>
                            <div className="text-sm text-blue-700">
                                Months Used
                            </div>
                        </div>
                        <div className="text-center">
                            <div className="text-2xl font-bold text-blue-600">
                                {packageData.remainingDays}
                            </div>
                            <div className="text-sm text-blue-700">
                                Months Remaining
                            </div>
                        </div>
                        <div className="text-center">
                            <div className="text-2xl font-bold text-blue-600">
                                {packageData.totalDays}
                            </div>
                            <div className="text-sm text-blue-700">
                                Total Months
                            </div>
                        </div>
                    </div>
                </div>

                <div className="bg-gray-50 rounded-lg p-4">
                    <h4 className="font-medium text-gray-900 mb-3 flex items-center">
                        <FaMoneyBill1 className="w-5 h-5 mr-2" />
                        Financial Breakdown
                    </h4>
                    <div className="space-y-2">
                        <div className="flex justify-between">
                            <span className="text-gray-600">Month Rate:</span>
                            <span className="font-medium">
                                {packageData.dailyRate}
                            </span>
                        </div>
                        <div className="flex justify-between">
                            <span className="text-gray-600">
                                Remaining Value:
                            </span>
                            <span className="font-medium">
                                {packageData.remainingValue}
                            </span>
                        </div>
                        <div className="flex justify-between">
                            <span className="text-gray-600">
                                Refund Percentage:
                            </span>
                            <span className="font-medium">
                                {packageData.refundPercentage}%
                            </span>
                        </div>
                        <div className="flex justify-between">
                            <span className="text-gray-600">
                                Refund Amount:
                            </span>
                            <span className="font-medium">
                                {packageData.refundAmount}
                            </span>
                        </div>
                        <div className="flex justify-between">
                            <span className="text-gray-600">
                                Operational Cost:
                            </span>
                            <span className="font-medium text-red-600">
                                -{packageData.operationalCost}
                            </span>
                        </div>
                        <div className="border-t pt-2 mt-2">
                            <div className="flex justify-between">
                                <span className="font-semibold text-gray-900">
                                    Final Refund Amount:
                                </span>
                                <span className="font-bold text-lg text-green-600">
                                    {Math.floor(
                                        packageData.finalRefundAmount
                                    ).toLocaleString()}{" "}
                                    VND
                                </span>
                            </div>
                        </div>
                    </div>
                </div>

                <div className="bg-amber-50 border border-amber-200 rounded-lg p-4">
                    <div className="flex items-start">
                        <Info className="w-5 h-5 text-amber-600 mt-0.5 mr-3 flex-shrink-0" />
                        <div>
                            <h4 className="font-medium text-amber-800">
                                Cancellation Token
                            </h4>
                            <p className="text-sm text-amber-700 mt-1">
                                This cancellation request will expire on{" "}
                                {packageData.tokenExpiresAt}
                            </p>
                        </div>
                    </div>
                </div>

                <div className="bg-gray-50 rounded-lg p-4">
                    <h4 className="font-medium text-gray-900 mb-2">
                        Reason Deactivate Package :
                    </h4>
                    <p className="text-gray-700">{selectedReason}</p>
                </div>

                {packageData.message && (
                    <div className="bg-blue-50 border border-blue-200 rounded-lg p-4">
                        <h4 className="font-medium text-blue-800 mb-2">
                            Additional Information
                        </h4>
                        <p className="text-blue-700 text-sm">
                            {packageData.message}
                        </p>
                    </div>
                )}
            </>
        </div>
    );
};

export default Step2Content;
