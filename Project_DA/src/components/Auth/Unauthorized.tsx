// components/Unauthorized.tsx
import React from "react";
import { useNavigate } from "react-router-dom";
import { FaLock, FaHome } from "react-icons/fa";

const Unauthorized: React.FC = () => {
  const navigate = useNavigate();

  const handleBack = () => {
    localStorage.clear();
    sessionStorage.clear();
    navigate("/login", { replace: true });
  };

  return (
    <div className="min-h-screen bg-gray-50 flex flex-col items-center justify-center p-4">
      <div className="max-w-md w-full text-center">
        <div className="mx-auto flex items-center justify-center h-20 w-20 rounded-full bg-red-100 mb-6">
          <FaLock className="h-10 w-10 text-red-600" />
        </div>

        <h1 className="text-3xl font-bold text-gray-900 mb-3">
          Access Restricted
        </h1>

        <p className="text-lg text-gray-600 mb-8">
          You don't have permission to access this page.
          <br />
          Please contact your administrator if you need assistance.
        </p>

        <button
          onClick={handleBack}
          className="inline-flex items-center justify-center px-6 py-3 text-base font-medium rounded-md text-white bg-indigo-600 hover:bg-indigo-700 transition-colors duration-200 shadow-sm"
        >
          <FaHome className="mr-2 -ml-1" />
          Back to Homepage
        </button>

        <div className="mt-8 text-sm text-gray-500">
          <p>
            Think this is an error?{" "}
            <a
              href="mailto:support@gmail.com"
              className="text-indigo-600 hover:text-indigo-500"
            >
              Contact support
            </a>
          </p>
        </div>
      </div>
    </div>
  );
};

export default Unauthorized;
