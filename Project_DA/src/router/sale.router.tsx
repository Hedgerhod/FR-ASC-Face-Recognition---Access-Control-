import { lazy } from "react";
import ProtectedRoute from "@/components/Auth/ProtectedRoute";
import SaleLayout from "@/layout/SaleLayout/SaleLayout";
import withSuspense from "@/utils/withSuspense";

const PackageManagement = lazy(
    () => import("@/pages/SalePage/PackageManagement/PackageManagement")
);

const SalesSupportPage = lazy(
    () => import("@/pages/SalePage/SupportManagement/SalesSupportPage")
);

const SalesSupportDetail = lazy(
    () => import("@/pages/SalePage/SupportManagement/SalesSupportDetail")
);

const CustomerListPage = lazy(
    () => import("@/pages/SalePage/CustomerList/CustomerListPage")
);

const Profile = lazy(() => import("@/common/Profile"));
const dashboard = lazy(
    () => import("@/pages/AdminPage/Dashboard/DashBoardAdmin")
);
export const saleRouter = [
    {
        path: "/sale",
        element: (
            <ProtectedRoute allowedRoles={["ROLE_SALE"]}>
                <SaleLayout />
            </ProtectedRoute>
        ),
        children: [
            {
                path: "packages-management",
                element: withSuspense(PackageManagement),
            },
            {
                path: "support",
                element: withSuspense(SalesSupportPage),
            },
            {
                path: "support/:id",
                element: withSuspense(SalesSupportDetail),
            },
            {
                path: "customers",
                element: withSuspense(CustomerListPage),
            },
            // Thêm các route con khác nếu có
            {
                index: true,
                element: withSuspense(PackageManagement), // default /sale => /sale/packages-management
            },
            {
                path: "profile",
                element: withSuspense(Profile),
            },
            {
                path: "dashboard",
                element: withSuspense(dashboard),
            },
        ],
    },
];
