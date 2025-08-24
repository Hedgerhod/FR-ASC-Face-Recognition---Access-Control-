import type { IDataConfirmDeactivateService } from "@/types/servicePacket";
import { formatDateValueDDMMYYYY } from "@/utils/utils";
import { CheckCircle } from "lucide-react";

interface IModelSuccessDeactivateProps {
    data: IDataConfirmDeactivateService;
    onCloseModel: () => void;
}

const ModelSuccessDeactivate = ({
    data,
    onCloseModel,
}: IModelSuccessDeactivateProps) => {
    return (
        <div className="fixed inset-0 z-50 bg-black/40 flex justify-center items-center px-8 font-[roboto]">
            <div className="bg-white w-full max-w-md rounded-2xl shadow-xl p-8 transition-all duration-300 animate-fade-in-up">
                <div className="flex flex-col items-center text-center space-y-4">
                    <div className="w-20 h-20 bg-green-50 rounded-full flex items-center justify-center mb-2 ring-8 ring-green-50/50">
                        <CheckCircle
                            className="w-10 h-10 text-green-600"
                            strokeWidth={1.5}
                        />
                    </div>
                    <h3 className="text-2xl font-bold text-gray-900">
                        Service Deactivated Successfully
                    </h3>
                    <p className="text-gray-500 mb-6 leading-relaxed text-sm">
                        Thank you for using my service. We appreciate your trust
                        and are sorry to see you go. If there was anything that
                        didn't meet your expectations, we sincerely apologize.
                    </p>
                </div>

                <div className="bg-green-50/60 border border-green-100 rounded-xl p-5 mb-6">
                    <h4 className="font-medium text-green-800 mb-3 text-xs uppercase tracking-wider flex items-center">
                        <span className="w-3 h-3 bg-green-400 rounded-full mr-2"></span>
                        Deactivation Summary
                    </h4>
                    <ul className="text-sm text-gray-700 space-y-2.5">
                        <li className="flex">
                            <span className="font-medium text-gray-600 min-w-[140px]">
                                Package Name:
                            </span>
                            <span className="text-gray-800">
                                Package-{data.packageName}
                            </span>
                        </li>
                        <li className="flex">
                            <span className="font-medium text-gray-600 min-w-[140px]">
                                Refund Processing:
                            </span>
                            <span className="text-gray-800">
                                {data.refundProcessingTime}
                            </span>
                        </li>
                        <li className="flex">
                            <span className="font-medium text-gray-600 min-w-[140px]">
                                Cancellation Date:
                            </span>
                            <span className="text-gray-800">
                                {formatDateValueDDMMYYYY(data.cancellationDate)}
                            </span>
                        </li>
                        <li className="flex">
                            <span className="font-medium text-gray-600 min-w-[140px]">
                                Reason:
                            </span>
                            <span className="text-gray-800 italic">
                                {data.cancellationReason}
                            </span>
                        </li>
                    </ul>
                </div>

                <button
                    className="hover:cursor-pointer w-full py-3 px-4 bg-green-600 hover:bg-green-700 text-white font-medium rounded-lg transition-colors duration-200 focus:outline-none focus:ring-2 focus:ring-green-500 focus:ring-offset-2"
                    onClick={onCloseModel}
                >
                    Close
                </button>
            </div>
        </div>
    );
};

export default ModelSuccessDeactivate;
