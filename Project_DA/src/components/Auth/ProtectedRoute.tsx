// components/ProtectedRoute.tsx
import React from "react";
import { Navigate, useLocation } from "react-router-dom";
import type { IUserLocalStorage } from "@/types/auth.type";

interface IProtectedRouteProps {
    children: React.ReactNode;
    allowedRoles: string[];
}

const ProtectedRoute: React.FC<IProtectedRouteProps> = ({
    children,
    allowedRoles,
}) => {
    const location = useLocation();
    const accessToken = localStorage.getItem("accessToken");
    const userStr = localStorage.getItem("user");

    let user: IUserLocalStorage | null = null;

    try {
        user = userStr ? JSON.parse(userStr) : null;
    } catch {
        user = null;
    }

    if (!user || !user.roles || !Array.isArray(user.roles)) {
        return <Navigate to="/login" state={{ from: location }} replace />;
    }

    const roleChecks = allowedRoles.map((role) => {
        const hasRole = user!.roles.includes(role);
        return hasRole;
    });

    const hasAccess = roleChecks.some((check) => check);

    if (!hasAccess) {
        return (
            <Navigate to="/unauthorized" state={{ from: location }} replace />
        );
    }

    // Check if access token exists, but skip validation to avoid infinite redirect
    if (!accessToken) {
        return <Navigate to="/login" state={{ from: location }} replace />;
    }

    return <>{children}</>;
};

export default ProtectedRoute;
