import Pagination from "@/common/Pagination";
import ToolBar from "@/common/ToolBar";
import type { AppDispatch } from "@/store/store";
import { useEffect, useState } from "react";
import { useDispatch, useSelector } from "react-redux";
import { useParams } from "react-router";
import {
    initializeAccessLog,
    selectDataAccessLogByPersonId,
    selectLoading,
    selectPagination,
} from "../LogManagement/LogManagement.slice";
import { handleGetAllAccessControlByPersonThunk } from "../LogManagement/LogManagement.thunk";
import TableAccessLog from "./TableAccessLog";

const AccessLogDetail = () => {
    const logs = useSelector(selectDataAccessLogByPersonId);
    const loading = useSelector(selectLoading);
    const param = useParams();
    const { id: personId } = param;
    const dispatch = useDispatch<AppDispatch>();
    const pagetions = useSelector(selectPagination);
    const [currentPage, setCurrentPage] = useState<number>(1);

    const handleChangePage = (page: number) => {
        setCurrentPage(page);
        dispatch(
            handleGetAllAccessControlByPersonThunk({
                personId: personId!,
                page: --page,
                size: 5,
            })
        );
    };

    // useEffect(() => {
    //     dispatch(
    //         handleGetAllAccessControlByPersonThunk({
    //             personId: personId!,
    //             page: 0,
    //             size: 5,
    //         })
    //     );
    // }, [currentPage]);

    useEffect(() => {
        return () => {
            dispatch(initializeAccessLog());
        };
    }, []);
    return (
        <div className="bg-white rounded-xl shadow p-4 md:p-6 overflow-x-auto mt-5">
            <ToolBar
                title={`Check log history`}
                isAddData={false}
                isViewAll={true}
                isImportData={false}
                isSearch={false}
                textButtonGetAllData="View All"
                handleGetAllDataUser={() => handleChangePage(1)}
            ></ToolBar>
            <TableAccessLog loading={loading} dataLog={logs}></TableAccessLog>
            {logs.length != 0 && (
                <div
                    className={`flex flex-col sm:flex-row justify-between items-center mt-6 text-sm text-gray-500 gap-2`}
                >
                    <p>
                        Showing {pagetions.page} to {pagetions.totalPages} of{" "}
                        {pagetions.totalItems} entries
                    </p>
                    <Pagination
                        totalPage={pagetions.totalPages}
                        currentPage={currentPage}
                        pageSize={pagetions.pageSize}
                        onPageClick={handleChangePage}
                    ></Pagination>
                </div>
            )}
        </div>
    );
};

export default AccessLogDetail;
