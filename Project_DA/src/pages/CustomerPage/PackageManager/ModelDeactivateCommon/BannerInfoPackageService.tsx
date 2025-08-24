import {
    E_STATUS_PACKAGE,
    type IDataChildrenBERegisterPackage,
} from "@/types/servicePacket";
import { calculateDay } from "@/utils/utils";
import { Calendar, CheckCircle, MapPin, Star, User } from "lucide-react";
import { FaMoneyBill } from "react-icons/fa";
import { IoWarning } from "react-icons/io5";
interface IBannerInfoPackageServiceProps {
    isPremium: boolean;
    data: IDataChildrenBERegisterPackage;
}
const BannerInfoPackageService = ({
    isPremium,
    data,
}: IBannerInfoPackageServiceProps) => {
    return (
        <div
            className={`mt-8 bg-white rounded-3xl shadow-xl border ${
                isPremium ? "border-amber-200" : "border-white"
            } px-8 py-10 lg:flex justify-between items-start gap-10 mb-10 relative overflow-hidden transition-transform duration-300 hover:scale-[1.01]`}
        >
            <div className="relative flex-1">
                <div className="flex items-center gap-4 mb-4">
                    <span
                        className={`px-4 py-2 rounded-full text-sm font-medium border flex items-center gap-2
                                ${
                                    isPremium
                                        ? "bg-amber-100 text-amber-800 border-amber-300"
                                        : "bg-indigo-100 text-indigo-700 border-indigo-300"
                                }`}
                    >
                        {isPremium ? (
                            <>
                                <Star className="w-4 h-4" />
                                Premium Package
                            </>
                        ) : (
                            `${data.packageName} Package`
                        )}
                    </span>

                    <span
                        className={`px-4 py-2 rounded-full text-sm font-medium border flex items-center gap-2
                        ${
                            data.status === E_STATUS_PACKAGE.Active
                                ? "bg-emerald-100 text-emerald-800 border-emerald-300"
                                : "bg-gray-100 text-gray-500 border-gray-200"
                        }`}
                    >
                        <CheckCircle className="w-4 h-4" />
                        {data.status}
                    </span>
                </div>

                <h2 className="text-2xl font-bold text-slate-800 mb-3 tracking-tight">
                    {data.locationName}
                </h2>

                <div className="flex flex-wrap gap-6 text-slate-600">
                    <div className="flex items-center gap-2">
                        <MapPin
                            className={`w-5 h-5 ${
                                isPremium
                                    ? "text-yellow-500"
                                    : "text-indigo-500"
                            }`}
                        />

                        <span className="font-medium">{data.area}</span>
                    </div>
                    <div className="flex items-center gap-2">
                        <User
                            className={`w-5 h-5 ${
                                isPremium
                                    ? "text-yellow-500"
                                    : "text-indigo-500"
                            }`}
                        />
                        <span>
                            Customer:{" "}
                            <strong className="text-slate-800">
                                {data.customerName}
                            </strong>
                        </span>
                    </div>
                </div>
            </div>

            <div className="flex flex-col sm:flex-row gap-4 mt-8 lg:mt-0">
                <div
                    className={`p-6 rounded-2xl shadow-lg w-60 text-white ${
                        isPremium
                            ? "bg-gradient-to-r from-orange-400 to-rose-400"
                            : "bg-gradient-to-r from-indigo-500 to-purple-600"
                    }`}
                >
                    <div className="flex items-center gap-2 mb-2">
                        <FaMoneyBill className="w-5 h-5" />
                        <span className="text-sm font-medium opacity-90">
                            Fee
                        </span>
                    </div>
                    <p className="text-2xl font-bold">
                        {data.fee.toLocaleString()}{" "}
                        <span className="text-lg font-normal opacity-90">
                            VND
                        </span>
                    </p>
                </div>

                <div
                    className={`p-6 rounded-2xl shadow-lg w-60 ${
                        isPremium
                            ? "bg-amber-50 border border-amber-200 text-amber-800"
                            : "bg-slate-50 border border-slate-200 text-slate-700"
                    }`}
                >
                    <div className="flex items-center gap-2 mb-2">
                        <Calendar className="w-5 h-5" />
                        <span className="text-sm font-medium">Expires in</span>
                    </div>
                    <p className="text-2xl font-bold flex items-center gap-1">
                        {calculateDay(data.endDate) < 5 && (
                            <IoWarning
                                className="text-yellow-500 hover:cursor-pointer"
                                title="Package running out warning"
                            />
                        )}
                        {calculateDay(data.endDate) > 0
                            ? calculateDay(data.endDate)
                            : "0"}{" "}
                        Day
                    </p>
                </div>
            </div>
        </div>
    );
};

export default BannerInfoPackageService;
