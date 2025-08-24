import ProtectedRoute from "@/components/Auth/ProtectedRoute";
import withSuspense from "@/utils/withSuspense";
import type { LazyExoticComponent } from "react";

export function secure(
    Component: LazyExoticComponent<React.ComponentType<unknown>>,
    allowedRoles: string[]
) {
    return (
        <ProtectedRoute allowedRoles={allowedRoles}>
            {withSuspense(Component)}
        </ProtectedRoute>
    );
}
