import { useState, type ChangeEvent } from "react";
import { X, Shield, Calendar, FileText } from "lucide-react";
import { useDispatch, useSelector } from "react-redux";
import { selectPackageService } from "../../PackageManager/PackageManager.slice";
import { useParams } from "react-router";
import { InitDataFormGrantFull } from "@/data/employee.data";
import type { AppDispatch } from "@/store/store";
import {
    handleCancelGrantFullAccessThunk,
    handleCheckIsGrantFullRightsAccessThunk,
    handleGrantFullRightsAccessThunk,
} from "../EmployeeDetail.thunk";
import { toast } from "react-toastify";

interface IGrantFullRightsModalProps {
    onClose: () => void;
}

export interface IFormDataGrantFull {
    guardId: number;
    customerPackageId: number;
    effectiveFrom: string;
    effectiveTo?: string;
    grantedBy: string;
    reason?: string;
}

const GrantFullRightsModal = ({ onClose }: IGrantFullRightsModalProps) => {
    const data = useSelector(selectPackageService);
    const param = useParams();
    const dispatch = useDispatch<AppDispatch>();
    const { customerPackageId, id: employeeId } = param;
    const [formDataGrantFull, setFormDataGrantFull] =
        useState<IFormDataGrantFull>(InitDataFormGrantFull);

    const handleChangeInput = (
        e: ChangeEvent<HTMLInputElement | HTMLTextAreaElement>
    ) => {
        const { name, value } = e.target;
        setFormDataGrantFull((prev) => ({
            ...prev,
            grantedBy: "admin",
            guardId: +employeeId!,
            customerPackageId: +customerPackageId!,
            [name]: value,
        }));
    };
    const handleCancelAccessFull = () => {
        setFormDataGrantFull(InitDataFormGrantFull);
        onClose();
    };

    const handleSubmit = async () => {
        const resultAction = await dispatch(
            handleGrantFullRightsAccessThunk(formDataGrantFull)
        );
        if (handleGrantFullRightsAccessThunk.fulfilled.match(resultAction)) {
            resultAction.payload.match({
                ok: (val) => {
                    dispatch(
                        handleCheckIsGrantFullRightsAccessThunk({
                            guardId: employeeId!,
                            customerPackageId: customerPackageId!,
                        })
                    );
                    handleCancelAccessFull();
                    toast.success(val.data);
                },
                err: (error) => {
                    toast.error(error.message);
                },
            });
        }
    };
    const isEffectiveFromAvailable =
        formDataGrantFull.effectiveFrom.trim() !== "";

    return (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 font-[roboto]">
            <div className="bg-white rounded-2xl shadow-2xl w-full max-w-xl transform transition-all duration-300 scale-100 max-h-[90vh] overflow-y-auto">
                <div className="relative p-6 pb-0">
                    <button
                        onClick={handleCancelAccessFull}
                        title="close"
                        className="hover:cursor-pointer absolute right-4 top-4 p-2 hover:bg-gray-100 rounded-full transition-colors duration-200"
                    >
                        <X className="w-5 h-5 text-gray-500" />
                    </button>

                    <div className="flex items-center gap-3 mb-6">
                        <div className="p-3 bg-green-100 rounded-full">
                            <Shield className="w-6 h-6 text-green-600" />
                        </div>
                        <div>
                            <h2 className="text-xl font-bold text-gray-800">
                                Grant Full Rights
                            </h2>
                            <p className="text-sm text-gray-600">
                                Assign complete access permissions
                            </p>
                        </div>
                    </div>

                    {data.locationName && (
                        <div className="mb-4">
                            <p className="text-sm text-gray-600">
                                <strong>Location:</strong> {data.locationName}
                            </p>
                        </div>
                    )}
                </div>

                <div className="p-6 pt-4">
                    <div className="space-y-5">
                        <div className="flex gap-5">
                            <div>
                                <label
                                    className="flex items-center gap-2 text-sm font-semibold text-gray-700 mb-2"
                                    htmlFor="effectiveFrom"
                                >
                                    <Calendar className="w-4 h-4 text-purple-500" />
                                    Effective From
                                </label>
                                <input
                                    type="datetime-local"
                                    name="effectiveFrom"
                                    id="effectiveFrom"
                                    title="effectiveFrom"
                                    value={formDataGrantFull.effectiveFrom}
                                    onChange={handleChangeInput}
                                    className="w-full px-4 py-3 border border-gray-200 rounded-xl focus:ring-2 focus:ring-green-500 focus:border-transparent transition-all duration-200 bg-white text-gray-800 focus:outline-none"
                                />
                            </div>

                            <div>
                                <label
                                    className="flex items-center gap-2 text-sm font-semibold text-gray-700 mb-2"
                                    htmlFor="effectiveTo"
                                >
                                    <Calendar className="w-4 h-4 text-orange-500" />
                                    Effective To
                                </label>
                                <input
                                    type="datetime-local"
                                    name="effectiveTo"
                                    id="effectiveTo"
                                    title="effectiveTo"
                                    onChange={handleChangeInput}
                                    className="w-full px-4 py-3 border border-gray-200 rounded-xl focus:ring-2 focus:ring-green-500 focus:border-transparent transition-all duration-200 bg-white text-gray-800 focus:outline-none"
                                />
                            </div>
                        </div>

                        <div>
                            <label
                                className="flex items-center gap-2 text-sm font-semibold text-gray-700 mb-2"
                                htmlFor="reason"
                            >
                                <FileText className="w-4 h-4 text-indigo-500" />
                                Reason
                            </label>
                            <textarea
                                placeholder="Enter the reason for granting access..."
                                rows={4}
                                name="reason"
                                id="reason"
                                onChange={handleChangeInput}
                                className="w-full px-4 py-3 border border-gray-200 rounded-xl focus:ring-2 focus:ring-green-500 focus:border-transparent transition-all duration-200 bg-white text-gray-800 resize-none focus:outline-none"
                            />
                        </div>
                    </div>

                    <div className="flex gap-3 mt-8">
                        <button
                            type="button"
                            onClick={handleCancelAccessFull}
                            className="hover:cursor-pointer flex-1 px-6 py-3 border border-gray-200 text-gray-600 rounded-xl hover:bg-gray-50 font-semibold transition-all duration-200"
                        >
                            Cancel
                        </button>
                        <button
                            disabled={!isEffectiveFromAvailable}
                            className={`flex-1 px-6 py-3 bg-gradient-to-r text-white rounded-xl font-semibold shadow-lg hover:shadow-xl transition-all duration-300 transform hover:scale-105 ${
                                !isEffectiveFromAvailable
                                    ? "bg-gray-400 cursor-not-allowed"
                                    : "from-green-500 to-green-600 hover:from-green-600 hover:to-green-700 hover:cursor-pointer"
                            }`}
                            onClick={handleSubmit}
                        >
                            Grant Access
                        </button>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default GrantFullRightsModal;
