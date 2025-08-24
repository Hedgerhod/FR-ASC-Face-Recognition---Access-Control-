import { FaCrown, FaTag } from "react-icons/fa";
interface IBannerRegisterPackageProps {
    isPremium: boolean;
    name: string;
}

const BannerRegisterPackage = ({
    name,
    isPremium,
}: IBannerRegisterPackageProps) => {
    return (
        <div
            className={`flex items-center h-12 px-4 py-2 rounded-lg border-2 shadow-sm
                                            ${
                                                isPremium
                                                    ? "bg-gradient-to-r from-purple-600 to-indigo-600 border-purple-200 text-white"
                                                    : "bg-indigo-50 border-indigo-100 text-indigo-700"
                                            }`}
        >
            <FaTag
                className={`mr-2 ${
                    isPremium ? "text-white/90" : "text-indigo-500"
                }`}
            />
            <span
                className={`font-bold flex items-center ${
                    isPremium ? "text-white" : "text-indigo-700"
                }`}
            >
                {name}
                {isPremium && (
                    <span className="ml-2 bg-white/20 backdrop-blur-sm text-xs font-semibold px-2 py-0.5 rounded-full flex items-center">
                        <FaCrown className="mr-1 text-yellow-300" />
                        BEST
                    </span>
                )}
            </span>
        </div>
    );
};

export default BannerRegisterPackage;
