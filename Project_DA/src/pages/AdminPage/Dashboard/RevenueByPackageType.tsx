import { useEffect, useState, type ChangeEvent } from "react";
import { ChevronDown } from "lucide-react";
import { useDispatch, useSelector } from "react-redux";
import {
    selectDataRevenueByPackage,
    selectLoading,
    selectPopularPackages,
} from "./DashboardAdmin.slice";
import type { AppDispatch } from "@/store/store";
import { getRevenueByPackageThunk } from "./DashboardAdmin.thunk";
import LoadingData from "@/common/LoadingData";

const RevenueByPackageType = () => {
    const isLoading = useSelector(selectLoading);
    const [selectedPackageId, setSelectedPackageId] = useState<number>(0);
    const popularPackagesData = useSelector(selectPopularPackages);
    const dataRevenueByPackage = useSelector(selectDataRevenueByPackage);
    const dispatch = useDispatch<AppDispatch>();

    const packages = popularPackagesData.map((item) => {
        return { id: item.packageTypeId, name: item.packageName };
    });

    const handleChangeOption = async (e: ChangeEvent<HTMLSelectElement>) => {
        setSelectedPackageId(Number(e.target.value));
        await dispatch(getRevenueByPackageThunk(Number(e.target.value)));
    };

    const selectedPackage = packages.find(
        (pkg) => pkg.id === selectedPackageId
    );

    return (
        <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-6 hover:shadow-md transition-all">
            {isLoading ? (
                <LoadingData titleLoading="Loading data"></LoadingData>
            ) : (
                <>
                    <div className="flex items-center justify-between mb-6">
                        <h3 className="text-sm font-medium text-gray-500">
                            Revenue by Package
                        </h3>
                        <div className="relative w-40">
                            <select
                                className="appearance-none w-full pl-3 pr-8 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none transition-all"
                                value={selectedPackageId}
                                onChange={handleChangeOption}
                            >
                                <option key="none">Choice package</option>
                                {packages.map((pkg) => (
                                    <option key={pkg.id} value={pkg.id}>
                                        {pkg.name}
                                    </option>
                                ))}
                            </select>
                            <ChevronDown className="absolute right-3 top-2.5 h-4 w-4 text-gray-400" />
                        </div>
                    </div>

                    <div className="space-y-4">
                        <div
                            className={`flex items-center p-3 rounded-lg ${selectedPackage?.color}`}
                        >
                            <div className="flex-1">
                                <p className="text-sm font-medium">
                                    {selectedPackage?.name} Package
                                </p>
                                <p className="text-xs text-gray-600">
                                    Selected package
                                </p>
                            </div>
                            <span className="text-lg font-bold">
                                {new Intl.NumberFormat("vi-VN", {
                                    style: "currency",
                                    currency: "VND",
                                }).format(dataRevenueByPackage)}
                            </span>
                        </div>
                    </div>
                </>
            )}
        </div>
    );
};

export default RevenueByPackageType;
