import withSuspense from "@/utils/withSuspense";
import { lazy } from "react";

const Login = lazy(() => import("@/pages/Auth/Login/Login"));
const Register = lazy(() => import("@/pages/Auth/Register/Register"));
const ForgotPassword = lazy(() => import("@/pages/Auth/ForgotPassword"));

export const authRouter = [
    {
        path: "/login",
        element: withSuspense(Login),
    },
    {
        path: "/register",
        element: withSuspense(Register),
    },
    {
        path: "/forgot-password",
        element: withSuspense(ForgotPassword),
    },
];
