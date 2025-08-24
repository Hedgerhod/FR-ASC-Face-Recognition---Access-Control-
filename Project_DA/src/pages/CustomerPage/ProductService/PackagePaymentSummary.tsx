import { features } from "@/data/employee.data";
import type { AppDispatch } from "@/store/store";
import type {
    IAllPayment,
    IDataChildrenBERegisterPackage,
    IPayment,
} from "@/types/servicePacket";
import { calculateMonths, formatDateValueDDMMYYYY } from "@/utils/utils";
import { CgCardDiamonds } from "react-icons/cg";
import {
    FiChevronRight,
    FiClock,
    FiMapPin,
    FiUsers,
    FiCalendar,
    FiX,
    FiShield,
} from "react-icons/fi";
import { MdOutlinePayment } from "react-icons/md";
import { RiSecurePaymentFill } from "react-icons/ri";
import { useDispatch } from "react-redux";
import { toast } from "react-toastify";
import { handleCancelPaymentThunk } from "./ServicePlans.thunk";

interface IPackagePaymentSummaryProps {
    onCancelPayment: () => void;
    paymentInfo: IPayment;
    customerPackageInfo: IDataChildrenBERegisterPackage;
    discount: number;
}

const PackagePaymentSummary = ({
    onCancelPayment,
    paymentInfo,
    customerPackageInfo,
    discount,
}: IPackagePaymentSummaryProps) => {
    const paymentData: IAllPayment = {
        payment: paymentInfo,
        customerPackage: customerPackageInfo,
    };
    const dispatch = useDispatch<AppDispatch>();
    const handlePayment = () => {
        if (paymentData.payment.approvalUrl) {
            window.location.href = paymentData.payment.approvalUrl;
        } else {
            toast.error("Payment link is not available.");
        }
    };
    const handleCancelModelPayment = async () => {
        const resultAction = await dispatch(
            handleCancelPaymentThunk(paymentData.payment.paymentId)
        );
        if (handleCancelPaymentThunk.fulfilled.match(resultAction)) {
            resultAction.payload.match({
                ok: (data) => {
                    onCancelPayment();
                    toast.info(data.message);
                },
                err: (error) => {
                    toast.error(error.generic?.[0] ?? "Some Error");
                },
            });
        }
    };
    const formatCurrency = (amount: number) => {
        return new Intl.NumberFormat("vi-VN", {
            style: "currency",
            currency: "VND",
        })
            .format(amount)
            .replace("₫", "VND");
    };

    return (
        <div className="fixed inset-0 z-50 bg-black/40 flex justify-center items-center px-4 sm:px-8 font-[roboto]">
            <div className="w-full max-w-2xl bg-white rounded-xl shadow-xl overflow-hidden transition-all duration-300">
                <div className="bg-gradient-to-r from-blue-600 to-blue-500 px-6 py-8 max-[1600px]:py-3 text-white relative">
                    <button
                        onClick={handleCancelModelPayment}
                        title="close"
                        className="hover:cursor-pointer absolute top-4 right-4 p-1 rounded-full hover:bg-white/20 transition-colors"
                    >
                        <FiX className="w-5 h-5" />
                    </button>
                    <div className="flex items-center gap-3">
                        <div className="bg-white/20 p-2 rounded-lg">
                            <RiSecurePaymentFill className="w-6 h-6" />
                        </div>
                        <div>
                            <h2 className="text-xl font-bold">
                                Confirm Your Purchase
                            </h2>
                            <p className="text-sm opacity-90 mt-1">
                                Review package details before payment
                            </p>
                        </div>
                    </div>
                </div>

                <div className="px-6 py-4 max-[1600px]:py-2 border-b border-gray-100">
                    <div className="flex justify-between items-center mb-4">
                        <div>
                            <h3 className="text-xl font-bold text-gray-900 leading-snug">
                                {paymentData.customerPackage.packageName}{" "}
                                Package
                            </h3>
                            <div className="flex items-center gap-1 mt-1 text-sm max-[1600px]:text-xs">
                                <span className="text-gray-600 font-medium">
                                    {paymentData.customerPackage.customerName}
                                </span>
                                <span className="text-gray-400">|</span>
                                <span className="text-blue-600 font-medium underline hover:text-blue-700 transition">
                                    {calculateMonths(
                                        paymentData.customerPackage.startDate,
                                        paymentData.customerPackage.endDate
                                    )}{" "}
                                    month subscription
                                </span>
                            </div>
                        </div>
                        <span className="bg-blue-100 text-blue-800 text-xs font-medium px-3 py-1 rounded-full flex items-center gap-1 ">
                            <FiClock className="w-3 h-3" />{" "}
                            <span className="mt-[1px]">Pending</span>
                        </span>
                    </div>

                    <div className="grid grid-cols-2 max-[500px]:grid-cols-1 gap-4 text-sm max-[500px]:text-xs">
                        <div className="flex items-start gap-3 min-w-0">
                            <FiMapPin className="text-blue-500 mt-1 flex-shrink-0 text-lg" />
                            <div className="min-w-0">
                                <p className="text-gray-500 font-medium">
                                    Location
                                </p>
                                <p className="font-semibold text-gray-800 truncate">
                                    {paymentData.customerPackage.locationName}
                                </p>
                                <p className="text-xs text-gray-500 truncate">
                                    {paymentData.customerPackage.area}
                                </p>
                            </div>
                        </div>

                        <div className="flex items-start gap-3 min-w-0">
                            <FiCalendar className="text-blue-500 mt-1 flex-shrink-0 text-lg" />
                            <div className="min-w-0">
                                <p className="text-gray-500 font-medium">
                                    Subscription Period
                                </p>
                                <div className="flex items-center gap-2 mt-1 flex-wrap">
                                    <p className="font-semibold text-gray-800">
                                        {formatDateValueDDMMYYYY(
                                            paymentData.customerPackage
                                                .startDate
                                        )}
                                    </p>
                                    <span className="text-xs text-gray-400">
                                        to
                                    </span>
                                    <p className="font-semibold text-gray-800">
                                        {formatDateValueDDMMYYYY(
                                            paymentData.customerPackage.endDate
                                        )}
                                    </p>
                                </div>
                            </div>
                        </div>

                        <div className="flex items-start gap-3 min-w-0">
                            <FiUsers className="text-blue-500 mt-1 flex-shrink-0 text-lg" />
                            <div className="min-w-0">
                                <p className="text-gray-500 font-medium">
                                    Max Users
                                </p>
                                <p className="font-semibold text-gray-800">
                                    {paymentData.customerPackage.maxUsers}
                                </p>
                            </div>
                        </div>

                        <div className="flex items-start gap-3 min-w-0">
                            <CgCardDiamonds className="text-blue-500 mt-1 flex-shrink-0 text-lg" />
                            <div className="min-w-0">
                                <p className="text-gray-500 font-medium">
                                    Payment ID
                                </p>
                                <p className="font-semibold text-gray-800 truncate">
                                    {paymentData.payment.paymentId}
                                </p>
                            </div>
                        </div>
                    </div>
                </div>

                <div className="px-6 py-2 border-b border-gray-100">
                    <h3 className="text-lg font-bold text-gray-800 mb-3">
                        Package Features
                    </h3>
                    <div className="grid grid-cols-2 gap-3">
                        {features.map((feature, index) => (
                            <div
                                key={index}
                                className="flex items-center gap-3"
                            >
                                <div className="w-5 h-5 rounded-full flex items-center justify-center">
                                    {feature.icon}
                                </div>
                                <span className="text-sm text-gray-700">
                                    {feature.name}
                                </span>
                            </div>
                        ))}
                    </div>
                </div>

                <div className="px-6 py-2">
                    <h3 className="text-lg font-bold text-gray-800 mb-3">
                        Payment Summary
                    </h3>
                    <div className="bg-gray-50 rounded-lg p-4 space-y-3">
                        <div className="flex justify-between items-center">
                            <span className="text-gray-600">Package</span>
                            <span className="font-medium text-gray-800">
                                {formatCurrency(
                                    paymentData.customerPackage.fee /
                                    (1 - discount / 100)
                                )}
                            </span>
                        </div>
                        <div className="flex justify-between items-center">
                            <span className="text-gray-600 text-sm">
                                Amount discounted ({discount}%)
                            </span>
                            <span className="font-medium text-gray-800">
                                -{" "}
                                {formatCurrency(
                                    paymentData.customerPackage.fee /
                                    (1 - discount / 100) * (discount / 100)
                                )}
                            </span>
                        </div>
                        <div className="flex justify-between items-center pt-3 border-t border-gray-200">
                            <span className="font-bold text-gray-800">
                                Total Amount
                            </span>
                            <span className="text-blue-600 font-bold">
                                {formatCurrency(
                                    paymentData.customerPackage.fee
                                )}
                            </span>
                        </div>
                    </div>

                    <div className="mt-6 space-y-3 max-[1600px]:mt-2">
                        <button
                            onClick={handlePayment}
                            className="hover:cursor-pointer w-full bg-gradient-to-r from-blue-600 to-blue-500 hover:from-blue-700 hover:to-blue-600 text-white font-medium py-3 px-4 rounded-lg shadow-sm transition-all duration-200 flex items-center justify-center gap-2"
                        >
                            <MdOutlinePayment className="w-5 h-5" />
                            <span>Proceed to Payment</span>
                            <FiChevronRight className="w-4 h-4" />
                        </button>
                        <button
                            onClick={handleCancelModelPayment}
                            className="hover:cursor-pointer w-full border border-gray-300 hover:border-gray-400 text-gray-700 hover:text-gray-900 font-medium py-2 px-4 rounded-lg shadow-sm transition-all duration-200"
                        >
                            Cancel
                        </button>
                    </div>

                    <div className="mt-4 flex items-center justify-center gap-2 text-xs text-gray-500 min-[1700px]:pb-2">
                        <FiShield className="text-green-500" />
                        <span>Secure payment processed by PayPal</span>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default PackagePaymentSummary;
