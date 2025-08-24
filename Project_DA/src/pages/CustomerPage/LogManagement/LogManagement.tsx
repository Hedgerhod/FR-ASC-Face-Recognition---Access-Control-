import { useEffect, useState } from "react";
import { useDispatch, useSelector } from "react-redux";
import type { AppDispatch } from "@/store/store";
import {
    fetchAllAccessLogByCustomerPackageIdThunk,
    fetchAllStatisticsLogThunk,
    filterFetchAllAccessLogThunk,
} from "./LogManagement.thunk";
import {
    selectDataAccessLog,
    selectStaticAccessLog,
} from "./LogManagement.slice";
import { IoMdArrowRoundBack } from "react-icons/io";
import HeaderLogManagement from "@/components/customer/HeaderLogManagement";
import FilterLogManagement from "@/components/customer/FilterLogManagement";
import { AnimatePresence } from "framer-motion";
import LoadingData from "@/common/LoadingData";
import { useNavigate, useParams } from "react-router";
import SubHeaderTable from "@/common/SubHeaderTable";
import {
    EStaticAccessLog,
    infoCardAccessLog,
    type IInfoCardAccessLog,
} from "@/data/accessControl.data";
import InfoCheckLogDetailPerson from "@/components/customer/InfoCheckLogDetailPerson";
import { toast } from "react-toastify";
import type { IFilterDataAccessLog } from "@/types/accessControl.type";
import PackageInfoBanner from "@/components/customer/PackageInfoBanner";
import { usePackageInfo } from "@/hooks/usePackageInfo";
import { exportAccessLogsService } from "@/service/customer/accessControl.service";

