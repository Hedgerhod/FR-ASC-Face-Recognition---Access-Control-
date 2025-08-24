import type { IStepDeactivate } from "@/types/servicePacket";
import { CheckCircle } from "lucide-react";
import React from "react";
interface IStepIndicatorProps {
    currentStep: number;
    dataStep: IStepDeactivate[];
    color?: string;
}
const StepIndicator = ({
    currentStep,
    dataStep,
    color = "red",
}: IStepIndicatorProps) => (
    <div className="flex items-center justify-center mb-4">
        {dataStep.map((step, index) => (
            <React.Fragment key={step.id}>
                <div className="flex flex-col items-center">
                    <div
                        className={`w-10 h-10 rounded-full flex items-center justify-center border-2 transition-all duration-300 ${
                            currentStep >= step.id
                                ? `bg-${color}-500 border-${color}-500 text-white`
                                : "bg-gray-100 border-gray-300 text-gray-400"
                        }`}
                    >
                        {currentStep > step.id ? (
                            <CheckCircle className="w-5 h-5" />
                        ) : (
                            <span className="text-sm font-medium">
                                {step.id}
                            </span>
                        )}
                    </div>
                    <div className="mt-2 text-center">
                        <div
                            className={`text-sm font-medium ${
                                currentStep >= step.id
                                    ? `text-${color}-600`
                                    : "text-gray-400"
                            }`}
                        >
                            {step.title}
                        </div>
                    </div>
                </div>
                {index < dataStep.length - 1 && (
                    <div
                        className={`w-16 h-0.5 mx-4 mt-[-20px] transition-all duration-300 ${
                            currentStep > step.id
                                ? `bg-${color}-500`
                                : "bg-gray-200"
                        }`}
                    />
                )}
            </React.Fragment>
        ))}
    </div>
);

export default StepIndicator;
