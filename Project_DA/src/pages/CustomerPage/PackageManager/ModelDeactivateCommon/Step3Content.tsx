import { IoWarning } from "react-icons/io5";

const Step3Content = () => (
    <div className="space-y-6">
        <div className="text-center mb-6">
            <h3 className="text-xl font-semibold text-gray-900 mb-2">
                Final Confirmation
            </h3>
            <p className="text-gray-600">
                This action cannot be undone. Are you sure you want to
                deactivate this package?
            </p>
        </div>

        <div className="bg-red-50 border border-red-200 rounded-lg p-4">
            <h4 className="font-medium text-red-800 mb-2 flex items-center gap-2">
                <IoWarning className="w-4 h-4" /> <span>Warning</span>
            </h4>
            <ul className="text-sm text-red-700 space-y-1">
                <li>All users will immediately lose access</li>
                <li>All services will be stopped</li>
                <li>Data may be deleted according to retention policy</li>
                <li>This action cannot be reversed</li>
            </ul>
        </div>

        <div className="bg-gray-50 rounded-lg p-4">
            <h4 className="font-medium text-gray-900 mb-2">Package Summary</h4>
        </div>
    </div>
);

export default Step3Content;
