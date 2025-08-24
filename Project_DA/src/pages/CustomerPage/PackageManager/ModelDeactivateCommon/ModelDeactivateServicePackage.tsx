import { useState } from "react";
import { FaTimes } from "react-icons/fa";
import Step1Content from "./Step1Content";
import StepIndicator from "../../../../components/Package/StepIndicator";
import FooterModelDeactivate from "./FooterModelDeactivate";
import type {
    IDataDeactivateQuote,
    IFEDeactivateServicePackage,
} from "@/types/servicePacket";
import { useDispatch, useSelector } from "react-redux";
import type { AppDispatch } from "@/store/store";
import {
    handleCancelDeactivateServicePackageThunk,
    handleConfirmDeactivateServicePackageThunk,
    handleDeactivateServicePackageThunk,
    handleGetPackageServiceByCustomerPackageIdThunk,
} from "../PackageManager.thunk";
import { useParams } from "react-router";
import { toast } from "react-toastify";
import Step2Content from "./Step2Content";
import { selectLoading } from "../PackageManager.slice";
import Step3Content from "./Step3Content";
import Loading from "@/common/Loading";
import { steps } from "@/data/ServicePackage.data";
interface IModelDeactivateServicePackageProps {
    hiddenModel: () => void;
    setShowModelSuccess: (value: boolean) => void;
}
const ModelDeactivateServicePackage = ({
    hiddenModel,
    setShowModelSuccess,
}: IModelDeactivateServicePackageProps) => {
    const [currentStep, setCurrentStep] = useState<number>(1);
    const [selectedReason, setSelectedReason] = useState<string>("");
    const [customReason, setCustomReason] = useState<string>("");
    const [infoPackageDeactivate, setInfoPackageDeactivate] =
        useState<IDataDeactivateQuote | null>(null);

    const dispatch = useDispatch<AppDispatch>();
    const param = useParams();
    const { customerPackageId } = param;
    const isLoading = useSelector(selectLoading);

    const handelDeactivatePackage = async () => {
        const reason: string = customReason ? customReason : selectedReason;
        const dataFE: IFEDeactivateServicePackage = {
            customerPackageId: customerPackageId!,
            additionalNotes: reason,
            cancellationReason: reason,
        };
        const resultAction = await dispatch(
            handleDeactivateServicePackageThunk(dataFE)
        );
        if (handleDeactivateServicePackageThunk.fulfilled.match(resultAction)) {
            resultAction.payload.match({
                ok: (data) => {
                    setInfoPackageDeactivate(data.data);
                },
                err: (val) => {
                    toast.error(val.message);
                    hiddenModel();
                },
            });
        }
    };

    const handleConfirmDeactivate = async () => {
        if (infoPackageDeactivate) {
            await dispatch(
                handleConfirmDeactivateServicePackageThunk(
                    infoPackageDeactivate.cancellationToken
                )
            );
            hiddenModel();
            await dispatch(
                handleGetPackageServiceByCustomerPackageIdThunk(
                    customerPackageId!
                )
            );
            setShowModelSuccess(true);
        } else {
            hiddenModel();
            toast.error("You need to deactivate again");
        }
    };

    const handleNext = async () => {
        switch (currentStep) {
            case 1:
                await handelDeactivatePackage();
                if (currentStep < 3) {
                    setCurrentStep(currentStep + 1);
                }
                break;
            case 2:
                if (currentStep < 3) {
                    setCurrentStep(currentStep + 1);
                }
                break;
            case 3:
                await handleConfirmDeactivate();
                break;
            default:
                break;
        }
    };

    const handleBack = () => {
        if (currentStep > 1) {
            setCurrentStep(currentStep - 1);
        }
    };

    const handelCancelDeactivatePackage = async () => {
        if (infoPackageDeactivate) {
            const resultAction = await dispatch(
                handleCancelDeactivateServicePackageThunk(
                    infoPackageDeactivate.cancellationToken
                )
            );
            if (
                handleCancelDeactivateServicePackageThunk.fulfilled.match(
                    resultAction
                )
            ) {
                resultAction.payload.match({
                    ok: (val) => {
                        toast.info(val.message);
                    },
                    err: (error) => {
                        toast.error(error.message);
                    },
                });
            }
            hiddenModel();
        }
    };

    return (
        <div className="fixed inset-0 z-50 bg-black/40 flex justify-center items-center px-8 font-[roboto]">
            {isLoading && <Loading></Loading>}
            <div className="bg-white rounded-xl shadow-2xl w-full max-w-2xl overflow-hidden">
                <div className="p-5 max-h-[95vh] overflow-y-auto">
                    <div className="flex items-center justify-between mb-5">
                        <h2 className="text-2xl font-bold text-gray-900">
                            Deactivate Package
                        </h2>
                        <button
                            className="hover:cursor-pointer text-gray-400 hover:text-gray-600 transition-colors"
                            title="Close Model"
                            onClick={hiddenModel}
                        >
                            <FaTimes className="w-5 h-5" />
                        </button>
                    </div>
                    <StepIndicator currentStep={currentStep} dataStep={steps} />

                    <div className="mb-8">
                        {currentStep === 1 && (
                            <Step1Content
                                selectedReason={selectedReason}
                                setSelectedReason={setSelectedReason}
                                customReason={customReason}
                                setCustomReason={setCustomReason}
                            />
                        )}
                        {currentStep === 2 && (
                            <Step2Content
                                packageData={infoPackageDeactivate!}
                                selectedReason={selectedReason}
                            />
                        )}
                        {currentStep === 3 && <Step3Content />}
                    </div>

                    <FooterModelDeactivate
                        currentStep={currentStep}
                        handleBack={handleBack}
                        handleNext={handleNext}
                        selectedReason={selectedReason}
                        onCancelDeactivate={handelCancelDeactivatePackage}
                    ></FooterModelDeactivate>
                </div>
            </div>
        </div>
    );
};

export default ModelDeactivateServicePackage;
