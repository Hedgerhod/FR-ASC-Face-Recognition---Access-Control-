import React from "react";
import Header from "@/common/Header";
import { Outlet } from "react-router";
import { ToastContainer } from "react-toastify";

const SecurityGuardLayout = () => {
  return (
    <div className="min-h-screen flex flex-col">
      <div className="fixed top-0 left-0 right-0 z-[998]">
        <Header showNavBar={false} />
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
  );
};

export default SecurityGuardLayout;
