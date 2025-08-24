interface IActionButtonProps {
    onClick: () => void;
    icon: React.ReactNode;
    label: string;
    isPremium?: boolean;
    title?: string;
}
const ActionButtonCardPurchased = ({
    onClick,
    icon,
    label,
    isPremium = false,
    title,
}: IActionButtonProps) => {
    const baseStyle =
        "hover:cursor-pointer text-xs font-medium px-3 py-1.5 rounded-lg flex items-center gap-1.5 transition-colors";
    const colorStyle = isPremium
        ? "bg-yellow-100 text-yellow-700 hover:bg-yellow-200"
        : "bg-indigo-50 text-indigo-700 hover:bg-indigo-100";

    return (
        <button
            onClick={onClick}
            className={`${baseStyle} ${colorStyle}`}
            title={title}
        >
            <span className="text-xs">{icon}</span>
            {label}
        </button>
    );
};

export default ActionButtonCardPurchased;
