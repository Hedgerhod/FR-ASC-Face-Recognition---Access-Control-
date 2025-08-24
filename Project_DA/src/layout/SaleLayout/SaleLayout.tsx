import React, { useState } from "react";
import { Outlet } from "react-router-dom";
import NavBar from "@/components/customer/NavBar";
import { ToastContainer } from "react-toastify";
import Header from "@/common/Header";

const SaleLayout: React.FC = () => {
  const [isCollapsed, setIsCollapsed] = useState(true);
  const navBarWidth = isCollapsed ? "w-16" : "w-[250px]";
  const marginLeft = isCollapsed ? "ml-16" : "ml-[250px]";

  return (
    <>
      <div
        className={`fixed top-0 left-0 h-screen z-[999] transition-all duration-300 ${navBarWidth}`}
      >
        <NavBar
          role="sale"
          isCollapsed={isCollapsed}
          setIsCollapsed={setIsCollapsed}
        />
      </div>
      <div
        className={`min-h-screen flex flex-col transition-all duration-300 ${marginLeft}`}
      >
        <Header />
        <main className="flex-1 bg-[#F5F6FA] font-[roboto]">
          <ToastContainer
            position="top-right"
            style={{ top: "80px" }}
            autoClose={5000}
            hideProgressBar={false}
            newestOnTop
            closeOnClick
            pauseOnFocusLoss
            draggable
            pauseOnHover
            theme="light"
          />
          <div className="font-[roboto] bg-[#F5F6FA] min-h-0 h-full">
            <Outlet />
          </div>
        </main>
      </div>
    </>
  );
};

export default SaleLayout;
