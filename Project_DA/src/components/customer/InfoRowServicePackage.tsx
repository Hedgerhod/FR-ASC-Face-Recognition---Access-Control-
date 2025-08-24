import type { ReactNode } from "react";

interface IInfoRowServicePackageProps {
    label: string;
    icon?: ReactNode;
    value: string | number;
    mono?: boolean;
}
const InfoRowServicePackage = ({
    label,
    icon,
    value,
    mono = false,
}: IInfoRowServicePackageProps) => {
    return (
        <div className="flex justify-between items-center py-3 border-b border-slate-100">
            <span className="text-slate-600 font-medium flex items-center gap-2">
                {icon}
                <span>{label}</span>
            </span>
            <span
                className={`text-slate-800 font-bold ${
                    mono ? "font-mono" : ""
                } text-lg tracking-tight`}
            >
                {value}
            </span>
        </div>
    );
};

export default InfoRowServicePackage;
