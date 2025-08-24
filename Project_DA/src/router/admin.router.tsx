import ProtectedRoute from "@/components/Auth/ProtectedRoute";
import withSuspense from "@/utils/withSuspense";
import { lazy } from "react";
import AdminLayout from "@/layout/AdminLayout/AdminLayout";
import { Navigate } from "react-router-dom";
const AdminPage = lazy(() => import("@/pages/AdminPage/AdminPage"));
const Profile = lazy(() => import("@/common/Profile"));
const DiscountManagement = lazy(
    () => import("@/pages/AdminPage/DiscountManagement/DiscountManagement")
);
const dashboard = lazy(
    () => import("@/pages/AdminPage/Dashboard/DashBoardAdmin")
);

export const adminRouter = [
    {
        path: "/admin",
        element: (
            <ProtectedRoute allowedRoles={["ROLE_ADMIN"]}>
                <AdminLayout />
            </ProtectedRoute>
        ),
        children: [
            {
                element: <Navigate to="/admin/user-management" replace />,
            },
            {
                path: "user-management",
                element: withSuspense(AdminPage),
            },
            {
                index: true,
                path: "dashboard",
                element: withSuspense(dashboard),
            },
            {
                path: "discount-management",
                element: withSuspense(DiscountManagement),
            },
            {
                path: "profile",
                element: withSuspense(Profile),
            },
        ],
    },
];
