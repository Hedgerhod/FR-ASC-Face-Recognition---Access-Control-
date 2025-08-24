import { FaCheck, FaCrown } from "react-icons/fa";

interface BenefitServiceProps {
    isPremium: boolean;
    showFeatures: boolean;
}

const BenefitService = ({ isPremium }: BenefitServiceProps) => {
    const baseFeatures = [
        "Facial recognition",
        "Real-time reporting",
        "API integration",
    ];

    const premiumFeatures = [
        ...baseFeatures,
        "Advanced analytics",
        "Priority support",
        "Custom integrations",
    ];

    const features = isPremium ? premiumFeatures : baseFeatures;

    return (
        <div className="border-t border-gray-200 pt-4">
            <ul className="space-y-3">
                {features.map((feature, index) => {
                    const isPremiumFeature =
                        isPremium && index >= baseFeatures.length;

                    return (
                        <li key={index} className="flex items-start">
                            {isPremiumFeature ? (
                                <FaCrown className="text-yellow-500 mr-3 mt-0.5 flex-shrink-0" />
                            ) : (
                                <FaCheck
                                    className={`mt-0.5 mr-3 flex-shrink-0 ${
                                        isPremium
                                            ? "text-indigo-500"
                                            : "text-green-500"
                                    }`}
                                />
                            )}
                            <span
                                className={
                                    isPremiumFeature
                                        ? "text-purple-700 font-medium"
                                        : isPremium
                                        ? "text-indigo-700"
                                        : "text-gray-600"
                                }
                            >
                                {feature}
                                {isPremiumFeature && (
                                    <span className="ml-2 bg-purple-100 text-purple-800 text-xs font-semibold px-2 py-0.5 rounded">
                                        NEW
                                    </span>
                                )}
                            </span>
                        </li>
                    );
                })}
            </ul>
        </div>
    );
};

export default BenefitService;
