import { FaTimes } from "react-icons/fa";
import StepIndicator from "@/components/Package/StepIndicator";
import { useState } from "react";
import { stepsUpdatePackage } from "@/data/ServicePackage.data";
import type { IDataChildrenBERegisterPackage } from "@/types/servicePacket";
import { useDispatch, useSelector } from "react-redux";
import { selectInfoDataUpdate, selectLoading } from "../PackageManager.slice";
import Step1ContentUpdate from "./Step1ContentUpdate";
import Step2ConfirmUpdate from "./Step2ContentUpdate";
import type { AppDispatch } from "@/store/store";
import {
    handleCancelUpdateServicePackageThunk,
    handleConfirmUpdateServicePackageThunk,
} from "../PackageManager.thunk";
import { toast } from "react-toastify";
import Loading from "@/common/Loading";

interface IModelUpdateServicePackageProps {
    dataDetail: IDataChildrenBERegisterPackage;
    onCancel: () => void;
}

const ModelUpdateServicePackage = ({
    dataDetail,
    onCancel,
}: IModelUpdateServicePackageProps) => {
    const isLoading = useSelector(selectLoading);
    const [currentStep, setCurrentStep] = useState<number>(1);
    const dataInfoUpdate = useSelector(selectInfoDataUpdate);
    const dispatch = useDispatch<AppDispatch>();
    const handleNext = () => {
        if (currentStep < 3) {
            setCurrentStep(currentStep + 1);
        }
    };
    const handleConfirmUpdatePackage = async () => {
        const resultAction = await dispatch(
            handleConfirmUpdateServicePackageThunk(dataInfoUpdate.upgradeToken)
        );
        if (
            handleConfirmUpdateServicePackageThunk.fulfilled.match(resultAction)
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
    const handleCancelUpdate = async () => {
        await dispatch(
            handleCancelUpdateServicePackageThunk(dataInfoUpdate.upgradeToken)
        );
        onCancel();
        toast.success("Cancel package upgrade successful");
    };
    return (
        <div className="fixed inset-0 z-50 bg-black/40 flex justify-center items-center px-8 font-[roboto]">
            {isLoading && <Loading></Loading>}
            <div className="bg-white rounded-xl shadow-2xl w-full max-w-3xl overflow-hidden">
                <div className="p-5 max-h-[95vh] overflow-y-auto">
                    <div className="flex items-center justify-between mb-5">
                        <h2 className="text-2xl font-bold text-gray-900">
                            Upgrade Package
                        </h2>
                        <button
                            className="hover:cursor-pointer text-gray-400 hover:text-gray-600 transition-colors"
                            title="Close Model"
                            onClick={handleCancelUpdate}
                        >
                            <FaTimes className="w-5 h-5" />
                        </button>
                    </div>

                    <StepIndicator
                        currentStep={currentStep}
                        dataStep={stepsUpdatePackage}
                        color="indigo"
                    />

                    {currentStep == 1 && (
                        <Step1ContentUpdate
                            dataDetail={dataDetail}
                            dataInfoUpdate={dataInfoUpdate}
                        ></Step1ContentUpdate>
                    )}
                    {currentStep == 2 && (
                        <Step2ConfirmUpdate
                            dataInfoUpdate={dataInfoUpdate}
                        ></Step2ConfirmUpdate>
                    )}

                    <div className="flex flex-col sm:flex-row justify-end gap-3 pt-4 border-t border-gray-200">
                        <button
                            className="hover:cursor-pointer px-6 py-2.5 text-gray-700 border border-gray-300 rounded-lg font-medium hover:bg-gray-50 transition-colors"
                            onClick={handleCancelUpdate}
                        >
                            Cancel
                        </button>
                        <button
                            className="hover:cursor-pointer px-6 py-2.5 bg-indigo-600 text-white rounded-lg font-medium hover:bg-indigo-700 transition-colors shadow-sm"
                            onClick={
                                currentStep == 1
                                    ? handleNext
                                    : handleConfirmUpdatePackage
                            }
                        >
                            {currentStep == 1 ? "Next" : "Confirm & Proceed"}
                        </button>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default ModelUpdateServicePackage;
