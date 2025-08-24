import { FaExclamationTriangle, FaTimes } from "react-icons/fa";

interface ConfirmModalProps {
    isOpen: boolean;
    onClose: () => void;
    onConfirm: () => void;
    title: string;
    message: string;
    confirmText?: string;
    cancelText?: string;
    type?: "danger" | "warning" | "info";
}

const ConfirmModal = ({
    isOpen,
    onClose,
    onConfirm,
    title,
    message,
    confirmText = "Confirm",
    cancelText = "Cancel",
    type = "danger",
}: ConfirmModalProps) => {
    if (!isOpen) return null;

    const getIconColor = () => {
        switch (type) {
            case "danger":
                return "text-red-500";
            case "warning":
                return "text-yellow-500";
            case "info":
                return "text-blue-500";
            default:
                return "text-red-500";
        }
    };

    const getConfirmButtonColor = () => {
        switch (type) {
            case "danger":
                return "bg-red-600 hover:bg-red-700";
            case "warning":
                return "bg-yellow-600 hover:bg-yellow-700";
            case "info":
                return "bg-blue-600 hover:bg-blue-700";
            default:
                return "bg-red-600 hover:bg-red-700";
        }
    };

    return (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40">
            <div className="bg-white rounded-2xl shadow-2xl p-6 w-full max-w-md mx-4">
                <div className="flex items-center justify-between mb-4">
                    <div className="flex items-center gap-3">
                        <FaExclamationTriangle
                            className={`text-2xl ${getIconColor()}`}
                        />
                        <h2 className="text-xl font-bold text-gray-800">
                            {title}
                        </h2>
                    </div>
                    <button
                        onClick={onClose}
                        title="close"
                        className="text-gray-400 hover:text-gray-700 text-xl"
                    >
                        <FaTimes />
                    </button>
                </div>

                <div className="mb-6">
                    <p className="text-gray-600 leading-relaxed">{message}</p>
                </div>

                <div className="flex justify-end gap-3">
                    <button
                        onClick={onClose}
                        className="px-4 py-2 border border-gray-300 text-gray-700 rounded-md hover:bg-gray-50 transition"
                    >
                        {cancelText}
                    </button>
                    <button
                        onClick={() => {
                            onConfirm();
                            onClose();
                        }}
                        className={`px-4 py-2 text-white rounded-md transition ${getConfirmButtonColor()}`}
                    >
                        {confirmText}
                    </button>
                </div>
            </div>
        </div>
    );
};

export default ConfirmModal;
