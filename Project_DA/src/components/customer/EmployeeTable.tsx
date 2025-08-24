import { default_avt } from "@/assets/images";
import LoadingData from "@/common/LoadingData";
import ModelConfirm from "@/common/ModelConfirm";
import { initializeEmployeeManagement } from "@/pages/CustomerPage/ManagerEmployee/EmployeeManagement.slice";
import { changeStatusRegisteredPerson } from "@/pages/CustomerPage/ManagerEmployee/EmployeeManagement.thunk";
import type { AppDispatch } from "@/store/store";
import type {
    IControlPoint,
    IEmployeeDetail,
    IModelValidateDetailEmployee,
} from "@/types/employee.type";
import { EModelConfirmStatus } from "@/types/modelConfirm.type";
import { formatDate, getBadgeColorClass } from "@/utils/utils";
import { useState } from "react";
import { LiaBanSolid } from "react-icons/lia";
import { MdEditSquare } from "react-icons/md";
import { useDispatch } from "react-redux";
import { useNavigate } from "react-router";
import { toast } from "react-toastify";

interface IEmployeeTable {
    employees: IEmployeeDetail[];
    loading: boolean;
    onOpenEditRegisterPerson: (
        detailEmployee: IModelValidateDetailEmployee
    ) => void;
}
export interface IEmployeeToChangeStatus {
    id: number;
    isActive: boolean;
}

