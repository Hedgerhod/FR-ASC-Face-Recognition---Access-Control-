import { handleCalculatePercentTopControlPoint } from "@/utils/utils";
import { MapPin } from "lucide-react";

interface ITopControlPointProps {
    topControlPoints: Record<string, number>;
}
const TopControlPoint = ({ topControlPoints }: ITopControlPointProps) => {
    return (
        <div className="lg:col-span-2 bg-white rounded-xl shadow-sm border border-gray-100 p-6">
            <h3 className="text-lg font-semibold text-gray-900 mb-4 flex items-center">
                <MapPin className="h-5 w-5 text-blue-600 mr-2" />
                Top control points statistics retrieved
            </h3>
            <div className="space-y-4">
                {Object.entries(topControlPoints).map(
                    ([point, count], index) => (
                        <div
                            key={index}
                            className="flex items-center justify-between"
                        >
                            <div className="flex items-center flex-1">
                                <div
                                    className={`w-8 h-8 rounded-full flex items-center justify-center text-sm font-medium text-white mr-3 ${
                                        index === 0
                                            ? "bg-yellow-500"
                                            : index === 1
                                            ? "bg-gray-400"
                                            : index === 2
                                            ? "bg-orange-600"
                                            : "bg-blue-500"
                                    }`}
                                >
                                    {index + 1}
                                </div>
                                <div className="flex-1">
                                    <p className="font-medium text-gray-900 truncate">
                                        {point}
                                    </p>
                                    <div className="w-full bg-gray-200 rounded-full h-2 mt-1">
                                        <div
                                            className="bg-blue-600 h-2 rounded-full transition-all duration-300"
                                            style={{
                                                width: `${handleCalculatePercentTopControlPoint(
                                                    count,
                                                    topControlPoints
                                                )}%`,
                                            }}
                                        ></div>
                                    </div>
                                </div>
                            </div>
                            <div className="text-right ml-4">
                                <p className="font-semibold text-gray-900">
                                    {count}
                                </p>
                                <p className="text-sm text-gray-500">
                                    {handleCalculatePercentTopControlPoint(
                                        count,
                                        topControlPoints
                                    ).toFixed(1)}
                                    %
                                </p>
                            </div>
                        </div>
                    )
                )}
            </div>
        </div>
    );
};

export default TopControlPoint;
