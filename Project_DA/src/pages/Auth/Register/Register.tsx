import { logo, banner_register_step1 } from "@/assets/images";
import RegisterStep1 from "./RegisterStep1";
import { useNavigate } from "react-router";
import { useEffect, useState } from "react";
import RegisterStep2 from "./RegisterStep2";
import type { IFormRegister } from "@/types/auth.type";
import { initDataFormRegister } from "@/data/auth.data";
import { useDispatch, useSelector } from "react-redux";
import type { AppDispatch } from "@/store/store";
import {
    resetRegisterSlice,
    selectFormStep1,
    selectStep,
    setStepSlice,
} from "./Register.slice";
import { ToastContainer } from "react-toastify";

const Register = () => {
    const dispatch = useDispatch<AppDispatch>();
    const navigate = useNavigate();
    const [formRegister, setFormRegister] =
        useState<IFormRegister>(initDataFormRegister);
    const selectFormStep = useSelector(selectFormStep1);
    const selectStepUI = useSelector(selectStep);

    const [step, setStep] = useState<number>(selectStepUI);

    useEffect(() => {
        setFormRegister((prev) => ({
            ...prev,
            ...selectFormStep,
        }));
    }, [selectFormStep]);

    const handleNextStep = (isNextStep: boolean): void => {
        const newStep = isNextStep ? step + 1 : step - 1;
        dispatch(setStepSlice(newStep));
        setStep(newStep);
    };

    const handleLogin = () => {
        dispatch(resetRegisterSlice());
        navigate("/login");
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
            <div className="w-full max-w-6xl bg-white rounded-3xl shadow-2xl overflow-hidden grid grid-cols-1 md:grid-cols-2 animate-fade-in-up">
                <div className="hidden md:flex items-center justify-center bg-gradient-to-br from-slate-900 via-gray-800 to-indigo-900 relative px-8 py-12">
                    <div className="w-full max-w-md text-left">
                        <h3 className="text-3xl font-bold mb-4 leading-snug tracking-tight text-white drop-shadow-[0_0_8px_rgba(255,255,255,0.5)] animate-fade-in ">
                            Face the Future of Security <br />
                            <span className="text-cyan-300 drop-shadow-[0_0_6px_rgba(34,211,238,0.8)]">
                                AI-Powered Identity, Built for You
                            </span>
                        </h3>
                        <p className="text-sm mb-6 leading-relaxed text-white/90 drop-shadow-sm">
                            Sign up in seconds. Authenticate with confidence.
                        </p>

                        <div className="relative hover:drop-shadow-[0_0_6px_rgba(34,211,238,0.8)] hover:cursor-pointer">
                            <img
                                src={banner_register_step1}
                                alt="Facial Recognition Illustration"
                                className="w-full max-w-[320px] mx-auto rounded-2xl border border-white/30 shadow-xl transition duration-300 hover:scale-105"
                            />
                            <div className="absolute -bottom-8 left-1/2 -translate-x-1/2 text-xs text-white/60 italic">
                                Visualizing Smart Identity
                            </div>
                        </div>
                    </div>
                </div>
                <div className="p-10 max-[1600px]:py-3">
                    <div className="flex justify-center mb-2 max-[1600px]:mb-0">
                        <img
                            src={logo}
                            alt="FR-ACS"
                            className="h-12 object-contain drop-shadow"
                        />
                    </div>
                    <h2 className="text-center text-lg text-blue-600 font-semibold tracking-wide max-[1600px]:hidden block">
                        Create new account
                    </h2>
                    <h1 className="text-center text-2xl font-bold text-gray-800 mt-1">
                        Sign up for an account FR-ACS
                    </h1>
                    <p className="text-center text-sm text-gray-500 mt-1">
                        Secure, modern, easy access control to your business.
                    </p>
                    {step == 1 ? (
                        <RegisterStep1
                            nextStep={() => handleNextStep(true)}
                            setFormRegister={setFormRegister}
                            formRegister={formRegister}
                        ></RegisterStep1>
                    ) : (
                        <RegisterStep2
                            backStep={() => handleNextStep(false)}
                            setFormRegister={setFormRegister}
                            formRegister={formRegister}
                        ></RegisterStep2>
                    )}
                    <p className="text-center text-sm text-gray-600 mt-2 max-[1600px]:mt-1">
                        Already have an account?{" "}
                        <button
                            className="text-blue-600 font-medium hover:underline hover:cursor-pointer"
                            onClick={handleLogin}
                        >
                            Log in
                        </button>
                    </p>
                    <p className="text-center text-xs text-gray-400 mt-6">
                        © 2025 FR-ACS <br /> Facial Recognition Access Control
                        System
                    </p>
                </div>
            </div>
        </div>
    );
};

export default Register;
