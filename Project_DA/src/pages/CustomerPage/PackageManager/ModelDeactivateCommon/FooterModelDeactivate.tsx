interface IFooterModelDeactivate {
    handleBack: () => void;
    handleNext: () => void;
    onCancelDeactivate: () => void;
    currentStep: number;
    selectedReason: string;
}
const FooterModelDeactivate = ({
    handleBack,
    handleNext,
    onCancelDeactivate,
    currentStep,
    selectedReason,
}: IFooterModelDeactivate) => {
    return (
        <div className="flex justify-between pt-6 border-t border-gray-200">
            <button
                onClick={handleBack}
                disabled={currentStep === 1}
                className={`hover:cursor-pointer px-6 py-2 rounded-lg font-medium transition-colors ${
                    currentStep === 1
                        ? "text-gray-400 cursor-not-allowed"
                        : "text-gray-700 hover:bg-gray-100"
                }`}
            >
                Back
            </button>

            <div className="flex space-x-3">
                {currentStep != 1 && (
                    <button
                        className="hover:cursor-pointer px-6 py-2 text-gray-700 hover:bg-gray-100 rounded-lg font-medium transition-colors"
                        onClick={onCancelDeactivate}
                    >
                        Cancel
                    </button>
                )}
                <button
                    onClick={handleNext}
                    disabled={currentStep === 1 && !selectedReason}
                    className={`hover:cursor-pointer px-6 py-2 rounded-lg font-medium transition-colors ${
                        currentStep === 1 && !selectedReason
                            ? "bg-gray-300 text-gray-500 cursor-not-allowed"
                            : "bg-red-600 text-white hover:bg-red-700"
                    }`}
                >
                    Continue
                </button>
            </div>
        </div>
    );
};

export default FooterModelDeactivate;
