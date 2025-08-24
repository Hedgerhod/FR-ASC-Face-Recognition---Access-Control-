import React, { useState } from "react";
import { Outlet } from "react-router-dom";
import NavBar from "@/components/customer/NavBar";
import { ToastContainer } from "react-toastify";
import Header from "@/common/Header";

// You can create a specific Sidebar for Admin later
// import AdminSidebar from './AdminSidebar';

const AdminLayout: React.FC = () => {
    const [isCollapsed, setIsCollapsed] = useState<boolean>(true);
    const navBarWidth = isCollapsed ? "w-16" : "w-[250px]";
    const marginLeft = isCollapsed ? "ml-16" : "ml-[250px]";
    return (
        <>
            <div
                className={`fixed top-0 left-0 h-screen z-[999] transition-all duration-300 ${navBarWidth}`}
            >
                <NavBar
                    role="admin"
                    isCollapsed={isCollapsed}
                    setIsCollapsed={setIsCollapsed}
                />
            </div>
            <div
                className={`min-h-screen flex flex-col transition-all duration-300 ${marginLeft}`}
            >
                <div className="fixed top-0 left-0 right-0 z-2">
                    <Header showNavBar={true} />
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
                    <Outlet />
                </main>
            </div>
        </>
    );
};

export default AdminLayout;
