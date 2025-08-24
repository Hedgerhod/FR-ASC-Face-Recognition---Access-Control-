import { Calendar, Users, Tag, Clock, AlertTriangle, Info } from "lucide-react";
import { FaMoneyBill, FaTimes } from "react-icons/fa";
import { formatDateValueDDMMYYYY } from "@/utils/utils";
import { useDispatch, useSelector } from "react-redux";
import { selectInfoDataRenew, selectLoading } from "../PackageManager.slice";
import type { AppDispatch } from "@/store/store";
import {
    handleCancelRenewServicePackageThunk,
    handleConfirmRenewServicePackageThunk,
} from "../PackageManager.thunk";
import { toast } from "react-toastify";
import Loading from "@/common/Loading";

interface IModelRenewPackage {
    onCloseModel: () => void;
}
const ModelRenewPackage = ({ onCloseModel }: IModelRenewPackage) => {
    const isLoading = useSelector(selectLoading);
    const data = useSelector(selectInfoDataRenew);
    const dispatch = useDispatch<AppDispatch>();
    const handleCancelModel = async () => {
        await dispatch(handleCancelRenewServicePackageThunk(data.renewalToken));
        toast.info("Package renewal cancelled successfully");
        onCloseModel();
    };

    const handleConfirmRenewPackage = async () => {
        const resultAction = await dispatch(
            handleConfirmRenewServicePackageThunk(data.renewalToken)
        );
        if (
            handleConfirmRenewServicePackageThunk.fulfilled.match(resultAction)
        ) {
            resultAction.payload.match({
                ok: (value) => {
                    window.location.href = value.data.approvalUrl;
                },
                err: (error) => {
                    toast.error(error.message);
                },
            });
        }
    };

    return (
        <div className="fixed inset-0 z-50 bg-black/40 flex justify-center items-center px-4 font-roboto">
            {isLoading && <Loading></Loading>}
            <div className="bg-white rounded-xl shadow-2xl w-full max-w-4xl overflow-hidden">
                <div className="p-6 max-h-[95vh] overflow-y-auto">
                    <div className="flex items-center justify-between mb-6">
                        <h2 className="text-2xl font-bold text-gray-900">
                            Renew Package
                        </h2>
                        <button
                            className="hover:cursor-pointer text-gray-400 hover:text-gray-600 transition-colors p-2 hover:bg-gray-100 rounded-full"
                            title="Close Modal"
                            onClick={handleCancelModel}
                        >
                            <FaTimes className="w-5 h-5" />
                        </button>
                    </div>
                    {!data.packageChanges ? (
                        <div className="bg-green-50 border border-green-200 rounded-lg p-4 mb-6">
                            <div className="flex items-start gap-3">
                                <Info className="w-5 h-5 text-green-600 mt-0.5 flex-shrink-0" />
                                <div>
                                    <h4 className="font-medium text-green-800 mb-1">
                                        No Changes in Package Configuration
                                    </h4>
                                    <p className="text-sm text-green-700">
                                        You are renewing the same package with
                                        no configuration changes.
                                    </p>
                                </div>
                            </div>
                        </div>
                    ) : (
                        <div className="bg-amber-50 border border-amber-200 rounded-lg p-4 mb-6">
                            <div className="flex items-start gap-3">
                                <AlertTriangle className="w-5 h-5 text-amber-600 mt-0.5 flex-shrink-0" />
                                <div>
                                    <h4 className="font-medium text-amber-800 mb-1">
                                        Package Configuration Changed
                                    </h4>
                                    <p className="text-sm text-amber-700">
                                        {data.packageChanges &&
                                            data.packageChanges
                                                .changeDescription}
                                    </p>
                                </div>
                            </div>
                        </div>
                    )}

                    <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-6">
                        <div className="bg-gray-50 rounded-lg p-5">
                            <h3 className="text-lg font-semibold text-gray-900 mb-4 flex items-center gap-2">
                                <Tag className="w-4 h-4 text-blue-600" />
                                Current Package
                            </h3>
                            <div className="space-y-3">
                                <div className="flex justify-between items-center">
                                    <span className="text-gray-600">
                                        Package Name
                                    </span>
                                    <span className="font-medium text-gray-900">
                                        {data.packageName}
                                    </span>
                                </div>
                                <div className="flex justify-between items-center">
                                    <span className="text-gray-600 flex items-center gap-1">
                                        <Users className="w-3 h-3" />
                                        Max Users
                                    </span>
                                    <span className="font-medium text-gray-900">
                                        {data.maxUsers}
                                    </span>
                                </div>
                                <div className="flex justify-between items-center">
                                    <span className="text-gray-600 flex items-center gap-1">
                                        <Calendar className="w-3 h-3" />
                                        Current End Date
                                    </span>
                                    <span className="font-medium text-gray-900">
                                        {formatDateValueDDMMYYYY(
                                            data.currentEndDate
                                        )}
                                    </span>
                                </div>
                                <div className="flex justify-between items-center">
                                    <span className="text-gray-600 flex items-center gap-1">
                                        <Clock className="w-3 h-3" />
                                        Duration
                                    </span>
                                    <span className="font-medium text-gray-900">
                                        {data.currentDurationMonths} month(s)
                                    </span>
                                </div>
                            </div>
                        </div>

                        <div className="bg-blue-50 rounded-lg p-5">
                            <h3 className="text-lg font-semibold text-gray-900 mb-4 flex items-center gap-2">
                                <Calendar className="w-4 h-4 text-blue-600" />
                                Renewal Details
                            </h3>
                            <div className="space-y-3">
                                <div className="flex justify-between items-center">
                                    <span className="text-gray-600">
                                        Renewal Duration
                                    </span>
                                    <span className="font-medium text-gray-900">
                                        {data.renewalDurationMonths} month(s)
                                    </span>
                                </div>
                                <div className="flex justify-between items-center">
                                    <span className="text-gray-600">
                                        New End Date
                                    </span>
                                    <span className="font-medium text-green-700 bg-green-100 px-2 py-1 rounded text-sm">
                                        {formatDateValueDDMMYYYY(
                                            data.newEndDate
                                        )}
                                    </span>
                                </div>
                            </div>
                        </div>
                    </div>

                    {data.packageChanges?.hasChanges && (
                        <div className="bg-white border border-gray-200 rounded-lg p-5 mb-6">
                            <h3 className="text-lg font-semibold text-gray-900 mb-4 flex items-center gap-2">
                                <Info className="w-4 h-4 text-blue-600" />
                                Package Changes
                            </h3>
                            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                                {data.packageChanges.feeChanged && (
                                    <div className="text-center p-3 bg-red-50 rounded-lg border border-red-200">
                                        <div className="text-sm text-gray-600 mb-1">
                                            Package Fee
                                        </div>
                                        <div className="flex items-center justify-center gap-2">
                                            <span className="text-red-600 line-through text-sm">
                                                {data.packageChanges.oldFee.toLocaleString()}
                                            </span>
                                            <span className="text-green-600 font-medium">
                                                {data.packageChanges.newFee.toLocaleString()}
                                            </span>
                                        </div>
                                    </div>
                                )}
                                {!data.packageChanges.maxUsersChanged && (
                                    <div className="text-center p-3 bg-gray-50 rounded-lg">
                                        <div className="text-sm text-gray-600 mb-1">
                                            Max Users
                                        </div>
                                        <div className="text-gray-800 font-medium">
                                            {data.packageChanges.oldMaxUsers}{" "}
                                            (No change)
                                        </div>
                                    </div>
                                )}
                            </div>
                        </div>
                    )}

                    <div className="bg-gradient-to-r from-indigo-50 to-blue-50 rounded-lg p-5 mb-6">
                        <h3 className="text-lg font-semibold text-gray-900 mb-4 flex items-center gap-2">
                            <FaMoneyBill className="w-4 h-4 text-green-600" />
                            Pricing Summary
                        </h3>
                        <div className="space-y-3">
                            <div className="flex justify-between items-center">
                                <span className="text-gray-700">
                                    Renewal Amount
                                </span>
                                <span className="font-medium text-gray-900">
                                    {data.renewalAmount.toLocaleString()}
                                </span>
                            </div>
                            {data.discountAmount > 0 ? (
                                <>
                                    <div className="flex justify-between items-center text-green-600">
                                        <span>
                                            Discount ({data.discountCodeName})
                                        </span>
                                        <span>
                                            -
                                            {data.discountAmount.toLocaleString()}
                                        </span>
                                    </div>
                                </>
                            ) : (
                                <div className="flex justify-between items-center text-gray-500">
                                    <span>Discount</span>
                                    <span>No discount applied</span>
                                </div>
                            )}
                            <div className="border-t border-gray-300 pt-3">
                                <div className="flex justify-between items-center">
                                    <span className="text-lg font-semibold text-gray-900">
                                        Final Amount
                                    </span>
                                    <span className="text-xl font-bold text-indigo-600">
                                        {data.finalAmount.toLocaleString()}
                                    </span>
                                </div>
                            </div>
                        </div>
                    </div>

                    {data.notes && (
                        <div className="bg-blue-50 border border-blue-200 rounded-lg p-4 mb-6">
                            <h4 className="font-medium text-blue-800 mb-2 flex items-center gap-2">
                                <Info className="w-4 h-4" />
                                Important Notes
                            </h4>
                            <p className="text-sm text-blue-700">
                                {data.notes}
                            </p>
                        </div>
                    )}

                    <div className="flex flex-col sm:flex-row justify-end gap-3 pt-4 border-t border-gray-200">
                        <button
                            className="hover:cursor-pointer px-6 py-2.5 text-gray-700 border border-gray-300 rounded-lg font-medium hover:bg-gray-50 transition-colors"
                            onClick={handleCancelModel}
                        >
                            Cancel
                        </button>
                        <button
                            className="hover:cursor-pointer px-6 py-2.5 bg-indigo-600 text-white rounded-lg font-medium hover:bg-indigo-700 transition-colors shadow-sm"
                            onClick={handleConfirmRenewPackage}
                        >
                            Confirm & Proceed
                        </button>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default ModelRenewPackage;
