import { Users, CheckCircle, XCircle, Activity } from "lucide-react";
import { IoMdArrowRoundBack } from "react-icons/io";
import { useNavigate, useParams } from "react-router";
import FilterDashBoard from "./FilterDashBoard";
import StatCard from "./StatCard";
import { useDispatch, useSelector } from "react-redux";
import {
    SelectDataDailyTrends,
    SelectDataPeakHours,
    SelectStatisticsDashboard,
    SelectTopControlPoints,
} from "./Dashboard.slice";
import { useEffect, useState } from "react";
import type { AppDispatch } from "@/store/store";
import {
    getDailyTrendsThunk,
    getPeakHoursThunk,
    getStatisticsDashboardThunk,
    getTopControlPointDashboardThunk,
} from "./Dashboard.thunk";
import { toast } from "react-toastify";
import Loading from "@/common/Loading";
import TopControlPoint from "./TopControlPoint";
import PieChartPercent from "./PieChartPercent";
import { formatDateValueDDMMYYYY } from "@/utils/utils";
import DailyTrend from "./DailyTrend";
import HourlyTrends from "./HourlyTrends";
import PackageInfoBanner from "@/components/customer/PackageInfoBanner";
import { usePackageInfo } from "@/hooks/usePackageInfo";
import type { IFilterDashboard } from "@/types/dashboard.type";

const DashboardHome = () => {
    const navigate = useNavigate();
    const dispatch = useDispatch<AppDispatch>();
    const [isLoading, setIsLoading] = useState<boolean>(false);
    const accessSummary = useSelector(SelectStatisticsDashboard);
    const topControlPoints = useSelector(SelectTopControlPoints);
    const dataTrendDaily = useSelector(SelectDataDailyTrends);
    const dataPeakHours = useSelector(SelectDataPeakHours);

    usePackageInfo();
    const parma = useParams();
    const { customerPackageId } = parma;
    const [formFilterDashBoard, setFormFilterDashBoard] = useState<
        Partial<IFilterDashboard>
    >({ customerPackageId: +customerPackageId! });
    const handleFetchAllData = async () => {
        setIsLoading(true);
        try {
            await Promise.all([
                dispatch(getStatisticsDashboardThunk(formFilterDashBoard!)),
                dispatch(getTopControlPointDashboardThunk(formFilterDashBoard)),
                dispatch(getDailyTrendsThunk(formFilterDashBoard)),
                dispatch(getPeakHoursThunk(formFilterDashBoard)),
            ]);
        } catch (error) {
            toast.error(error as string);
        } finally {
            setIsLoading(false);
        }
    };

    useEffect(() => {
        handleFetchAllData();
    }, [dispatch]);

    const hourlyData = Object.entries(dataPeakHours.accessByHour).map(
        ([hours, count]) => {
            return { hour: `${hours.split("_")[1]}:00`, access: count };
        }
    );
    const dailyTrends = Object.entries(dataTrendDaily.dailyTrends).map(
        ([dateDaily, count]) => {
            return { date: formatDateValueDDMMYYYY(dateDaily), access: count };
        }
    );

    const pieData = [
        {
            name: "Success Access",
            value: accessSummary.successRate,
            color: "#10B981",
        },
        {
            name: "Failed Access",
            value: accessSummary.failureRate,
            color: "#EF4444",
        },
    ];

    return (
        <div className="flex-1 overflow-auto ml-5 max-[1600px]:p-3 font-[roboto] min-[1600px]:px-28">
            {isLoading && <Loading></Loading>}
            <div className="container">
                <button
                    onClick={() => navigate("/customer/service")}
                    className="hover:cursor-pointer mt-3 flex items-center gap-2 text-sm font-medium text-gray-600 hover:text-indigo-600 transition mb-6 group"
                >
                    <IoMdArrowRoundBack className="w-5 h-5 transition-transform group-hover:-translate-x-1" />
                    <span>Back</span>
                </button>

                <div className="max-w-8xl mx-auto px-4 sm:px-6 lg:px-8">
                    <PackageInfoBanner />
                    {/* <FilterDashBoard></FilterDashBoard> */}
                    <div className="grid grid-cols-1 lg:grid-cols-3 gap-6 mb-8">
                        <StatCard
                            title="Total Accesses"
                            value={accessSummary.totalAccess.toLocaleString()}
                            subtitle="Within the selected time range"
                            icon={Activity}
                            color="blue"
                        />
                        <StatCard
                            title="Successful Accesses"
                            value={accessSummary.successfulAccess.toLocaleString()}
                            subtitle={`${accessSummary.successRate}% success rate`}
                            icon={CheckCircle}
                            color="green"
                        />
                        <StatCard
                            title="Failed Accesses"
                            value={accessSummary.failedAccess.toLocaleString()}
                            subtitle={`${accessSummary.failureRate}% failure rate`}
                            icon={XCircle}
                            color="red"
                        />
                        {/* <StatCard
                            title="Unique Users"
                            value={accessSummary.uniqueUsers.toLocaleString()}
                            subtitle={`${Math.round(
                                accessSummary.averageAccessPerUser
                            )} accesses/user`}
                            icon={Users}
                            color="purple"
                        /> */}
                    </div>
                    <div className="grid grid-cols-1 lg:grid-cols-3 gap-6 mb-8">
                        <TopControlPoint
                            topControlPoints={topControlPoints}
                        ></TopControlPoint>
                        <PieChartPercent pieData={pieData}></PieChartPercent>
                    </div>
                    <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
                        <HourlyTrends
                            dataPeakHours={dataPeakHours}
                            hourlyData={hourlyData}
                        ></HourlyTrends>
                        <DailyTrend
                            averagePerDay={dataTrendDaily.averagePerDay}
                            dailyTrends={dailyTrends}
                        ></DailyTrend>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default DashboardHome;
