import { useDispatch, useSelector } from "react-redux";
import { selectEmployeeDetail } from "./EmployeeDetail.slice";
import type { IInputElement } from "@/types/common.type";
import { formatDateValueDDMMYYYY } from "@/utils/utils";
import InfoRow from "@/components/customer/InfoRow";
import type { IUserProfileDTO } from "@/types/employee.type";
import { useParams } from "react-router";
import type { AppDispatch } from "@/store/store";
import { useEffect, useState } from "react";
import { toast } from "react-toastify";
import { handleGetAllAccessControlByPersonThunk } from "../LogManagement/LogManagement.thunk";
import LoadingData from "@/common/LoadingData";
import RecentAccessLogs from "./RecentAccessLogs";
import { handleGetGuardInfo } from "@/service/customer/employee.service";
import type { IGetDataBe } from "@/types/common.type";
import { initializeAccessLog } from "../LogManagement/LogManagement.slice";

const EmployeeInfo = () => {
    const parma = useParams();
    const { id: personId } = parma;

    const dispatch = useDispatch<AppDispatch>();
    const employeeDetail = useSelector(selectEmployeeDetail);
    const [isLoading, setIsLoading] = useState<boolean>(false);
    const [guardEmail, setGuardEmail] = useState<string>("");
    const [guardUsername, setGuardUsername] = useState<string>("");
    const [loadingGuardInfo, setLoadingGuardInfo] = useState<boolean>(false);

    // Function to fetch guard info for SECURITY_GUARD
    const fetchGuardInfo = async () => {
        if (employeeDetail.role !== "SECURITY_GUARD" || !personId) return;

        setLoadingGuardInfo(true);
        try {
            const result = await handleGetGuardInfo(+personId);
            result.match({
                ok: (data: IGetDataBe<IUserProfileDTO>) => {
                    if (data.success && data.data) {
                        if (data.data.email) {
                            setGuardEmail(data.data.email);
                        }
                        if (data.data.username) {
                            setGuardUsername(data.data.username);
                        }
                    }
                    // Không show toast khi không có data - sẽ hiển thị "No ... available"
                },
                err: (error) => {
                    console.error("Failed to fetch guard info:", error);
                    // Không show toast error - chỉ log để debug
                },
            });
        } catch (error) {
            console.error("Error fetching guard info:", error);
            // Không show toast error - chỉ log để debug
        } finally {
            setLoadingGuardInfo(false);
        }
    };

    const handleFetchData = async () => {
        setIsLoading(true);

        try {
            await Promise.all([
                dispatch(
                    handleGetAllAccessControlByPersonThunk({
                        personId: personId!,
                        page: 0,
                        size: 5,
                    })
                ),
            ]);
        } catch (error) {
            toast.error(`Error fetching data log management:${error}`);
        } finally {
            setIsLoading(false);
        }
    };

    useEffect(() => {
        handleFetchData();
        return () => {
            dispatch(initializeAccessLog());
        };
    }, []);

    useEffect(() => {
        if (employeeDetail.role === "SECURITY_GUARD") {
            fetchGuardInfo();
        }
    }, [employeeDetail.role, personId]);

    const dataInfoEmployee: IInputElement[] = [
        {
            label: "Employee ID",
            value: employeeDetail.identifierCode,
            unEdit: true,
            type: "text",
        },
        {
            label: "Phone",
            value: employeeDetail.phone,
            unEdit: true,
            type: "text",
        },
        {
            label: "FullName",
            value: employeeDetail.fullName,
            unEdit: true,
            type: "text",
        },
        {
            label: "Position",
            value: employeeDetail.role,
            unEdit: true,
            type: "text",
        },
        ...(employeeDetail.role === "SECURITY_GUARD"
            ? [
                  {
                      label: "Username",
                      value: loadingGuardInfo
                          ? "Loading..."
                          : guardUsername || "No username available",
                      unEdit: false,
                      type: "text",
                  },
                  {
                      label: "Email",
                      value: loadingGuardInfo
                          ? "Loading..."
                          : guardEmail || "No email available",
                      unEdit: false,
                      type: "email",
                  },
              ]
            : []),
        {
            label: "Employment Start",
            value: formatDateValueDDMMYYYY(String(employeeDetail.registerDate)),
            unEdit: true,
            type: "Date",
        },
        {
            label: "Status",
            value: employeeDetail.isActive ? "Active" : "Inactive",
            unEdit: false,
            type: "text",
            classNameElement: employeeDetail.isActive
                ? "px-2 py-1 rounded-2xl ring-1 text-xs bg-green-100 text-green-800  ring-green-300 max-w-12"
                : "px-2 py-1 rounded-2xl ring-1 text-xs bg-red-100 text-red-800 ring-red-300  max-w-14",
        },
    ];

    return (
        <div className="mt-10">
            {isLoading ? (
                <LoadingData titleLoading="Loading Info ..."></LoadingData>
            ) : (
                <>
                    <div className="bg-white ring-1 ring-gray-200 rounded-xl mt-10 p-6 shadow-sm">
                        <h3 className="text-lg font-semibold mb-4 text-gray-800">
                            Employee Information
                        </h3>
                        <div className="grid grid-cols-1 md:grid-cols-2 gap-4 text-sm text-gray-700">
                            {dataInfoEmployee.map((item) => {
                                return (
                                    <InfoRow
                                        key={item.label}
                                        label={item.label}
                                        type={item.type}
                                        value={item.value}
                                        unEdit={item.unEdit}
                                        classNameElement={item.classNameElement}
                                    />
                                );
                            })}
                        </div>
                    </div>
                    <div className="mt-10">
                        <RecentAccessLogs></RecentAccessLogs>
                    </div>
                </>
            )}
        </div>
    );
};

export default EmployeeInfo;
