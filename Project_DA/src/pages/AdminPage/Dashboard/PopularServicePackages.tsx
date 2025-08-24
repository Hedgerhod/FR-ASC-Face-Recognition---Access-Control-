import type { IPackageType } from "@/types/dashboard.type";
import { Package } from "lucide-react";
import { Cell, Pie, ResponsiveContainer, Tooltip, PieChart } from "recharts";
import { useMemo } from "react";
import { getRandomColor } from "@/utils/utils";

interface IPopularServicePackages {
    data: IPackageType[];
}

const PopularServicePackages = ({ data }: IPopularServicePackages) => {
    const coloredPackages = useMemo(() => {
        return data.map((item) => ({
            ...item,
            color: getRandomColor(),
        }));
    }, [data]);

    return (
        <div className="bg-white rounded-xl shadow-sm border border-gray-100 p-6">
            <div className="flex justify-between items-center">
                <h3 className="text-lg font-semibold text-gray-900 mb-4 flex items-center">
                    <Package className="h-5 w-5 text-blue-600 mr-2" />
                    Popular Service Packages
                </h3>
                <span className="text-xs text-gray-500">Last 30 days</span>
            </div>
            <div className="h-80">
                <ResponsiveContainer width="100%" height="100%">
                    <PieChart>
                        <Pie
                            data={coloredPackages}
                            cx="50%"
                            cy="50%"
                            innerRadius={60}
                            outerRadius={100}
                            paddingAngle={5}
                            dataKey="packageCount"
                            nameKey="packageName"
                        >
                            {coloredPackages.map((entry, index) => (
                                <Cell
                                    key={`cell-${index}`}
                                    fill={entry.color}
                                />
                            ))}
                        </Pie>
                        <Tooltip />
                    </PieChart>
                </ResponsiveContainer>
            </div>
            <div className="flex flex-wrap justify-center gap-4 mt-4">
                {coloredPackages.map((item, index) => (
                    <div key={index} className="flex items-center">
                        <div
                            className="w-3 h-3 rounded-full mr-2"
                            style={{ backgroundColor: item.color }}
                        ></div>
                        <span className="text-sm text-gray-600">
                            {item.packageName}
                        </span>
                    </div>
                ))}
            </div>
        </div>
    );
};

export default PopularServicePackages;
