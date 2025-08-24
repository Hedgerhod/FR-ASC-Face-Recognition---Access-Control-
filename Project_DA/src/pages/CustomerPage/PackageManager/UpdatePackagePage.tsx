import { useCallback, useEffect, useRef, useState } from "react";
import { Zap } from "lucide-react";
import { IoMdArrowRoundBack } from "react-icons/io";
import { useNavigate, useParams } from "react-router";
import { useDispatch, useSelector } from "react-redux";
import type { AppDispatch } from "@/store/store";
import {
    handleGetPackageServiceByCustomerPackageIdThunk,
    handleUpdatePackageThunk,
} from "./PackageManager.thunk";
import { selectPackageService } from "./PackageManager.slice";
import { fetchAllPackageThunk } from "../ProductService/ServicePlans.thunk";
import Loading from "@/common/Loading";
import { selectListPackage } from "../ProductService/ServicePlans.slice";
import CardByPackageService from "@/common/CardByPackageService";
import BannerInfoPackageService from "./ModelDeactivateCommon/BannerInfoPackageService";
import ModelUpdateServicePackage from "./ModelUpdateService/ModelUpdateServicePackage";

const UpdatePackagePage = () => {
    const dispatch = useDispatch<AppDispatch>();
    const navigate = useNavigate();
    const param = useParams();
    const data = useSelector(selectPackageService);
    const listPackage = useSelector(selectListPackage);
    const isPremium: boolean = data.packageName.includes("Premium");
    const { customerPackageId } = param;

    const packageListRef = useRef<HTMLDivElement | null>(null);

    const [isLoading, setIsLoading] = useState<boolean>(false);
    const [showModelUpdate, setShowModelUpdate] = useState<boolean>(false);

    const handleCallApi = useCallback(async () => {
        setIsLoading(true);
        await Promise.all([
            dispatch(
                handleGetPackageServiceByCustomerPackageIdThunk(
                    customerPackageId!
                )
            ),
            dispatch(fetchAllPackageThunk({ page: 0, size: 10 })),
        ]);
        setIsLoading(false);
    }, [dispatch, customerPackageId]);

    useEffect(() => {
        handleCallApi();
        const timeoutId = setTimeout(() => {
            packageListRef.current?.scrollIntoView({ behavior: "smooth" });
        }, 1000);
        return () => {
            clearTimeout(timeoutId);
        };
    }, [handleCallApi]);

    const handleUpdatePackage = async (
        packageTypeId: number,
        packageName: string,
        subPackageId: number,
        subPackageName: string
    ) => {
        await dispatch(
            handleUpdatePackageThunk({
                customerPackageId: +customerPackageId!,
                newPackageId: subPackageId,
            })
        );

        setShowModelUpdate(true);
    };

    const handleCancelUpdatePackage = async () => {
        setShowModelUpdate(false);
    };

    return (
        <div className="flex-1 overflow-auto ml-5 max-[1600px]:p-3 font-[roboto] min-[1600px]:px-28">
            {isLoading && <Loading></Loading>}
            <div className="container">
                <button
                    className="hover:cursor-pointer mt-3 flex items-center gap-2 text-sm font-medium text-gray-600 hover:text-indigo-600 transition mb-6 group"
                    onClick={() => navigate(-1)}
                >
                    <IoMdArrowRoundBack className="w-5 h-5 transition-transform group-hover:-translate-x-1" />
                    <span>Back</span>
                </button>
            </div>
            <div className="mb-8">
                <h1 className="text-3xl font-bold text-gray-900 mb-2">
                    Upgrade Your Service Package
                </h1>
                <p className="text-gray-600">
                    Choose a plan that fits your growing business needs
                </p>
            </div>

            <BannerInfoPackageService
                data={data}
                isPremium={isPremium}
            ></BannerInfoPackageService>

            <div className="mb-8">
                <h2 className="text-2xl font-semibold text-gray-800 mb-6 flex items-center gap-2">
                    <Zap className="text-yellow-500" size={24} />
                    Available Upgrade Options
                </h2>
                <div className="flex-1">
                    <div
                        className="grid  min-[600px]:grid-cols-2 min-[800px]:grid-cols-3 max-[700px]:grid-cols-1 gap-6"
                        ref={packageListRef}
                    >
                        {listPackage.map((plan, idx) => (
                            <div key={idx}>
                                {plan.packageName === "Active" && (
                                    <div className="absolute top-0 right-0 bg-green-600 text-white text-xs font-bold px-3 py-1 rounded-bl-lg">
                                        Available
                                    </div>
                                )}
                                <CardByPackageService
                                    plan={plan}
                                    key={plan.packageTypeId}
                                    userDefault={data.maxUsers}
                                    onClickBuyPackage={handleUpdatePackage}
                                    checkUpdate={{
                                        isUpdate: true,
                                        packageNameRegister: data.packageName,
                                    }}
                                ></CardByPackageService>
                            </div>
                        ))}
                    </div>
                </div>
            </div>
            {showModelUpdate && (
                <ModelUpdateServicePackage
                    onCancel={handleCancelUpdatePackage}
                    dataDetail={data}
                ></ModelUpdateServicePackage>
            )}
        </div>
    );
};

export default UpdatePackagePage;
