import { logo } from "@/assets/images";
import Carousel from "@/common/Carousel";
import { FaEnvelope } from "react-icons/fa";
import { Link } from "react-router";
import { useState } from "react";
import { handleForgotPassword } from "@/service/Auth/auth.service";
import type { IFormForgotPassword } from "@/types/auth.type";

const ForgotPassword = () => {
    const [email, setEmail] = useState("");
    const [isLoading, setIsLoading] = useState(false);
    const [message, setMessage] = useState("");
    const [isSuccess, setIsSuccess] = useState(false);

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        setIsLoading(true);
        setMessage("");

        const formData: IFormForgotPassword = {
            email: email,
        };

        try {
            const result = await handleForgotPassword(formData);
            if (result.isOk()) {
                setMessage("Password reset link has been sent to your email!");
                setIsSuccess(true);
                setEmail("");
            } else {
                const error = result.err();
                setMessage(
                    error.unwrapOr({ general: ["An error occurred"] })
                        .general?.[0] || "An error occurred"
                );
                setIsSuccess(false);
            }
        } catch {
            setMessage("An unexpected error occurred");
            setIsSuccess(false);
        } finally {
            setIsLoading(false);
        }
    };

    return (
        <div>
            <div className="min-h-screen bg-gradient-to-br from-[#eef2f7] to-[#dbeafe] flex items-center justify-center px-4 font-[roboto]">
                <div className="w-full max-w-5xl grid grid-cols-1 md:grid-cols-2 bg-white shadow-2xl rounded-3xl overflow-hidden">
                    <div className="bg-gradient-to-br from-sky-700 to-cyan-500 p-8 flex items-center justify-center">
                        <Carousel />
                    </div>

                    <div className="p-10 flex flex-col justify-center">
                        <div className="flex justify-center mb-6">
                            <img
                                src={logo}
                                alt="FR-ACS Logo"
                                className="h-10"
                            />
                        </div>

                        <h2 className="text-center text-blue-600 font-bold text-lg">
                            Forgot your password?
                        </h2>
                        <h1 className="text-center text-2xl font-bold text-gray-800 mb-2">
                            Password Recovery
                        </h1>
                        <p className="text-center text-sm text-gray-500 mb-6">
                            Enter your email to receive password reset
                            instructions.
                        </p>

                        <form className="space-y-5" onSubmit={handleSubmit}>
                            <div className="relative">
                                <label className="block text-sm font-medium text-gray-700 mb-1">
                                    Email Address
                                </label>
                                <div className="relative">
                                    <FaEnvelope className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400" />
                                    <input
                                        type="email"
                                        placeholder="you@example.com"
                                        value={email}
                                        onChange={(e) =>
                                            setEmail(e.target.value)
                                        }
                                        className="pl-10 pr-4 py-2 w-full bg-gray-50 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-blue-400 focus:outline-none"
                                        required
                                    />
                                </div>
                            </div>

                            {message && (
                                <div
                                    className={`text-sm p-3 rounded-lg ${
                                        isSuccess
                                            ? "bg-green-100 text-green-700"
                                            : "bg-red-100 text-red-700"
                                    }`}
                                >
                                    {message}
                                </div>
                            )}

                            <button
                                type="submit"
                                disabled={isLoading}
                                className="hover:cursor-pointer w-full bg-blue-600 hover:bg-blue-700 disabled:bg-blue-400 text-white font-semibold py-2 rounded-lg transition"
                            >
                                {isLoading ? "Sending..." : "Send Reset Link"}
                            </button>
                        </form>

                        <div className="text-center text-sm text-gray-600 mt-6">
                            Remember your password?{" "}
                            <Link
                                to="/login"
                                className="text-blue-600 font-medium hover:underline"
                            >
                                Back to Login
                            </Link>
                        </div>

                        <p className="text-center text-xs text-gray-400 mt-6">
                            © FR-ACS 2025 <br /> Facial Recognition Access
                            Control System
                        </p>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default ForgotPassword;
