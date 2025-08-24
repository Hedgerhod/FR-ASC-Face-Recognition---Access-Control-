interface ISectionHeaderServicePackage {
    icon: React.ReactNode;
    title: string;
    red?: boolean;
}
const SectionHeaderServicePackage = ({
    icon,
    title,
    red = false,
}: ISectionHeaderServicePackage) => {
    return (
        <div className="flex items-center gap-3 mb-6">
            <div
                className={`p-3 rounded-full ${
                    red ? "bg-red-100" : "bg-indigo-100"
                }`}
            >
                {icon}
            </div>
            <h3
                className={`text-xl font-bold ${
                    red ? "text-red-700" : "text-slate-800"
                }`}
            >
                {title}
            </h3>
        </div>
    );
};

export default SectionHeaderServicePackage;
