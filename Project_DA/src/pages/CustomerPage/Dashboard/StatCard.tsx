import { TrendingUp } from "lucide-react";

interface IStatCardProps {
    title: string;
    value: string;
    subtitle?: string;
    icon: React.ComponentType<any>;
    trend?: string;
    color: string;
    format?: string;
    className?: string;
}

const StatCard = ({
    title,
    value,
    subtitle,
    icon,
    trend,
    color = "blue",
    format = "number",
    className = "",
}: IStatCardProps) => {
    const colorClasses: Record<
        string,
        { bg: string; text: string; iconBg: string }
    > = {
        blue: {
            bg: "bg-blue-50",
            text: "text-blue-600",
            iconBg: "bg-blue-100",
        },
        green: {
            bg: "bg-green-50",
            text: "text-green-600",
            iconBg: "bg-green-100",
        },
        red: {
            bg: "bg-red-50",
            text: "text-red-600",
            iconBg: "bg-red-100",
        },
        purple: {
            bg: "bg-purple-50",
            text: "text-purple-600",
            iconBg: "bg-purple-100",
        },
        orange: {
            bg: "bg-orange-50",
            text: "text-orange-600",
            iconBg: "bg-orange-100",
        },
    };

    const formatValue = (val: string, fmt: string) => {
        const numericValue = Number(val);
        if (fmt === "currency") {
            return new Intl.NumberFormat("vi-VN", {
                style: "currency",
                currency: "VND",
            }).format(numericValue);
        }
        if (fmt === "percentage") {
            return `${(numericValue * 100).toFixed(1)}%`;
        }
        return numericValue.toLocaleString();
    };

    const Icon = icon;
    const colors = colorClasses[color] || colorClasses.blue;

    return (
        <div
            className={`bg-white rounded-xl shadow-sm border border-gray-100 p-6 hover:shadow-md transition-all duration-200 flex flex-col ${className}`}
        >
            <div className="flex items-center justify-between flex-1">
                <div className="space-y-2">
                    <p className="text-sm font-medium text-gray-500">{title}</p>
                    <p className="text-2xl font-bold text-gray-900">
                        {formatValue(value, format)}
                    </p>
                    {subtitle && (
                        <p className="text-xs text-gray-400">{subtitle}</p>
                    )}
                </div>
                <div className={`p-3 rounded-lg ${colors.iconBg}`}>
                    <Icon className={`h-5 w-5 ${colors.text}`} />
                </div>
            </div>

            {trend && (
                <div className="mt-3 pt-3 border-t border-gray-100 flex items-center">
                    <TrendingUp className="h-4 w-4 text-green-500 mr-1" />
                    <span className="text-xs font-medium text-green-600">
                        {trend}
                    </span>
                </div>
            )}
        </div>
    );
};

export default StatCard;
