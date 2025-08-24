import { logo } from "@/assets/images";
import logoMini from "@/assets/img/logo_mini.png";
import ModelConfirm from "@/common/ModelConfirm";
import { initializeAuth } from "@/pages/Auth/Auth.slice";
import type { AppDispatch } from "@/store/store";
import { persistor } from "@/store/store";
import { EModelConfirmStatus } from "@/types/modelConfirm.type";
import type { IListItemNav } from "@/types/navBar.type";
import { useState } from "react";
import { CgUserList } from "react-icons/cg";
import {
    FaBox,
    FaChartBar,
    FaComments,
    FaTachometerAlt,
    FaTags,
    FaUserShield,
    FaUsers,
} from "react-icons/fa";
import { IoLogoCodepen } from "react-icons/io";
import { MdApps } from "react-icons/md";
import { useDispatch } from "react-redux";
import { NavLink, useNavigate, useParams } from "react-router-dom";
import { BatteryMedium } from "lucide-react";

const adminNavItems: IListItemNav[] = [
    {
        icon: <FaTachometerAlt />,
        label: "Dashboard",
        to: "/admin/dashboard",
    },
    {
        icon: <FaUserShield />,
        label: "User Management",
        to: "/admin/user-management",
    },
    {
        icon: <FaTags />,
        label: "Discount Management",
        to: "/admin/discount-management",
    },
];

const saleNavItems: IListItemNav[] = [
    {
        icon: <FaBox />,
        label: "Packages Management",
        to: "/sale/packages-management",
    },
    {
        icon: <FaUsers />,
        label: "Customer List",
        to: "/sale/customers",
    },
    {
        icon: <FaComments />,
        label: "Support",
        to: "/sale/support",
    },
    {
        icon: <FaTachometerAlt />,
        label: "Dashboard",
        to: "/sale/dashboard",
    },
];

interface NavBarProps {
    role?: "admin" | "customer" | "sale";
    isCollapsed?: boolean;
    setIsCollapsed?: (collapsed: boolean) => void;
}

const NavBar: React.FC<NavBarProps> = ({
    role = "customer",
    isCollapsed: isCollapsedProp,
    setIsCollapsed: setIsCollapsedProp,
}) => {
    const dispatch = useDispatch<AppDispatch>();
    const parma = useParams();
    const { customerPackageId } = parma;
    const navigate = useNavigate();
    const [isOpenModelLogout, setIsOpenModelLogout] = useState<boolean>(false);
    const [internalCollapsed, setInternalCollapsed] = useState<boolean>(true);
    const isCollapsed =
        isCollapsedProp !== undefined ? isCollapsedProp : internalCollapsed;
    const setIsCollapsed = setIsCollapsedProp || setInternalCollapsed;

    const customerNavItems: IListItemNav[] = [
        {
            icon: <FaBox />,
            label: "Service Detail",
            to: `/customer/service/serviceDetail/${customerPackageId}`,
        },
        {
            icon: <CgUserList />,
            label: "Employees",
            to: `/customer/employees/${customerPackageId}`,
        },
        {
            icon: <BatteryMedium />,
            label: "Device Management",
            to: `/customer/deviceManagement/${customerPackageId}`,
        },
        {
            icon: <MdApps />,
            label: "Control Point",
            to: `/customer/controlPoint/${customerPackageId}`,
        },

        {
            icon: <IoLogoCodepen />,
            label: "Check log Management",
            to: `/customer/logs/${customerPackageId}`,
        },
        {
            icon: <FaUserShield />,
            label: "Check log Guard",
            to: `/customer/security-guard-logs/${customerPackageId}`,
        },
        {
            icon: <FaChartBar />,
            label: "Reports",
            to: `/customer/dashboard/${customerPackageId}`,
        },
    ];
    let navItems = customerNavItems;
    if (role === "admin") navItems = adminNavItems;
    else if (role === "sale") navItems = saleNavItems;

    const handleAccess = (): void => {
        setIsOpenModelLogout(false);

        // Clear localStorage first
        localStorage.removeItem("accessToken");
        localStorage.removeItem("refreshToken");
        localStorage.removeItem("user");
        localStorage.removeItem("userId");

        // Dispatch user changed event to trigger notification cleanup
        window.dispatchEvent(new CustomEvent("userChanged"));

        // Reset Redux state
        dispatch(initializeAuth());

        // Clear Redux persist - this is CRITICAL to prevent conflict on next login
        persistor
            .purge()
            .then(() => {
                navigate("/login", { replace: true });
            })
            .catch((error) => {
                console.error("❌ Error clearing Redux persist:", error);
                navigate("/login", { replace: true });
            });
    };
    const handleClose = (): void => {
        setIsOpenModelLogout(false);
    };

    const handleLogoClick = (): void => {
        switch (role) {
            case "sale":
                navigate("/sale/packages-management");
                break;
            case "admin":
                navigate("/admin/user-management");
                break;
            case "customer":
            default:
                navigate("/customer/service");
                break;
        }
    };

    return (
        <aside
            className={`group transition-all duration-300 ease-in-out font-[roboto]
        ${isCollapsed ? "w-16" : "w-[250px]"}
        bg-white shadow-sm flex flex-col h-screen z-50 relative`}
            onMouseEnter={() => setIsCollapsed(false)}
            onMouseLeave={() => setIsCollapsed(true)}
        >
            <div className="flex items-center justify-center h-16 w-full bg-white border-b border-gray-200">
                {isCollapsed ? (
                    <img
                        src={logoMini}
                        alt="Logo mini"
                        className="h-20 cursor-pointer hover:opacity-80 transition-opacity"
                        onClick={handleLogoClick}
                    />
                ) : (
                    <img
                        src={logo}
                        alt="FR-ACS"
                        className="h-10 cursor-pointer hover:opacity-80 transition-opacity"
                        onClick={handleLogoClick}
                    />
                )}
            </div>
            <nav className="mt-4 w-full flex flex-col gap-1 text-sm font-medium text-gray-600">
                {navItems.map(({ icon, label, to }, index) => (
                    <NavLink
                        key={index}
                        to={to}
                        className={({ isActive }) =>
                            `flex items-center transition rounded-lg overflow-hidden ${
                                isCollapsed
                                    ? "justify-center w-full h-12 my-1"
                                    : "justify-start gap-3 py-3 pl-4 pr-4"
                            } ${
                                isActive
                                    ? "bg-indigo-50 text-indigo-600 font-semibold"
                                    : "hover:bg-gray-100 hover:text-indigo-600"
                            }`
                        }
                        title={isCollapsed ? label : ""}
                        end
                    >
                        <span className="min-w-[24px] text-lg flex items-center justify-center">
                            {icon}
                        </span>
                        {!isCollapsed && (
                            <span className="whitespace-nowrap">{label}</span>
                        )}
                    </NavLink>
                ))}
            </nav>
            <div className="flex-1" />
            {isOpenModelLogout && (
                <ModelConfirm
                    title="Log Out"
                    detail="Are you sure you want to log out?"
                    status={EModelConfirmStatus.INFORMATION}
                    handleAccessConfirmModel={handleAccess}
                    handleCloseConfirmModel={handleClose}
                />
            )}
        </aside>
    );
};

export default NavBar;
