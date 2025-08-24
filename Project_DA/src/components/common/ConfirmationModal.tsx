import { MdWarning } from "react-icons/md";

interface ConfirmationModalProps {
    isOpen: boolean;
    onClose: () => void;
    onConfirm: () => void;
    title: string;
    message: string;
    confirmText?: string;
    cancelText?: string;
    type?: "danger" | "warning" | "info";
}

const ConfirmationModal = ({
    isOpen,
    onClose,
    onConfirm,
    title,
    message,
    confirmText = "Confirm",
    cancelText = "Cancel",
    type = "danger",
}: ConfirmationModalProps) => {
    if (!isOpen) return null;

    const getTypeStyles = () => {
        switch (type) {
            case "danger":
                return {
                    icon: "text-red-500",
                    button: "bg-red-600 hover:bg-red-700 text-white",
                    border: "border-red-200",
                };
            case "warning":
                return {
                    icon: "text-yellow-500",
                    button: "bg-yellow-600 hover:bg-yellow-700 text-white",
                    border: "border-yellow-200",
                };
            case "info":
                return {
                    icon: "text-blue-500",
                    button: "bg-blue-600 hover:bg-blue-700 text-white",
                    border: "border-blue-200",
                };
            default:
                return {
                    icon: "text-red-500",
                    button: "bg-red-600 hover:bg-red-700 text-white",
                    border: "border-red-200",
                };
        }
    };

    const styles = getTypeStyles();

    return (
        <div className="fixed inset-0 z-[999] bg-black/40 flex justify-center items-center px-8 font-[roboto]">
            {/* Backdrop */}
            <div className="absolute inset-0" onClick={onClose} />

            {/* Modal */}
            <div className="relative bg-white rounded-xl shadow-2xl border border-gray-200 max-w-md w-full mx-4 transform transition-all">
                {/* Header */}
                <div className={`px-6 py-4 border-b ${styles.border}`}>
                    <div className="flex items-center gap-3">
                        <div
                            className={`p-2 rounded-full bg-gray-100 ${styles.icon}`}
                        >
                            <MdWarning className="w-6 h-6" />
                        </div>
                        <h3 className="text-lg font-semibold text-gray-900">
                            {title}
                        </h3>
                    </div>
                </div>

                {/* Content */}
                <div className="px-6 py-4">
                    <p className="text-gray-600 leading-relaxed">{message}</p>
                </div>

                {/* Actions */}
                <div className="px-6 py-4 bg-gray-50 rounded-b-xl flex gap-3 justify-end">
                    <button
                        onClick={onClose}
                        className="hover:cursor-pointer px-4 py-2 text-gray-700 bg-white border border-gray-300 rounded-lg hover:bg-gray-50 transition-colors duration-200 font-medium"
                    >
                        {cancelText}
                    </button>
                    <button
                        onClick={() => {
                            onConfirm();
                            onClose();
                        }}
                        className={`hover:cursor-pointer px-4 py-2 rounded-lg transition-colors duration-200 font-medium ${styles.button}`}
                    >
                        {confirmText}
                    </button>
                </div>
            </div>
        </div>
    );
};

export default ConfirmationModal;
