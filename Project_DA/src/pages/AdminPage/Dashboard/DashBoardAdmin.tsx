import Loading from "@/common/Loading";
import HeaderDashBoard from "@/components/Admin/DashBoard/HeaderDashBoard";
import StatCard from "@/pages/CustomerPage/Dashboard/StatCard";
import type { AppDispatch } from "@/store/store";
import { Clock } from "lucide-react";
import { useEffect, useState } from "react";
import { useDispatch, useSelector } from "react-redux";
import { toast } from "react-toastify";
import {
    getAverageRetentionThunk,
    getPopularPackagesThunk,
    getTotalRevenueThunk,
} from "./DashboardAdmin.thunk";
import {
    selectAverageRetention,
    selectPopularPackages,
    selectTotalRevenue,
} from "./DashboardAdmin.slice";
import PopularServicePackages from "./PopularServicePackages";
import TableCustomerDetails from "./TableCustomerDetails";
import { FaMoneyBillTransfer } from "react-icons/fa6";
import RevenueByPackageType from "./RevenueByPackageType";

const DashBoardAdmin = () => {
    const [isLoading, setIsLoading] = useState<boolean>(false);
    const dispatch = useDispatch<AppDispatch>();
    const popularPackagesData = useSelector(selectPopularPackages);
    const totalRevenue = useSelector(selectTotalRevenue);
    const averageRetention = useSelector(selectAverageRetention);

    const handleGetAllDataDashBoard = async () => {
        setIsLoading(true);
        try {
            await Promise.all([
                dispatch(getAverageRetentionThunk()),
                dispatch(getPopularPackagesThunk()),
                dispatch(getTotalRevenueThunk()),
            ]);
        } catch (error) {
            toast.error(error);
        } finally {
            setIsLoading(false);
        }
    };
    useEffect(() => {
        handleGetAllDataDashBoard();
    }, []);

    return (
        <div className="flex-1 overflow-auto p-6 bg-gray-50 font-roboto">
            {isLoading && <Loading />}

            <div className="max-w-8xl mx-auto space-y-6">
                <HeaderDashBoard onReload={handleGetAllDataDashBoard} />

                <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
                    <StatCard
                        title="Total Revenue"
                        value={String(totalRevenue)}
                        subtitle="From all service packages"
                        icon={FaMoneyBillTransfer}
                        color="green"
                        format="currency"
                        className="h-full"
                    />

                    <RevenueByPackageType />
                </div>

                <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
                    <div className="bg-white rounded-xl shadow-sm p-6 border border-gray-200">
                        <PopularServicePackages data={popularPackagesData} />
                    </div>
                </div>
            </div>
        </div>
    );
};

export default DashBoardAdmin;
