import { FaUser, FaLock, FaGoogle } from "react-icons/fa";
import { GoArrowRight } from "react-icons/go";
import { logo, banner_login, icon_google } from "@/assets/images";
import { Link, useNavigate, useLocation } from "react-router";
import { useEffect, useState, type ChangeEvent } from "react";
import type { IFormLogin } from "@/types/auth.type";
import { dataFormLoginDefault } from "@/data/auth.data";
import * as yup from "yup";
import type { IErrors } from "@/types/common.type";
import { useDispatch, useSelector } from "react-redux";
import type { AppDispatch } from "@/store/store";
import { handleLoginThunk, handleLoginWithGoogleThunk } from "../Auth.thunk";
import { ToastContainer, toast } from "react-toastify";
import { selectLoading, selectRoles, selectUser } from "../Auth.slice";
import Loading from "@/common/Loading";
import type { GenericErrors } from "@/types/error.type";
import { CgEye, CgEyeAlt } from "react-icons/cg";

const Login = () => {
    const [formDataLogin, setFormDataLogin] =
        useState<IFormLogin>(dataFormLoginDefault);
    const [errors, setErrors] = useState<IErrors>({});
    const [showPassword, setShowPassword] = useState<boolean>(false);
    const [rememberAccount, setRememberAccount] = useState<boolean>(false);

    const dispatch = useDispatch<AppDispatch>();
    const isLoading = useSelector(selectLoading);
    const navigate = useNavigate();
    const location = useLocation();
    const roles = useSelector(selectRoles);
    const user = useSelector(selectUser);

    useEffect(() => {
        // Prevent redirect if already navigated away from login page
        if (location.pathname !== "/login") {
            return;
        }

        // Check both Redux state and localStorage for redirect logic
        const localUser = localStorage.getItem("user");
        let userFromStorage = null;
        try {
            userFromStorage = localUser ? JSON.parse(localUser) : null;
        } catch {
            userFromStorage = null;
        }

        const accessToken = localStorage.getItem("accessToken");
        const shouldRedirect =
            (user && roles.length > 0) ||
            (userFromStorage && userFromStorage.roles && accessToken);

        if (shouldRedirect) {
            // Add small delay to ensure localStorage is set from Auth.slice
            setTimeout(() => {
                const finalRoles = userFromStorage?.roles || roles;

                if (finalRoles.includes("ROLE_ADMIN")) {
                    navigate("/admin/dashboard", { replace: true });
                } else if (
                    finalRoles.includes("ROLE_SECURITY_GUARD") ||
                    finalRoles.includes("SECURITY_GUARD")
                ) {
                    navigate("/security-guard/face-detection", {
                        replace: true,
                    });
                } else if (finalRoles.includes("ROLE_SALE")) {
                    navigate("/sale/packages-management", { replace: true });
                } else if (finalRoles.includes("ROLE_CUSTOMER")) {
                    navigate("/customer/service", { replace: true });
                }
            }, 200); // Small delay to ensure localStorage is ready
        }
    }, [user, roles, navigate, location.pathname]);

    useEffect(() => {
        const formLogin = JSON.parse(localStorage.getItem("formLogin") || "{}");
        if (formLogin) {
            setFormDataLogin((prev) => ({
                ...prev,
                ...formLogin,
            }));
            setRememberAccount(true);
        }
    }, []);

    const handleTogglePassword = () => {
        setShowPassword((prev) => !prev);
    };
    const handleToggleRememberAccount = () => {
        setRememberAccount((prev) => !prev);
    };

    const handleChangeFormData = (e: ChangeEvent<HTMLInputElement>): void => {
        const { name, value } = e.target;
        setFormDataLogin((prev) => ({
            ...prev,
            [name]: value,
        }));
        setErrors((prev) => ({
            ...prev,
            [name]: "",
        }));
    };

    const validationSchema = yup.object({
        username: yup.string().required("Username cannot be blank!"),
        password: yup.string().required("Password cannot be blank!"),
    });

    const handleLoginAccount = async (
        e: React.MouseEvent<HTMLButtonElement>
    ): Promise<void> => {
        e.preventDefault();
        setErrors({});
        try {
            await validationSchema.validate(formDataLogin, {
                abortEarly: false,
            });
            if (rememberAccount) {
                localStorage.setItem(
                    "formLogin",
                    JSON.stringify(formDataLogin)
                );
            } else {
                localStorage.removeItem("formLogin");
            }
            const resultAction = await dispatch(
                handleLoginThunk(formDataLogin)
            );
            if (handleLoginThunk.fulfilled.match(resultAction)) {
                resultAction.payload.match({
                    ok: (data) => {
                        toast.success(data.message);
                    },
                    err: (error: GenericErrors) => {
                        toast.error(error.general[0]);
                    },
                });
            }
        } catch (error) {
            const newErrors: Record<string, string> = {};
            if (error instanceof yup.ValidationError) {
                error.inner.forEach((err: yup.ValidationError) => {
                    newErrors[err.path!] = err.message;
                });
                setErrors(newErrors);
            }
        }
    };

    const handleLoginWithGoogle = async (
        e: React.MouseEvent<HTMLButtonElement>
    ): Promise<void> => {
        e.preventDefault();
        const resultAction = await dispatch(handleLoginWithGoogleThunk());
        if (handleLoginWithGoogleThunk.fulfilled.match(resultAction)) {
            resultAction.payload.match({
                ok(val) {
                    window.location.href = val.data.authUrl;
                },
                err(err) {
                    toast.error(err.message);
                },
            });
        }
    };

    return (
        <div className="min-h-screen flex items-center justify-center bg-gradient-to-br from-blue-50 to-blue-100 font-[roboto] px-4">
            <ToastContainer
                position="top-right"
                autoClose={5000}
                hideProgressBar={false}
                newestOnTop
                closeOnClick
                pauseOnFocusLoss
                draggable
                pauseOnHover
                theme="light"
            />
            {isLoading && <Loading></Loading>}
            <div className="w-full max-w-6xl bg-white rounded-3xl shadow-2xl overflow-hidden grid grid-cols-1 md:grid-cols-2 animate-fade-in-up">
                <div className="p-10">
                    <div
                        className="flex justify-center mb-5 hover:cursor-pointer"
                        onClick={() => navigate("/")}
                    >
                        <img
                            src={logo}
                            alt="FR-ACS"
                            width={145}
                            height={54}
                            className="h-12 object-contain drop-shadow"
                        />
                    </div>

                    <h2 className="text-center text-lg text-blue-600 font-semibold tracking-wide">
                        Welcome to
                    </h2>
                    <h1 className="text-center text-2xl font-bold text-gray-800 mt-1">
                        Secure Access Login
                    </h1>
                    <p className="text-center text-sm text-gray-500 mt-1 mb-6">
                        Facial Recognition Access Control System
                    </p>

                    <form className="space-y-4">
                        <div>
                            <label
                                className={`block text-sm font-medium mb-1 ${
                                    errors.username
                                        ? "text-red-600"
                                        : "text-gray-700"
                                }`}
                                htmlFor="username"
                            >
                                Username
                            </label>
                            <div className="relative">
                                <FaUser className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400" />
                                <input
                                    type="text"
                                    name="username"
                                    id="username"
                                    placeholder="Enter your username"
                                    className={`pl-10 pr-4 py-2 w-full border rounded-lg text-sm bg-gray-50 focus:outline-none focus:ring-2 transition ${
                                        errors.username
                                            ? "border-red-500 focus:ring-red-500 text-red-900 placeholder-red-300"
                                            : " border-gray-300 focus:ring-blue-400"
                                    }`}
                                    onChange={handleChangeFormData}
                                    value={formDataLogin.username}
                                />
                            </div>
                            {errors.username && (
                                <p
                                    className="mt-1 text-sm text-red-600"
                                    id={`${errors.username}-error`}
                                >
                                    {errors.username}
                                </p>
                            )}
                        </div>

                        <div>
                            <label
                                className={`block text-sm font-medium mb-1 ${
                                    errors.password
                                        ? "text-red-600"
                                        : "text-gray-700"
                                }`}
                                htmlFor="password"
                            >
                                Password
                            </label>
                            <div className="relative">
                                <FaLock className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400" />
                                <input
                                    type={showPassword ? "text" : "password"}
                                    placeholder="Enter your password"
                                    name="password"
                                    id="password"
                                    onChange={handleChangeFormData}
                                    value={formDataLogin.password}
                                    className={`pl-10 pr-4 py-2 w-full border rounded-lg text-sm bg-gray-50 focus:outline-none focus:ring-2 transition ${
                                        errors.password
                                            ? "border-red-500 focus:ring-red-500 text-red-900 placeholder-red-300"
                                            : " border-gray-300 focus:ring-blue-400"
                                    }`}
                                />
                                <div
                                    className="absolute right-3 top-1/2 transform -translate-y-1/2 text-gray-400 cursor-pointer"
                                    onClick={handleTogglePassword}
                                >
                                    {showPassword ? <CgEyeAlt /> : <CgEye />}
                                </div>
                            </div>
                            {errors.password && (
                                <p
                                    className="mt-1 text-sm text-red-600"
                                    id={`${errors.password}-error`}
                                >
                                    {errors.password}
                                </p>
                            )}
                        </div>

                        <div className="flex justify-between items-center text-sm">
                            <label className="flex items-center gap-2 text-gray-600">
                                <input
                                    type="checkbox"
                                    onChange={handleToggleRememberAccount}
                                    checked={rememberAccount}
                                    className="accent-blue-600"
                                />
                                Remember Me
                            </label>
                            <Link
                                to="/forgot-password"
                                className="text-blue-600 hover:underline"
                            >
                                Forgot Password?
                            </Link>
                        </div>

                        <button
                            onClick={(e: React.MouseEvent<HTMLButtonElement>) =>
                                handleLoginAccount(e)
                            }
                            className="w-full bg-blue-600 hover:bg-blue-700 text-white font-semibold py-2 rounded-lg shadow-lg transition flex justify-center items-center gap-2 hover:cursor-pointer"
                        >
                            Login <GoArrowRight />
                        </button>
                        <button
                            type="button"
                            className="w-full border border-gray-300 bg-white hover:bg-gray-100 text-gray-700 font-medium py-2 rounded-lg shadow-sm transition flex items-center justify-center gap-3 hover:cursor-pointer"
                            onClick={(
                                e: React.MouseEvent<HTMLButtonElement>
                            ) => {
                                handleLoginWithGoogle(e);
                            }}
                        >
                            Login with Google{" "}
                            <img src={icon_google} className="w-4 h-4" />
                        </button>
                    </form>

                    <p className="text-center text-sm text-gray-600 mt-6">
                        Don't have an account?{" "}
                        <Link
                            to="/register"
                            className="text-blue-600 font-medium hover:underline"
                        >
                            Register for an account
                        </Link>
                    </p>

                    <p className="text-center text-xs text-gray-400 mt-6">
                        © FR-ACS 2025 <br /> Facial Recognition Access Control
                        System
                    </p>
                </div>

                <div className="hidden md:flex items-center justify-center bg-gradient-to-br from-slate-900 via-gray-800 to-indigo-900 relative px-8 py-12">
                    <div className="w-full max-w-md text-left">
                        <h3 className="text-3xl font-bold mb-4 leading-snug tracking-tight text-white drop-shadow-[0_0_8px_rgba(255,255,255,0.5)] animate-fade-in">
                            Smarter Access Control <br />
                            <span className="text-cyan-300 drop-shadow-[0_0_6px_rgba(34,211,238,0.8)]">
                                Powered by AI
                            </span>
                        </h3>

                        <p className="text-sm mb-6 leading-relaxed text-white/90 drop-shadow-sm">
                            Empower your business with seamless, contactless,
                            and secure facial recognition for access management.
                        </p>

                        <div className="relative hover:drop-shadow-[0_0_6px_rgba(34,211,238,0.8)] hover:cursor-pointer">
                            <img
                                src={banner_login}
                                alt="Facial Recognition Illustration"
                                className="w-[380px] h-[380px] mx-auto rounded-2xl border border-white/30 shadow-xl transition duration-300 hover:scale-105 object-cover"
                            />
                            <div className="absolute mt-5 left-1/2 -translate-x-1/2 text-xs text-white/60 italic">
                                Visualizing Smart Identity
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default Login;
