import BannerRegisterPackage from "@/common/BannerRegisterPackage";
import CardByPackageService from "@/common/CardByPackageService";
import type { IInputFormField } from "@/common/InputField";
import InputField from "@/common/InputField";
import Loading from "@/common/Loading";
import Pagination from "@/common/Pagination";
import type { IOption } from "@/common/SelectField";
import SelectMuilti from "@/common/SelectMuilti";
import ToolBar from "@/common/ToolBar";
import ProfileIncompleteBanner from "@/components/customer/ProfileIncompleteBanner";
import CardPackagePurchased from "@/components/Package/CardPackagePurchased";
import { controlPointInputData } from "@/data/employee.data";
import { useProfileCompleteness } from "@/hooks/useProfileCompleteness";
import type { AppDispatch } from "@/store/store";
import type { IErrors } from "@/types/common.type";
import type {
    IContentDataDiscount,
    IDataChildrenBERegisterPackage,
    IFormZoneFe,
} from "@/types/servicePacket";
import { motion } from "framer-motion";
import { useCallback, useEffect, useState, type ChangeEvent } from "react";
import { FaMapMarkedAlt, FaPlusCircle } from "react-icons/fa";
import { FiInfo } from "react-icons/fi";
import { RiGalleryView2 } from "react-icons/ri";
import { useDispatch, useSelector } from "react-redux";
import { useNavigate } from "react-router";
import { toast } from "react-toastify";
import * as yup from "yup";
import PackagePaymentSummary from "./PackagePaymentSummary";
import {
    initializePackage,
    selectCustomerPackageInfo,
    selectListDiscount,
    selectListPackage,
    selectListPackagePurchased,
    selectLoading,
    selectPagination,
    selectPaymentInfo,
} from "./ServicePlans.slice";
import {
    fetchAllPackageThunk,
    handleFetchDiscountPackageThunk,
    handleGetAllPurchasedPackageServiceThunk,
    handleRegisterPackageThunk,
} from "./ServicePlans.thunk";

