import Header from "@/common/Header";
import NavBar from "@/components/customer/NavBar";
import {
    selectImportJobId,
    setImportJobId,
} from "@/pages/CustomerPage/ManagerEmployee/EmployeeManagement.slice";
import ImportProgressToast from "@/pages/CustomerPage/ManagerEmployee/ImportProgressToast";
import { useState } from "react";
import { useDispatch, useSelector } from "react-redux";
import { Outlet, useLocation } from "react-router";
import { ToastContainer } from "react-toastify";

const CustomerLayout = () => {
    const [isCollapsed, setIsCollapsed] = useState(true);
    const location = useLocation();
    const navBarWidth = isCollapsed ? "w-16" : "w-[250px]";
    const marginLeft = isCollapsed ? "ml-16" : "ml-[250px]";

    const showNavbar = [
        "/controlPoint",
        "/control-point",
        "/employees",
        "/face-detection",
        "/logs",
        "/security-guard-logs",
        "serviceDetail",
        "/updateService",
        "deviceManagement",
        "/dashboard",
    ].some((path) => location.pathname.includes(path));

    const importJobId = useSelector(selectImportJobId);
    const dispatch = useDispatch();

    return (
        <>
            {showNavbar && (
                <div
                    className={`fixed top-0 left-0 h-screen z-[999] transition-all duration-300 ${navBarWidth}`}
                >
                    <NavBar
                        isCollapsed={isCollapsed}
                        setIsCollapsed={setIsCollapsed}
                    />
                </div>
            )}

            <div
                className={`min-h-screen flex flex-col transition-all duration-300 ${
                    showNavbar ? marginLeft : ""
                }`}
            >
                <div className="fixed top-0 left-0 right-0 z-2">
                    <Header showNavBar={showNavbar} />
                </div>
                <main className="flex-1 bg-[#F5F6FA] font-[roboto] pt-16">
                    <ToastContainer
                        position="top-right"
                        style={{ top: "80px" }}
                        autoClose={3000}
                        hideProgressBar={false}
                        newestOnTop={false}
                        closeOnClick
                        rtl={false}
                        pauseOnFocusLoss
                        draggable
                        pauseOnHover
                        theme="light"
                    />
                    {importJobId && (
                        <ImportProgressToast
                            jobId={importJobId}
                            onClose={() => dispatch(setImportJobId(null))}
                        />
                    )}
                    <Outlet />
                </main>
            </div>
        </>
    );
};

export default CustomerLayout;
