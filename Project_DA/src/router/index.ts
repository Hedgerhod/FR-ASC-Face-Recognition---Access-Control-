import { lazy } from "react";
import { createBrowserRouter } from "react-router-dom"; // ← dùng đúng package
import withSuspense from "@/utils/withSuspense";
import { authRouter } from "./auth.router";
import { customerRouter } from "./customer.router";
import { adminRouter } from "./admin.router";
import { saleRouter } from "./sale.router";
import { securityGuardRouter } from "./securityGuard.router";

const NotFound = lazy(() => import("@/common/NotFound"));
const Unauthorized = lazy(() => import("@/components/Auth/Unauthorized"));
const OAuthCallback = lazy(() => import("@/pages/Auth/Login/OAuthCallback"));
const Home = lazy(() => import("@/pages/CustomerPage/HomePage/HomePage"));

export const router = createBrowserRouter([
    ...authRouter,
    ...customerRouter,
    ...adminRouter,
    ...saleRouter,
    ...securityGuardRouter,
    {
        path: "*",
        element: withSuspense(NotFound),
    },
    {
        path: "/unauthorized",
        element: withSuspense(Unauthorized),
    },
    {
        path: "/home",
        element: withSuspense(Home),
    },
    {
        path: "",
        element: withSuspense(Home),
    },
    {
        path: "/oauth/callback",
        element: withSuspense(OAuthCallback),
    },
]);
