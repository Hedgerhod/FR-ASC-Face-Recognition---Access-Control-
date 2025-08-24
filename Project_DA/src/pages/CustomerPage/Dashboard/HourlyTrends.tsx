import type { IDataPeakHours } from "@/types/dashboard.type";
import { Clock } from "lucide-react";
import {
    Area,
    AreaChart,
    CartesianGrid,
    ResponsiveContainer,
    Tooltip,
    XAxis,
    YAxis,
} from "recharts";

interface IHourlyData {
    hour: string;
    access: number;
}
interface IHourlyTrendsProps {
    hourlyData: IHourlyData[];
    dataPeakHours: IDataPeakHours;
}

const HourlyTrends = ({ hourlyData, dataPeakHours }: IHourlyTrendsProps) => {
    return (
        <div className="bg-white rounded-xl shadow-sm border border-gray-100 p-6">
            <h3 className="text-lg font-semibold text-gray-900 mb-4 flex items-center">
                <Clock className="h-5 w-5 text-blue-600 mr-2" />
                Hourly Trends
            </h3>
            <div className="h-80">
                <ResponsiveContainer width="100%" height="100%">
                    <AreaChart data={hourlyData}>
                        <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
                        <XAxis
                            dataKey="hour"
                            stroke="#6b7280"
                            fontSize={12}
                            tickLine={false}
                        />
                        <YAxis
                            stroke="#6b7280"
                            fontSize={12}
                            tickLine={false}
                            axisLine={false}
                        />
                        <Tooltip
                            contentStyle={{
                                backgroundColor: "#ffffff",
                                border: "1px solid #e5e7eb",
                                borderRadius: "8px",
                                boxShadow: "0 4px 6px -1px rgba(0, 0, 0, 0.1)",
                            }}
                            labelFormatter={(value) => `Hour: ${value}`}
                            formatter={(value) => [value, "visits"]}
                        />
                        <Area
                            type="monotone"
                            dataKey="access"
                            stroke="#3b82f6"
                            fill="#dbeafe"
                            strokeWidth={2}
                        />
                    </AreaChart>
                </ResponsiveContainer>
            </div>
            <div className="mt-4 text-center">
                <p className="text-sm text-gray-600">
                    Rush hour:{" "}
                    <span className="font-semibold text-blue-600">
                        {dataPeakHours.peakHour}
                    </span>{" "}
                    ({dataPeakHours.peakCount} visits)
                </p>
            </div>
        </div>
    );
};

export default HourlyTrends;
