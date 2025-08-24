import { reasons } from "@/data/ServicePackage.data";
import type { ChangeEvent } from "react";
interface IStep1ContentProps {
    selectedReason: string;
    setSelectedReason: (value: string) => void;
    customReason: string;
    setCustomReason: (value: string) => void;
}
enum E_OTHER {
    CUSTOM = "Custom reason",
}
const Step1Content = ({
    selectedReason,
    customReason,
    setCustomReason,
    setSelectedReason,
}: IStep1ContentProps) => {
    const handleChangeSelectReason = (e: ChangeEvent<HTMLInputElement>) => {
        setSelectedReason(e.target.value);
        setCustomReason("");
    };
    return (
        <div className="space-y-4">
            <div className="text-center mb-6">
                <h3 className="text-xl font-semibold text-gray-900 mb-2">
                    Why are you deactivating this package?
                </h3>
                <p className="text-gray-600 text-sm">
                    Please select the reason that best describes why you're
                    deactivating Package
                </p>
            </div>

            <div className="space-y-3">
                {reasons.map((reason) => (
                    <label
                        key={reason.description}
                        className={`flex items-start p-4 border rounded-lg cursor-pointer transition-all duration-200 hover:bg-gray-50 ${
                            selectedReason === reason.description
                                ? "border-red-300 bg-red-50 ring-2 ring-red-200"
                                : "border-gray-200"
                        }`}
                    >
                        <input
                            type="radio"
                            name="reason"
                            value={reason.description}
                            checked={selectedReason === reason.description}
                            onChange={(e) => handleChangeSelectReason(e)}
                            className="mt-1 text-red-600 focus:ring-red-500"
                        />
                        <div className="ml-3 flex-1">
                            <div className="font-medium text-gray-900">
                                {reason.label}
                            </div>
                            <div className="text-sm text-gray-500">
                                {reason.description}
                            </div>
                        </div>
                    </label>
                ))}
            </div>

            {selectedReason === E_OTHER.CUSTOM && (
                <div className="mt-4">
                    <label className="block text-sm font-medium text-gray-700 mb-2">
                        Please specify your reason
                    </label>
                    <textarea
                        value={customReason}
                        onChange={(e) => setCustomReason(e.target.value)}
                        placeholder="Enter your custom reason here..."
                        className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-red-500 focus:border-red-500 resize-none"
                        rows={3}
                    />
                </div>
            )}
        </div>
    );
};

export default Step1Content;
