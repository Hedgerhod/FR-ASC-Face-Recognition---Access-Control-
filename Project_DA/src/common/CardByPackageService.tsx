import BenefitService from "@/components/Package/BenefitService";
import type { IGroupedPackage } from "@/types/common.type";
import { useState } from "react";
import { FaCrown, FaStar } from "react-icons/fa";
import { FaUsersGear } from "react-icons/fa6";
import { MdLocalOffer } from "react-icons/md";

interface ICardByPackageServiceProps {
    plan: IGroupedPackage;
    showFeatures?: boolean;
    checkUpdate?: {
        isUpdate: boolean;
        packageNameRegister: string;
    };
    userDefault?: number;
    onClickBuyPackage: (
        packageTypeId: number,
        packageName: string,
        subPackageId: number,
        subPackageName: string,
        discount: number
    ) => void;
}
export interface ISelectedOption {
    subPackageId: number;
    monthRegister: number;
    discountOption: number;
}
const CardByPackageService = ({
    plan,
    showFeatures = true,
    checkUpdate = { isUpdate: false, packageNameRegister: "" },
    userDefault = 0,
    onClickBuyPackage,
}: ICardByPackageServiceProps) => {
    const isPremium = plan.packageTypeId === 1;
    const isOverLimit = userDefault > plan.maxUsers;

    const [selectedOption, setSelectedOption] =
        useState<ISelectedOption | null>(null);
    const [openSelectPackageMonth, setOpenSelectPackageMonth] =
        useState<boolean>(false);

    const formatCurrency = (amount: number) => {
        return new Intl.NumberFormat("vi-VN").format(amount);
    };

    const handleSelectOption = () => {
        setOpenSelectPackageMonth(true);
    };
    const handleCancelOption = () => {
        setOpenSelectPackageMonth(false);
    };

    const calculateDiscount = (option: any, baseOption: any) => {
        if (option.durationMonths <= baseOption.durationMonths) return 0;
        const basePrice = baseOption.fee * option.durationMonths;
        return Math.round(((basePrice - option.fee) / basePrice) * 100);
    };

    const handlePickOption = (
        subPackageId: number,
        monthRegister: number,
        discount: number
    ) => {
        setSelectedOption((prev) => ({
            ...prev,
            subPackageId,
            monthRegister,
            discountOption: discount,
        }));
    };

    const handleConfirmSelectOption = (
        packageTypeId: number,
        packageName: string,
        subPackageId: number,
        subPackageName: string,
        discount: number
    ) => {
        onClickBuyPackage(
            packageTypeId,
            packageName,
            subPackageId,
            subPackageName,
            discount
        );
    };
    return (
        <div
            className={`p-6 rounded-xl shadow-lg hover:shadow-xl transition-all duration-300 border-2
            ${
                isPremium
                    ? "bg-gradient-to-br from-indigo-50 to-purple-50 border-indigo-300 transform hover:-translate-y-1"
                    : "bg-white border-gray-200"
            }`}
        >
            <div className="flex justify-between items-start mb-6">
                <h3
                    className={`text-2xl font-bold flex items-center
                    ${isPremium ? "text-indigo-700" : "text-gray-800"}
                `}
                >
                    {isPremium && <FaCrown className="text-yellow-500 mr-2" />}
                    {plan.packageName}
                </h3>
                {isPremium && (
                    <span className="flex items-center  gap-2 bg-gradient-to-r from-indigo-600 to-purple-600 text-white text-xs font-semibold px-3 py-1 rounded-full shadow-sm">
                        <FaStar />
                        <span className="max-[1290px]:hidden">Popular</span>
                    </span>
                )}
            </div>

            <div className="mb-6 flex items-center justify-between">
                <div
                    className={`space-y-1 ${
                        isPremium ? "text-indigo-600" : "text-gray-600"
                    }`}
                >
                    <p className="text-lg font-medium flex items-center gap-2">
                        <FaUsersGear />
                        <span className="max-[1290px]:hidden">Max Users: </span>

                        <span
                            className={`font-bold ${
                                isPremium ? "text-indigo-800" : "text-gray-800"
                            }`}
                        >
                            {plan.maxUsers}
                        </span>
                    </p>
                    <p className="text-lg font-medium flex items-center gap-2">
                        <FaUsersGear />
                        <span className="max-[1290px]:hidden">
                            Scans/Month:{" "}
                        </span>

                        <span
                            className={`font-bold ${
                                isPremium ? "text-indigo-800" : "text-gray-800"
                            }`}
                        >
                            {plan.maxFacesScansPerMonth}
                        </span>
                    </p>
                </div>
                {(checkUpdate.packageNameRegister !== plan.packageName ||
                    isOverLimit) && (
                    <button
                        className="hover:cursor-pointer flex items-center justify-center gap-2 px-3 py-2 text-white bg-indigo-600 hover:bg-indigo-700 rounded-lg font-medium shadow transition"
                        onClick={handleSelectOption}
                    >
                        <MdLocalOffer />
                        <span className="max-[1290px]:hidden">Options</span>
                    </button>
                )}
            </div>

            <BenefitService isPremium={isPremium} showFeatures={showFeatures} />
            {openSelectPackageMonth && (
                <div className="mt-6 mb-4 space-y-3">
                    <div className="flex justify-between items-center mb-2">
                        <h4 className="font-semibold text-gray-700">
                            Subscription Options:
                        </h4>
                        <button
                            className="hover:cursor-pointer flex items-center justify-center h-6 px-3 bg-purple-50 hover:bg-purple-100 text-purple-700 text-xs font-medium rounded-lg transition-colors duration-200 ease-in-out shadow-sm hover:shadow"
                            onClick={handleCancelOption}
                        >
                            Hide
                        </button>
                    </div>
                    {plan.options?.map((option) => {
                        const discount = calculateDiscount(
                            option,
                            plan.options[0]
                        );

                        return (
                            <div
                                key={option.id}
                                className={`p-3 border rounded-lg cursor-pointer transition-all
                                ${
                                    selectedOption?.subPackageId === option.id
                                        ? isPremium
                                            ? "border-purple-500 bg-purple-50"
                                            : "border-indigo-500 bg-indigo-50"
                                        : "border-gray-200 hover:border-indigo-300"
                                }
                            `}
                                onClick={() =>
                                    handlePickOption(
                                        option.id,
                                        option.durationMonths,
                                        discount
                                    )
                                }
                            >
                                <div className="flex justify-between items-center">
                                    <div>
                                        <span className="font-medium">
                                            {option.durationMonths} month
                                            {option.durationMonths > 1
                                                ? "s"
                                                : ""}
                                        </span>
                                        {discount > 0 && (
                                            <span
                                                className={`ml-2 text-xs px-2 py-0.5 rounded-full
                                            ${
                                                isPremium
                                                    ? "bg-purple-100 text-purple-800"
                                                    : "bg-indigo-100 text-indigo-800"
                                            }
                                        `}
                                            >
                                                Save {discount}%
                                            </span>
                                        )}
                                    </div>
                                    <span
                                        className={`font-bold ${
                                            isPremium
                                                ? "text-purple-700"
                                                : "text-indigo-700"
                                        }`}
                                    >
                                        {formatCurrency(option.fee)}
                                    </span>
                                </div>
                                {option.durationMonths > 1 && (
                                    <div className="text-xs text-gray-500 mt-1">
                                        {formatCurrency(
                                            Math.round(
                                                option.fee /
                                                    option.durationMonths
                                            )
                                        )}{" "}
                                        VND/Mo
                                    </div>
                                )}
                            </div>
                        );
                    })}
                </div>
            )}

            <button
                onClick={() => {
                    if (selectedOption) {
                        handleConfirmSelectOption(
                            plan.packageTypeId,
                            plan.packageName,
                            selectedOption.subPackageId,
                            String(selectedOption.monthRegister),
                            selectedOption.discountOption
                        );
                    } else {
                        handleSelectOption();
                    }
                }}
                className={`mt-6 w-full py-3 px-4 rounded-lg font-semibold transition-all flex items-center justify-center
                        ${
                            isPremium
                                ? "text-white shadow-md bg-gradient-to-r from-indigo-600 to-purple-600 hover:from-indigo-700 hover:to-purple-700"
                                : "text-indigo-600 border border-indigo-300 bg-white hover:bg-indigo-50 shadow-sm"
                        }
                        ${
                            (checkUpdate.isUpdate &&
                                checkUpdate.packageNameRegister ===
                                    plan.packageName) ||
                            isOverLimit
                                ? "opacity-50 cursor-not-allowed"
                                : "hover:shadow-lg cursor-pointer"
                        }
                `}
                disabled={
                    checkUpdate.isUpdate
                        ? checkUpdate.packageNameRegister ===
                              plan.packageName || isOverLimit
                        : false
                }
            >
                {selectedOption ? (
                    <>
                        <span>Buy Now -</span>
                        <span className="ml-1 font-bold">
                            {formatCurrency(
                                plan.options.find(
                                    (o) => o.id === selectedOption.subPackageId
                                )?.fee || 0
                            )}
                        </span>
                    </>
                ) : (
                    "Select an Option"
                )}
            </button>
        </div>
    );
};

export default CardByPackageService;
