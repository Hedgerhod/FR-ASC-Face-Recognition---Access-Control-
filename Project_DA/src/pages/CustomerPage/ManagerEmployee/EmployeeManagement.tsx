import { useEffect, useState } from "react";
import { useSelector, useDispatch } from "react-redux";
import {
    initializeEmployeeManagement,
    selectEmployees,
    selectLoading,
    selectPagination,
    setImportJobId,
} from "./EmployeeManagement.slice";
import {
    fetchAllEmployees,
    handleFilterEmployeeByFullName,
} from "./EmployeeManagement.thunk";
import type { AppDispatch } from "@/store/store";
import EmployeeTable from "@/components/customer/EmployeeTable";
import Pagination from "@/common/Pagination";
import ToolBar from "@/common/ToolBar";
import ModelAddEditEmployee from "./ModelAddEditEmployee";
import type { IModelValidateDetailEmployee } from "@/types/employee.type";
import { DPagination } from "@/data/common.data";
import { fetchAllControlPointByCustomerPackageThunk } from "../ControlPoint/ControlPoint.thunk";
import { useNavigate, useParams } from "react-router";
import { IoMdArrowRoundBack } from "react-icons/io";
import ModeImportEmployee from "./ModeImportEmployee";
import PackageInfoBanner from "@/components/customer/PackageInfoBanner";
import { usePackageInfo } from "@/hooks/usePackageInfo";
const EmployeeManagement = () => {
    const dispatch = useDispatch<AppDispatch>();
    const [isOpenModal, setIsOpenModal] = useState<boolean>(false);
    const [isOpenModalImport, setIsOpenModelImport] = useState<boolean>(false);
    const [isUpdateModel, setIsUpdateModel] = useState<boolean>(false);
    const [selectEmployee, setSelectEmployee] = useState<
        IModelValidateDetailEmployee | undefined
    >(undefined);
    const param = useParams();
    const { customerPackageId } = param;
    const navigate = useNavigate();

    // Sử dụng hook để lấy thông tin package
    usePackageInfo();

    const [currentPage, setCurrentPage] = useState(1);
    const pageSize = 5;
    const [hasInitialLoad, setHasInitialLoad] = useState(false);

    const employees = useSelector(selectEmployees);
    const isLoading = useSelector(selectLoading);
    const pagination = useSelector(selectPagination);

    const handleAddEmployees = () => {
        dispatch(
            fetchAllControlPointByCustomerPackageThunk(+customerPackageId!)
        );
        setIsOpenModal(true);
    };

    const handleEditEmployees = (
        detailEmployee: IModelValidateDetailEmployee
    ) => {
        dispatch(
            fetchAllControlPointByCustomerPackageThunk(+customerPackageId!)
        );
        setSelectEmployee(detailEmployee);
        setIsOpenModal(true);
        setIsUpdateModel(true);
    };

    const handleCloseModel = () => {
        setIsOpenModal(false);
        setIsUpdateModel(false);
        setSelectEmployee(undefined);
    };

    const handleGetAllData = () => {
        dispatch(
            fetchAllEmployees({
                page: currentPage,
                size: pageSize,
                customerPackageId: customerPackageId!,
            })
        );
    };

    const handleChangePage = (page: number) => {
        setCurrentPage(page);
        dispatch(
            fetchAllEmployees({
                page: page,
                size: pageSize,
                customerPackageId: customerPackageId!,
            })
        );
    };

    const handleFilterEmployee = (valueFilter: string) => {
        dispatch(
            handleFilterEmployeeByFullName({
                fullName: valueFilter,
                page: DPagination.page! - 1,
                size: DPagination.size,
                customerPackageId: customerPackageId!,
            })
        );
    };
    const handleImportEmployee = () => {
        setIsOpenModelImport(true);
    };
    const handleImportSuccess = (jobId: string) => {
        setIsOpenModelImport(false);
        dispatch(setImportJobId(jobId));
    };
    const handleCloseImportEmployee = () => {
        setIsOpenModelImport(false);
    };
    useEffect(() => {
        return () => {
            dispatch(initializeEmployeeManagement());
        };
    }, [dispatch]);
    useEffect(() => {
        // Only load data when currentPage changes after initial mount
        if (hasInitialLoad) {
            dispatch(
                fetchAllEmployees({
                    page: currentPage,
                    size: pageSize,
                    customerPackageId: customerPackageId!,
                })
            );
        } else {
            setHasInitialLoad(true);
        }
    }, [currentPage]);
    return (
        <main className="flex-1 overflow-auto ml-5 max-[1600px]:p-3 font-[roboto] min-[1600px]:px-28">
            <div className="container">
                <button
                    onClick={() => navigate("/customer/service")}
                    className="hover:cursor-pointer mt-3 flex items-center gap-2 text-sm font-medium text-gray-600 hover:text-indigo-600 transition mb-6 group"
                >
                    <IoMdArrowRoundBack className="w-5 h-5 transition-transform group-hover:-translate-x-1" />
                    <span>Back</span>
                </button>
                <PackageInfoBanner />
                <div className="bg-white rounded-xl shadow p-4 md:p-6 overflow-x-auto">
                    <ToolBar
                        title="Employees"
                        textButtonAdd="Add Employee"
                        isAddData={true}
                        isViewAll={true}
                        isImportData={true}
                        textButtonGetAllData="View All"
                        handleSearch={(valueSearch) =>
                            handleFilterEmployee(valueSearch)
                        }
                        handleGetAllDataUser={handleGetAllData}
                        handleAdd={handleAddEmployees}
                        handleImportData={handleImportEmployee}
                    ></ToolBar>

                    <div className="overflow-x-auto">
                        <EmployeeTable
                            employees={employees}
                            loading={isLoading}
                            onOpenEditRegisterPerson={handleEditEmployees}
                        ></EmployeeTable>
                    </div>
                    {employees.length != 0 && (
                        <div
                            className={`flex flex-col sm:flex-row justify-between items-center mt-6 text-sm text-gray-500 gap-2`}
                        >
                            <p>
                                Showing {currentPage} to {pagination.totalPages}{" "}
                                of {pagination.totalItems} entries
                            </p>
                            <Pagination
                                totalPage={pagination.totalPages}
                                currentPage={currentPage}
                                pageSize={pagination.pageSize}
                                onPageClick={(page) => {
                                    handleChangePage(page);
                                }}
                            ></Pagination>
                        </div>
                    )}
                </div>
                {isOpenModal && (
                    <ModelAddEditEmployee
                        employee={selectEmployee}
                        customerPackageId={customerPackageId!}
                        isUpdateEmployee={isUpdateModel}
                        onClose={handleCloseModel}
                    ></ModelAddEditEmployee>
                )}
                <ModeImportEmployee
                    isOpen={isOpenModalImport}
                    customerPackageId={customerPackageId!}
                    onClose={handleCloseImportEmployee}
                    onImportSuccess={handleImportSuccess}
                ></ModeImportEmployee>
            </div>
        </main>
    );
};

export default EmployeeManagement;