const LogManagement = () => {
    const dispatch = useDispatch<AppDispatch>();
    const accessLog = useSelector(selectDataAccessLog);

    const [elementsFilter, setElementsFilter] =
        useState<Partial<IFilterDataAccessLog>>();
    const [showFilter, setShowFilter] = useState<boolean>(true);
    const param = useParams();
    const { customerPackageId } = param;
    const navigate = useNavigate();
    const [isLoading, setIsLoading] = useState<boolean>(false);

    usePackageInfo();

    const handleTogFilter = () => {
        setShowFilter((prev) => !prev);
    };
    const staticAccessLog = useSelector(selectStaticAccessLog);

    const fetchAllDataLogManagement = async (): Promise<void> => {
        setElementsFilter({});
        setIsLoading(true);
        try {
            await Promise.all([
                dispatch(
                    fetchAllAccessLogByCustomerPackageIdThunk(
                        +customerPackageId!
                    )
                ),
                dispatch(fetchAllStatisticsLogThunk(customerPackageId!)),
            ]);
        } catch (error) {
            toast.error(`Error fetching data log management:${error}`);
        } finally {
            setIsLoading(false);
        }
    };

    const logDataByLabel: Record<string, number> = Object.entries(
        staticAccessLog
    ).reduce((acc, [key, value]) => {
        const label = EStaticAccessLog[key as keyof typeof EStaticAccessLog];
        acc[label] = value;
        return acc;
    }, {} as Record<string, number>);

    const handleGetDataFilter = async () => {
        setIsLoading(true);
        const finalFilter: Partial<IFilterDataAccessLog> = {
            ...elementsFilter,
            customerPackageId: +customerPackageId!,
        };

        await dispatch(filterFetchAllAccessLogThunk(finalFilter!));
        setIsLoading(false);
    };
    const handleResetFilter = () => {
        setElementsFilter({});
    };
    useEffect(() => {
        fetchAllDataLogManagement();
    }, []);

    const handleExportAccessLogs = async (
        customerPackageId: number,
        filter: Partial<IFilterDataAccessLog>
    ) => {
        try {
            const result = await exportAccessLogsService(
                customerPackageId,
                filter
            );

            result.match({
                ok: (blob) => {
                    // Create download link
                    const url = window.URL.createObjectURL(blob);
                    const link = document.createElement("a");
                    link.href = url;
                    link.download = `access-logs-${
                        new Date().toISOString().split("T")[0]
                    }.xlsx`;
                    document.body.appendChild(link);
                    link.click();
                    document.body.removeChild(link);
                    window.URL.revokeObjectURL(url);

                    toast.success("Access logs exported successfully!");
                },
                err: (error) => {
                    toast.error(
                        error.generic?.[0] || "Failed to export access logs"
                    );
                },
            });
        } catch {
            toast.error("An error occurred while exporting");
        }
    };

    return (
        <div className="flex-1 ml-5 max-[1600px]:p-3 font-[roboto] min-[1600px]:px-28">
            <button
                onClick={() => navigate("/customer/service")}
                className="hover:cursor-pointer mt-3 flex items-center gap-2 text-sm font-medium text-gray-600 hover:text-indigo-600 transition mb-6 group"
            >
                <IoMdArrowRoundBack className="w-5 h-5 transition-transform group-hover:-translate-x-1" />
                <span>Back</span>
            </button>
            <PackageInfoBanner />
            <HeaderLogManagement
                onShowFilter={handleTogFilter}
                reloadData={fetchAllDataLogManagement}
            ></HeaderLogManagement>
            <main className="flex flex-col lg:flex-row ">
                <AnimatePresence>
                    {showFilter && (
                        <FilterLogManagement
                            elementFilter={elementsFilter!}
                            onChangeFilter={setElementsFilter}
                            handleFilter={handleGetDataFilter}
                            handleResetFilter={handleResetFilter}
                        />
                    )}
                </AnimatePresence>
                <div className="flex-1 flex flex-col overflow-hidden">
                    <SubHeaderTable
                        titleSubHeader="Access Logs"
                        classNameProps="bg-white border-b border-gray-100 p-4 flex items-center justify-between"
                        key="access"
                        elementFilter={elementsFilter!}
                        onChangeFilter={setElementsFilter}
                        handleFilter={handleGetDataFilter}
                        placeholderSearch="Search people..."
                        subTitle="Last updated: Just now"
                        customerPackageId={+customerPackageId!}
                        handleExport={handleExportAccessLogs}
                    ></SubHeaderTable>
                    {isLoading ? (
                        <LoadingData titleLoading="Loading Access Logs"></LoadingData>
                    ) : (
                        <>
                            <div className="bg-gray-50 px-6 py-4 grid grid-cols-1 md:grid-cols-3 gap-4">
                                {infoCardAccessLog.map(
                                    (item: IInfoCardAccessLog) => {
                                        return (
                                            <div
                                                className="bg-white rounded-xl p-4 shadow-xs border border-gray-100"
                                                key={item.label}
                                            >
                                                <div className="flex items-center justify-between">
                                                    <div>
                                                        <p className="text-sm text-gray-500">
                                                            {item.label}
                                                        </p>
                                                        <p className="text-2xl font-semibold text-gray-900 mt-1">
                                                            {
                                                                logDataByLabel[
                                                                    item.label
                                                                ]
                                                            }
                                                        </p>
                                                    </div>
                                                    {item.icon}
                                                </div>
                                            </div>
                                        );
                                    }
                                )}
                            </div>
                            <div className="flex-1 overflow-y-auto p-6 space-y-4 max-h-[500px]">
                                {accessLog.length > 0 ? (
                                    accessLog.map((log, index) => (
                                        <InfoCheckLogDetailPerson
                                            logInfo={log}
                                            key={index}
                                        ></InfoCheckLogDetailPerson>
                                    ))
                                ) : (
                                    <div className="bg-white rounded-xl shadow-xs border border-gray-100 overflow-hidden transition-all hover:shadow-sm hover:border-blue-100 p-5 text-gray-500 text-sm text-center">
                                        No Access Log exists
                                    </div>
                                )}
                            </div>
                        </>
                    )}
                </div>
            </main>
        </div>
    );
};

export default LogManagement;
