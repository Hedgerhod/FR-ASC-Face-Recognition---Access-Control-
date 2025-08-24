import { FaLayerGroup } from "react-icons/fa";

export interface IZoneCardProps {
    title: string;
    value: string;
    color: "indigo" | "green" | "yellow";
}
const ZoneCard = ({ title, value, color }: IZoneCardProps) => {
    const bgMap = {
        indigo: "bg-indigo-100 text-indigo-600",
        green: "bg-green-100 text-green-600",
        yellow: "bg-yellow-100 text-yellow-600",
    };
    return (
        <div className="bg-white rounded-2xl p-6 shadow-md flex items-center gap-4">
            <div className={`p-3 rounded-full ${bgMap[color]}`}>
                <FaLayerGroup className="text-xl" />
            </div>
            <div>
                <p className="text-sm text-gray-500">{title}</p>
                <p className="text-2xl font-bold text-gray-800">{value}</p>
            </div>
        </div>
    );
};

export default ZoneCard;