const EmployeeTable = ({
    employees,
    loading,
    onOpenEditRegisterPerson,
}: IEmployeeTable) => {
    const navigate = useNavigate();
    const dispatch = useDispatch<AppDispatch>();
    const [isOpenModelConfirmBanAccount, setIsOpenModelConfirmBanAccount] =
        useState<boolean>(false);
    const [personRegisterChangeStatus, setPersonRegisterChangeStatus] =
        useState<IEmployeeToChangeStatus>();

    const onRowClick = (employeeId: number): void => {
        navigate(`detail/${employeeId}`);
    };

    const handleClose = (): void => {
        setIsOpenModelConfirmBanAccount(false);
    };

    const handleOpenModel = (idUser: number, isStatusUser: boolean): void => {
        setIsOpenModelConfirmBanAccount(true);
        setPersonRegisterChangeStatus({ id: idUser, isActive: isStatusUser });
    };
    const handleChangeStatus = async (infoStatus: IEmployeeToChangeStatus) => {
        const resultAction = await dispatch(
            changeStatusRegisteredPerson(infoStatus)
        );
        if (changeStatusRegisteredPerson.fulfilled.match(resultAction)) {
            resultAction.payload.match({
                ok: async (data) => {
                    handleClose();
                    dispatch(initializeEmployeeManagement());
                    toast.success(data.message);
                },
                err: async (error) => {
                    handleClose();
                    toast.error(error.generic?.[0] ?? "Some Error");
                },
            });
        }
    };

    const handleEditInTable = (emp: IEmployeeDetail) => {
        const controlPointRule = emp.controlPoints?.map((controlPoint) => {
            return {
                controlPointId: controlPoint.id,
                controlPointName: controlPoint.name,
                ruleIds: [],
            };
        });
        onOpenEditRegisterPerson({
            fullName: emp.fullName,
            identifierCode: emp.identifierCode,
            isActive: emp.isActive,
            phone: emp.phone,
            role: emp.role,
            faceImageUrl: emp.faceImageUrl,
            idPerson: emp.id,
            controlPointIds: controlPointRule,
        });
    };
    return (
        <>
            <table className="text-sm text-left text-gray-700 w-full">
                <thead className="bg-gray-100 text-gray-500 uppercase text-xs">
                    <tr>
                        <th className="px-6 py-3">STT</th>
                        <th className="px-6 py-3">Identity</th>
                        <th className="px-6 py-3">Image</th>
                        <th className="px-6 py-3">FullName</th>
                        <th className="px-6 py-3">Role</th>
                        <th className="px-6 py-3">Zone</th>
                        <th className="px-6 py-3">Register Date</th>
                        <th className="px-6 py-3">Status</th>
                        <th className="px-6 py-3">Action</th>
                    </tr>
                </thead>
                <tbody className="divide-y divide-gray-200 w-full">
                    {loading ? (
                        <tr>
                            <td colSpan={8} className="text-center py-6">
                                <LoadingData titleLoading="Loading employees..."></LoadingData>
                            </td>
                        </tr>
                    ) : employees.length == 0 ? (
                        <tr>
                            <td
                                colSpan={8}
                                className="text-center py-6 text-gray-400 italic"
                            >
                                <span>
                                    No Employee added yet or Click{" "}
                                    <b>View All</b> to get a list of Employees
                                </span>
                            </td>
                        </tr>
                    ) : (
                        employees.map((emp, idx) => (
                            <tr
                                key={idx}
                                onClick={() => onRowClick(emp.id)}
                                style={!emp.isActive ? { opacity: 0.6 } : {}}
                                className="hover:bg-gray-50 transition-colors duration-200 hover:cursor-pointer even:bg-gray-50/50"
                            >
                                <td className="px-6 py-4 font-medium text-gray-900 whitespace-nowrap">
                                    {idx + 1}
                                </td>
                                <td className="px-6 py-4 font-medium text-gray-900 whitespace-nowrap">
                                    {emp.identifierCode}
                                </td>

                                <td className="px-6 py-4">
                                    <div className="flex items-center">
                                        <div className="flex-shrink-0 h-20 w-20 max-[1600px]:h-16 max-[1600px]:w-16 rounded-full overflow-hidden border-2 border-gray-200 hover:border-indigo-300 transition-all duration-200">
                                            <img
                                                src={
                                                    emp.faceImageUrl ||
                                                    default_avt
                                                }
                                                alt={
                                                    emp.fullName ||
                                                    "Employee avatar"
                                                }
                                                className="w-full h-full object-cover"
                                            />
                                        </div>
                                    </div>
                                </td>

                                <td className="px-6 py-4 text-gray-700 font-medium">
                                    {emp.fullName}
                                </td>

                                <td className="px-6 py-4">
                                    <span className="text-xs font-semibold px-3 py-1 rounded-full bg-blue-100 text-blue-800 hover:bg-blue-200 transition-colors duration-200">
                                        {emp.role || "N/A"}
                                    </span>
                                </td>

                                <td className="px-6 py-4">
                                    <div className="flex flex-wrap max-w-[200px] gap-2 gap-y-2">
                                        {emp.controlPoints &&
                                        emp.controlPoints.length != 0 ? (
                                            emp.controlPoints?.map(
                                                (
                                                    zone: IControlPoint,
                                                    index: number
                                                ) => {
                                                    return (
                                                        <span
                                                            key={zone.id}
                                                            className={`text-xs font-semibold px-3 py-1 rounded-full ${getBadgeColorClass(
                                                                index
                                                            )} transition-colors duration-200 truncate max-w-full inline-block `}
                                                            title={zone.name}
                                                        >
                                                            {zone.name ||
                                                                "Not assigned"}
                                                        </span>
                                                    );
                                                }
                                            )
                                        ) : (
                                            <span>Not assigned</span>
                                        )}
                                    </div>
                                </td>

                                <td className="px-6 py-4 text-gray-500 whitespace-nowrap">
                                    {formatDate(emp.registerDate)}
                                </td>

                                <td className="px-6 py-4">
                                    <span
                                        className={`text-xs font-semibold px-3 py-1 rounded-full ${
                                            emp.isActive
                                                ? "bg-green-100 text-green-800 hover:bg-green-200"
                                                : "bg-red-100 text-red-800 hover:bg-red-200"
                                        } transition-colors duration-200`}
                                    >
                                        {emp.isActive ? "Active" : "Inactive"}
                                    </span>
                                </td>

                                <td className="px-6 py-4 whitespace-nowrap">
                                    <div className="flex gap-4 items-center">
                                        <button
                                            className="hover:cursor-pointer text-indigo-600 hover:text-indigo-900 transition-colors duration-200 p-1 rounded-md hover:bg-indigo-50"
                                            title="Edit"
                                            onClick={(e) => {
                                                e.stopPropagation();
                                                handleEditInTable(emp);
                                            }}
                                        >
                                            <MdEditSquare className="h-5 w-5" />
                                        </button>

                                        <button
                                            className="hover:cursor-pointer text-red-600 hover:text-red-900 transition-colors duration-200 p-1 rounded-md hover:bg-red-50"
                                            title="Ban"
                                            onClick={(e) => {
                                                e.stopPropagation();
                                                handleOpenModel(
                                                    emp.id,
                                                    emp.isActive
                                                );
                                            }}
                                        >
                                            <LiaBanSolid className="h-5 w-5" />
                                        </button>
                                    </div>
                                </td>
                            </tr>
                        ))
                    )}
                </tbody>
            </table>
            {isOpenModelConfirmBanAccount && (
                <ModelConfirm
                    title="Confirm change status"
                    detail={`Are you sure you want to ${
                        personRegisterChangeStatus?.isActive ? "lock" : "open"
                    } the employee?`}
                    status={EModelConfirmStatus.INFORMATION}
                    handleAccessConfirmModel={() =>
                        handleChangeStatus(personRegisterChangeStatus!)
                    }
                    handleCloseConfirmModel={handleClose}
                ></ModelConfirm>
            )}
        </>
    );
};
export default EmployeeTable;