export interface IBuyPackage {
    packageId: number;
    namePackage: string;
    discount: number;
}
const ServicePlansPage = () => {
    const [isShowPacket, setIsShowPacket] = useState<boolean>(false);
    const [errors, setErrors] = useState<IErrors>({});
    const [formZone, setFormZone] = useState<IFormZoneFe>({
        locationName: "",
        area: "",
    });
    const [buyPackage, setBuyPackage] = useState<IBuyPackage>({
        packageId: 0,
        namePackage: "",
        discount: 0,
    });
    const [discountId, setDiscountId] = useState<number | null>(null);
    const [isPremium, setIsPremium] = useState<boolean>(false);
    const [showModalPayment, setShowModalPayment] = useState<boolean>(false);
    const [currentPage, setCurrentPage] = useState<number>(0);

    const size: number = 5;
    const discounts = useSelector(selectListDiscount);
    // Tìm discount từ discountCode đã chọn
    const selectedDiscount = discounts.find((d: IContentDataDiscount) => d.id === discountId);
    const listPackage = useSelector(selectListPackage);
    const listPackagePurchased = useSelector(selectListPackagePurchased);
    const isLoading = useSelector(selectLoading);
    const paymentInfo = useSelector(selectPaymentInfo);
    const customerPackageInfo = useSelector(selectCustomerPackageInfo);
    const pagination = useSelector(selectPagination);

    const [filterListPackagePurchased, setFilterListPackagePurchased] =
        useState<IDataChildrenBERegisterPackage[]>(listPackagePurchased);

    const dispatch = useDispatch<AppDispatch>();
    const navigate = useNavigate();
    const { isComplete, isLoading: isProfileCheckLoading } =
        useProfileCompleteness();

    useEffect(() => {
        return () => {
            dispatch(initializePackage());
            handleInitData();
        };
    }, [dispatch]);

    useEffect(() => {
        dispatch(
            handleGetAllPurchasedPackageServiceThunk({
                page: currentPage,
                size,
            })
        );
    }, []);

    useEffect(() => {
        setFilterListPackagePurchased(listPackagePurchased);
    }, [listPackagePurchased]);

    const handleInitData = () => {
        dispatch(initializePackage());
        setIsPremium(false);
        setBuyPackage({ packageId: 0, namePackage: "", discount: 0 });
        setFormZone({ locationName: "", area: "" });
        setIsShowPacket(false);
    };

    const handleChangePage = (page: number) => {
        setCurrentPage(page - 1);
        dispatch(
            handleGetAllPurchasedPackageServiceThunk({
                page: page - 1,
                size,
            })
        );
    };

    const handleChangeFormZone = (e: ChangeEvent<HTMLInputElement>) => {
        const { name, value } = e.target;
        setFormZone((prev) => ({
            ...prev,
            [name]: value,
        }));
        setErrors((prev) => ({
            ...prev,
            [name]: "",
        }));
    };

    const validateSchema = yup.object({
        locationName: yup.string().required("Location Name cannot be blank !"),
        area: yup.string().required("Area cannot be blank !"),
    });

    const handleAddZone = async () => {
        setErrors({});
        try {
            if (isProfileCheckLoading) {
                toast.info("Checking profile information...");
                return;
            }

            if (isComplete === false) {
                toast.error(
                    "Please complete your profile information before adding a package"
                );
                navigate("/customer/profile");
                return;
            }

            await validateSchema.validate(formZone, {
                abortEarly: false,
            });
            await dispatch(fetchAllPackageThunk({ page: 0, size: 10 }));
            await dispatch(handleFetchDiscountPackageThunk());
            setIsShowPacket(true);
        } catch (error: unknown) {
            const newErrors: Record<string, string> = {};

            if (error instanceof yup.ValidationError) {
                error.inner.forEach((err: yup.ValidationError) => {
                    newErrors[err.path!] = err.message;
                });
                setErrors(newErrors);
            }
        }
    };

    const handleBuyPackage = async (
        packageTypeId: number,
        packageName: string,
        subPackageId: number,
        subPackageName: string,
        discount: number
    ) => {
        if (packageTypeId === 1) {
            setIsPremium(true);
        } else {
            setIsPremium(false);
        }
        setBuyPackage((prev) => ({
            ...prev,
            packageId: subPackageId,
            namePackage: `${packageName} - ${subPackageName} Month`,
            discount,
        }));
    };

    const discountSelect: IOption[] = [
        { value: "null", label: "No coupon code selected" },
        ...discounts.map((discount: IContentDataDiscount) => ({
            value: String(discount.id),
            label: discount.code,
        })),
    ];

    const handleCancelModelPayment = () => {
        setShowModalPayment(false);
    };

    const handleRegisterPackage = async () => {
        setErrors({});
        try {
            await validateSchema.validate(formZone, {
                abortEarly: false,
            });
            const formRegisterPackage = {
                ...formZone,
                packageId: buyPackage.packageId,
            };
            const { packageId, locationName, area } = formRegisterPackage;
            const resultAction = await dispatch(
                handleRegisterPackageThunk({
                    packageId,
                    locationName,
                    area,
                    discountCodeId: discountId,
                })
            );
            if (handleRegisterPackageThunk.fulfilled.match(resultAction)) {
                resultAction.payload.match({
                    ok: (_data) => {
                        setShowModalPayment(true);
                        toast.success("You need to confirm before payment");
                    },
                    err: (error) => {
                        toast.error(error.general[0]);
                    },
                });
            }
        } catch (error: unknown) {
            const newErrors: Record<string, string> = {};

            if (error instanceof yup.ValidationError) {
                error.inner.forEach((err: yup.ValidationError) => {
                    newErrors[err.path!] = err.message;
                });
                setErrors(newErrors);
            }
        }
    };
    const handleGetAllDataPurchasedPackageService = useCallback(async () => {
        dispatch(
            handleGetAllPurchasedPackageServiceThunk({
                page: currentPage,
                size,
            })
        );
    }, [dispatch]);

    const handleChangeDiscount = (discount: IOption) => {
        setDiscountId(+discount.value);
    };

    const handelSearchPurchasedPackageService = (filterValue: string) => {
        const filterListData = listPackagePurchased.filter(
            (packageService: IDataChildrenBERegisterPackage) =>
                packageService.locationName
                    .toLowerCase()
                    .includes(filterValue.toLowerCase())
        );
        setFilterListPackagePurchased(filterListData);
    };

    return (
        <div className="flex-1 p-8 overflow-auto ml-5 max-[1600px]:p-3 font-[roboto]">
            {isLoading && <Loading></Loading>}
            <div className="max-w-8xl mx-auto">
                {/* Show profile incomplete banner if profile is not complete */}
                {isComplete === false && !isProfileCheckLoading && (
                    <ProfileIncompleteBanner onComplete={() => {}} />
                )}

                <motion.div
                    initial={{ opacity: 0, y: 20 }}
                    animate={{ opacity: 1, y: 0 }}
                    transition={{ duration: 0.5 }}
                    className="text-center mb-5 mt-2"
                >
                    <h1 className="text-3xl md:text-4xl font-bold text-indigo-800 mb-2">
                        Choose the right service package
                    </h1>
                    <p className="text-gray-600 text-lg">
                        Upgrade your facial check-in management experience
                    </p>
                </motion.div>

                <div
                    className={
                        isShowPacket
                            ? "lg:flex gap-8 items-start"
                            : "max-w-8xl mx-auto flex items-center"
                    }
                >
                    <div
                        className={`bg-white rounded-xl p-6 shadow-md border border-gray-100 ${
                            isShowPacket ? "lg:w-96 mb-8 lg:mb-0" : "w-full"
                        }`}
                    >
                        <div className="flex items-center gap-3 mb-4">
                            <div className="p-2 bg-indigo-100 rounded-lg">
                                <FaMapMarkedAlt className="text-indigo-600 text-xl" />
                            </div>
                            <div>
                                <h2 className="text-xl font-semibold text-gray-800">
                                    Register New Service Packages
                                </h2>
                                <p className="text-sm text-gray-500">
                                    Assign custom Control Point within your
                                    building or campus
                                </p>
                            </div>
                        </div>

                        <div
                            className={
                                isShowPacket
                                    ? "space-y-4"
                                    : "grid md:grid-cols-3 gap-2 items-center"
                            }
                        >
                            {controlPointInputData.map(
                                (formField: IInputFormField) => {
                                    return (
                                        <InputField
                                            id={formField.id}
                                            label={formField.label}
                                            classNameProps={
                                                formField.classNameProps
                                            }
                                            icon={formField.icon}
                                            key={formField.id}
                                            placeholder={formField.placeholder}
                                            type={formField.type}
                                            onChangeInput={handleChangeFormZone}
                                            value={
                                                formZone[
                                                    formField.id as keyof IFormZoneFe
                                                ] || ""
                                            }
                                            error={errors[formField.id]}
                                        ></InputField>
                                    );
                                }
                            )}

                            {buyPackage.packageId != 0 && (
                                <>
                                    <div className="flex flex-col min-h-[78px]">
                                        <span className="text-sm font-medium text-gray-700 mb-4">
                                            Service Package :
                                        </span>
                                        <BannerRegisterPackage
                                            isPremium={isPremium}
                                            name={buyPackage.namePackage}
                                        ></BannerRegisterPackage>
                                    </div>
                                    {discounts.length != 0 ? (
                                        <SelectMuilti
                                            id="discountCode"
                                            label="Discount Code (optional)"
                                            classNameProps="flex flex-col min-h-[78px]"
                                            isMulti={false}
                                            options={discountSelect}
                                            placeholder="Choice discount"
                                            valueProps={discountSelect.find(
                                                (optionDiscount) =>
                                                    optionDiscount.value ==
                                                    String(discountId)
                                            )}
                                            onChangeSelect={
                                                handleChangeDiscount as (
                                                    values:
                                                        | IOption
                                                        | readonly IOption[]
                                                        | null
                                                ) => void
                                            }
                                        />
                                    ) : (
                                        <div className="mb-4 p-3 bg-gray-50 rounded-md text-center border border-transparent hover:border-gray-300 transition-all duration-300 mt-5">
                                            <div className="flex items-center justify-center gap-2">
                                                <FiInfo className="text-yellow-500 w-4 h-4" />
                                                <p className="text-sm text-gray-600">
                                                    No discount codes available
                                                    at this time
                                                </p>
                                            </div>
                                        </div>
                                    )}
                                </>
                            )}

                            <div className="w-full flex gap-2 mt-1 justify-end">
                                <button
                                    className="hover:cursor-pointer flex items-center justify-center gap-2 px-6 py-2 text-white bg-indigo-600 hover:bg-indigo-700 rounded-lg font-medium shadow transition"
                                    title="Add Package"
                                    onClick={
                                        buyPackage.packageId === 0
                                            ? handleAddZone
                                            : handleRegisterPackage
                                    }
                                >
                                    <FaPlusCircle className="text-base" />
                                    <span className=" max-[1280px]:hidden">
                                        {buyPackage.packageId === 0
                                            ? "Add Package"
                                            : "Buy Package"}
                                    </span>
                                </button>

                                <button
                                    className=" hover:cursor-pointer flex items-center justify-center gap-2  px-6 py-2 text-white bg-emerald-600 hover:bg-emerald-700 rounded-lg font-medium shadow transition"
                                    title="View all package"
                                    onClick={
                                        handleGetAllDataPurchasedPackageService
                                    }
                                >
                                    <RiGalleryView2 />
                                    <span className=" max-[1280px]:hidden">
                                        View All
                                    </span>
                                </button>
                            </div>
                        </div>
                    </div>

                    {isShowPacket && (
                        <div className="flex-1">
                            <div className="grid  min-[600px]:grid-cols-2 min-[800px]:grid-cols-3 max-[700px]:grid-cols-1 gap-6">
                                {listPackage.map((plan, idx) => (
                                    <motion.div
                                        key={idx}
                                        initial={{ opacity: 0, y: 40 }}
                                        animate={{ opacity: 1, y: 0 }}
                                        transition={{
                                            duration: 0.4,
                                            delay: idx * 0.1,
                                        }}
                                    >
                                        {plan.packageName === "Active" && (
                                            <div className="absolute top-0 right-0 bg-green-600 text-white text-xs font-bold px-3 py-1 rounded-bl-lg">
                                                Available
                                            </div>
                                        )}
                                        <CardByPackageService
                                            plan={plan}
                                            key={plan.packageTypeId}
                                            onClickBuyPackage={handleBuyPackage}
                                        ></CardByPackageService>
                                    </motion.div>
                                ))}
                            </div>
                        </div>
                    )}
                </div>
                <div className="bg-white rounded-xl shadow p-4 md:p-6 mt-6">
                    <ToolBar
                        title="All Service Packages Purchased"
                        textButtonAdd="Add Employees"
                        isAddData={false}
                        isViewAll={false}
                        textButtonGetAllData="View All"
                        handleSearch={handelSearchPurchasedPackageService}
                        handleGetAllDataUser={
                            handleGetAllDataPurchasedPackageService
                        }
                    ></ToolBar>

                    {listPackagePurchased.length > 0 ? (
                        <div className=" grid max-[660px]:grid-cols-1 max-[1100px]:grid-cols-2 grid-cols-5 gap-6">
                            {filterListPackagePurchased.map(
                                (
                                    packageData: IDataChildrenBERegisterPackage
                                ) => {
                                    return (
                                        <CardPackagePurchased
                                            packageDetail={packageData}
                                            key={packageData.id}
                                        ></CardPackagePurchased>
                                    );
                                }
                            )}
                        </div>
                    ) : (
                        <div className="flex justify-center">
                            You need to click{" "}
                            <span className="font-extrabold px-2">
                                {" "}
                                view all{" "}
                            </span>{" "}
                            to display package information or you don't have any
                            package.
                        </div>
                    )}
                    {listPackagePurchased.length != 0 && (
                        <div
                            className={`flex flex-col sm:flex-row justify-between items-center mt-6 text-sm text-gray-500 gap-2`}
                        >
                            <p>
                                Showing {currentPage + 1} to{" "}
                                {pagination.totalPages} of{" "}
                                {pagination.totalItems} entries
                            </p>
                            <Pagination
                                totalPage={pagination.totalPages}
                                currentPage={currentPage + 1}
                                pageSize={pagination.pageSize}
                                onPageClick={(page) => {
                                    handleChangePage(page);
                                }}
                            ></Pagination>
                        </div>
                    )}
                </div>
            </div>
            {showModalPayment && (
                <PackagePaymentSummary
                    onCancelPayment={handleCancelModelPayment}
                    paymentInfo={paymentInfo}
                    discount={selectedDiscount ? selectedDiscount.discountValue : 0}
                    customerPackageInfo={customerPackageInfo}
                />
            )}
        </div>
    );
};

export default ServicePlansPage;
