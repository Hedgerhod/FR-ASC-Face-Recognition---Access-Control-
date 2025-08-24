import { TrendingUp } from "lucide-react";
import {
    CartesianGrid,
    Line,
    ResponsiveContainer,
    Tooltip,
    XAxis,
    YAxis,
    LineChart,
} from "recharts";

interface IDailyTrendProps {
    dailyTrends: { date: string; access: number }[];
    averagePerDay: number;
}
const DailyTrend = ({ dailyTrends, averagePerDay }: IDailyTrendProps) => {
    return (
        <div className="bg-white rounded-xl shadow-sm border border-gray-100 p-6">
            <h3 className="text-lg font-semibold text-gray-900 mb-4 flex items-center">
                <TrendingUp className="h-5 w-5 text-blue-600 mr-2" />
                Daily Trend
            </h3>
            <div className="h-80">
                <ResponsiveContainer width="100%" height="100%">
                    <LineChart data={dailyTrends}>
                        <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
                        <XAxis
                            dataKey="date"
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
                            formatter={(value) => [value, "Hint"]}
                        />
                        <Line
                            type="monotone"
                            dataKey="access"
                            stroke="#10b981"
                            strokeWidth={3}
                            dot={{
                                fill: "#10b981",
                                strokeWidth: 2,
                                r: 4,
                            }}
                            activeDot={{
                                r: 6,
                                fill: "#10b981",
                            }}
                        />
                    </LineChart>
                </ResponsiveContainer>
            </div>
            <div className="mt-4 text-center">
                <p className="text-sm text-gray-600">
                    Average:{" "}
                    <span className="font-semibold text-green-600">
                        {averagePerDay.toFixed(2)} times/day
                    </span>
                </p>
            </div>
        </div>
    );
};

export default DailyTrend;
