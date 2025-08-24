import React, { useEffect, useRef, useState } from "react";
import NotificationBell from "./NotificationBell";
import logo from "@/assets/img/logo_project-removebg-preview.png";
import defaultAvatar from "@/assets/img/defaul_avtar.jpg";
import { useDispatch, useSelector } from "react-redux";
import { useNavigate } from "react-router-dom";
import type { AppDispatch } from "@/store/store";
import { initializeAuth, selectLoading } from "@/pages/Auth/Auth.slice";
import { persistor } from "@/store/store";
import { FaLifeRing, FaComments, FaHistory } from "react-icons/fa";
import { Settings } from "lucide-react";
import { handleLogoutThunk } from "@/pages/Auth/Auth.thunk";
import Loading from "./Loading";

interface IHeaderProps {
  showNavBar: boolean;
}
const Header: React.FC<IHeaderProps> = ({ showNavBar }) => {
  const loading = useSelector(selectLoading);
  const user = JSON.parse(localStorage.getItem("user") || "{}");
  const dispatch = useDispatch<AppDispatch>();
  const navigate = useNavigate();
  const [isMenuOpen, setIsMenuOpen] = useState<boolean>(false);
  const dropdownRef = useRef<HTMLDivElement | null>(null);

  useEffect(() => {
    const handleClickOutside = (event: MouseEvent) => {
      if (
        dropdownRef.current &&
        !dropdownRef.current.contains(event.target as Node)
      ) {
        setIsMenuOpen(false);
      }
    };
    document.addEventListener("mousedown", handleClickOutside);

    return () => {
      document.removeEventListener("mousedown", handleClickOutside);
    };
  }, []);
  // Determine user role from URL or user data
  const getUserRole = (): "customer" | "sale" | "admin" | "security-guard" => {
    const currentPath = window.location.pathname;
    // Check for exact security-guard path first (not customer/security-guards)
    if (currentPath.startsWith("/security-guard")) return "security-guard";
    if (currentPath.startsWith("/sale")) return "sale";
    if (currentPath.startsWith("/admin")) return "admin";
    if (currentPath.startsWith("/customer")) return "customer";
    return "customer";
  };

  const userRole = getUserRole();

  const handleLogoClick = (): void => {
    switch (userRole) {
      case "sale":
        navigate("/sale/packages-management");
        break;
      case "admin":
        navigate("/admin/user-management");
        break;
      case "security-guard":
        navigate("/security-guard/face-detection");
        break;
      case "customer":
      default:
        navigate("/customer/service");
        break;
    }
  };

  const handleSupportClick = (): void => {
    switch (userRole) {
      case "sale":
        navigate("/sale/support");
        break;
      case "admin":
        // Admin might not have support, so skip for now
        break;
      case "customer":
      default:
        navigate("/customer/support");
        break;
    }
  };

  // Only show support button for customer role (hide for sale, security guards and admin)
  const shouldShowSupportButton = userRole === "customer";

  const handleLogout = async (): Promise<void> => {
    // Clear localStorage first

    // await dispatch(handleLogoutThunk());
    localStorage.removeItem("accessToken");
    localStorage.removeItem("refreshToken");
    localStorage.removeItem("user");
    localStorage.removeItem("userId");
    // Dispatch user changed event to trigger notification cleanup
    window.dispatchEvent(new CustomEvent("userChanged"));

    // Reset Redux state
    dispatch(initializeAuth());

    // Clear Redux persist
    persistor
      .purge()
      .then(() => {
        navigate("/login", { replace: true });
      })
      .catch(() => {
        // Handle error silently, just redirect to login
        navigate("/login", { replace: true });
      });
  };

  return (
    <header className="h-16 w-full bg-white border-b border-gray-200 flex items-center px-6 font-[roboto]">
      {loading && <Loading></Loading>}
      <div
        className={`flex ${
          !showNavBar ? "justify-between" : "justify-end"
        } items-center w-full`}
      >
        {!showNavBar && (
          <div className="w-30 ml-6">
            <img
              src={logo}
              alt="logo"
              onClick={handleLogoClick}
              className="cursor-pointer hover:opacity-80 transition-opacity"
            />
          </div>
        )}
        <div className="flex items-center gap-4">
          {/* Support Button */}
          {shouldShowSupportButton && (
            <div className="relative group">
              <button
                onClick={handleSupportClick}
                className="relative flex items-center gap-2 px-4 py-2 rounded-full bg-gradient-to-r from-indigo-500 to-purple-600 hover:from-indigo-600 hover:to-purple-700 text-white shadow-lg hover:shadow-xl transition-all duration-300 transform hover:scale-105 group"
              >
                {userRole === "sale" ? (
                  <>
                    <FaComments className="text-sm" />
                    <span className="text-sm font-medium">Support</span>
                  </>
                ) : (
                  <>
                    <FaLifeRing className="text-sm" />
                    <span className="text-sm font-medium">Support</span>
                  </>
                )}
              </button>
            </div>
          )}

          <NotificationBell />

          <div
            className="flex items-center gap-3 cursor-pointer relative"
            onClick={() => setIsMenuOpen(!isMenuOpen)}
          >
            <img
              src={defaultAvatar}
              alt="Avatar"
              className="w-8 h-8 rounded-full object-cover border border-gray-300"
            />
            <span className="font-medium text-gray-700 hover:text-blue-600 transition-colors cursor-pointer">
              {user.username || "User"}
            </span>
            {isMenuOpen && (
              <div
                className="absolute right-0 top-12 bg-white shadow-lg rounded-lg py-2 w-48 border border-gray-200"
                ref={dropdownRef}
              >
                <button
                  onClick={() => {
                    setIsMenuOpen(false);
                    navigate(`/${userRole}/profile`);
                  }}
                  className="hover:cursor-pointer block px-4 py-3 hover:bg-gray-50 w-full text-left flex items-center gap-3 transition-colors"
                >
                  <div className="w-5 h-5 bg-blue-100 rounded-full flex items-center justify-center">
                    <span className="text-blue-600 text-xs font-bold">P</span>
                  </div>
                  <span className="text-gray-700 font-medium">Profile</span>
                </button>
                {userRole === "customer" && (
                  <>
                    <button
                      onClick={() => {
                        setIsMenuOpen(false);
                        navigate("/customer/payment-history");
                      }}
                      className="hover:cursor-pointer block px-4 py-3 hover:bg-gray-50 w-full text-left flex items-center gap-3 transition-colors"
                    >
                      <div className="w-5 h-5 bg-green-100 rounded-full flex items-center justify-center">
                        <FaHistory className="text-green-600 text-xs" />
                      </div>
                      <span className="text-gray-700 font-medium">
                        Payment History
                      </span>
                    </button>
                    <button
                      onClick={() => {
                        setIsMenuOpen(false);
                        navigate("/customer/deviceConfig");
                      }}
                      className="hover:cursor-pointer px-4 py-3 hover:bg-gray-50 w-full text-left flex items-center gap-3 transition-colors"
                    >
                      <div className="w-5 h-5  rounded-full flex items-center justify-center">
                        <Settings className="text-gray-600 text-xs" />
                      </div>
                      <span className="text-gray-700 font-medium">
                        Config Device
                      </span>
                    </button>
                  </>
                )}
                <div className="border-t border-gray-200 my-1"></div>
                <button
                  onClick={() => {
                    setIsMenuOpen(false);
                    handleLogout();
                  }}
                  className="hover:cursor-pointer block px-4 py-3 hover:bg-red-50 w-full text-left flex items-center gap-3 transition-colors"
                >
                  <div className="w-5 h-5 bg-red-100 rounded-full flex items-center justify-center">
                    <span className="text-red-600 text-xs">→</span>
                  </div>
                  <span className="text-red-600 font-medium">Logout</span>
                </button>
              </div>
            )}
          </div>
        </div>
      </div>
    </header>
  );
};

export default Header;
