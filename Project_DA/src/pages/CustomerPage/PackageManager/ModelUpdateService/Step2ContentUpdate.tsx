import type { IDataUpdatePackage } from "@/types/servicePacket";
import { BsCashStack } from "react-icons/bs";

interface IStep2ConfirmUpdateProps {
    dataInfoUpdate: IDataUpdatePackage;
}

const Step2ConfirmUpdate = ({ dataInfoUpdate }: IStep2ConfirmUpdateProps) => {
    return (
        <div className="space-y-6">
            <div className="bg-gray-50 rounded-lg px-5 py-6 shadow-sm border border-gray-100">
                <h3 className="text-lg font-semibold text-gray-900 mb-4 pb-2 border-b border-gray-200 flex items-center gap-2">
                    <BsCashStack className="text-indigo-600 w-5 h-5" />
                    Confirm Payment Summary
                </h3>

                <p className="text-gray-600 mb-2">
                    To complete the upgrade to your new service package, please
                    review the final amount required below:
                </p>

                <div className="flex justify-between items-center mt-4">
                    <span className="text-base font-medium text-gray-800">
                        Final Amount to Pay:
                    </span>
                    <span className="text-3xl font-bold text-red-600">
                        {dataInfoUpdate.finalAmount.toLocaleString()}₫
                    </span>
                </div>
            </div>

            <div className="border border-blue-100 bg-blue-50 p-4 rounded-lg text-sm text-gray-700 leading-relaxed">
                <strong className="text-blue-800 block mb-1">Note:</strong>
                <p>{dataInfoUpdate.notes}</p>
            </div>
        </div>
    );
};

export default Step2ConfirmUpdate;
