import { banner_home_page, imageLandingPage, logo } from "@/assets/images";
import { items, productComparison, teamMembers } from "@/data/landingPage.data";
import { motion } from "framer-motion";
import {
    MdAddAPhoto,
    MdAddModerator,
    MdOndemandVideo,
    MdOutlineSecurity,
} from "react-icons/md";
import { useNavigate } from "react-router";

const HomePage = () => {
    const navigate = useNavigate();
    const handleNavigateLogin = () => {
        navigate("/login");
    };

    return (
        <main className="flex-1 p-8 overflow-auto h-screen ml-5 max-[1600px]:p-3 font-[roboto]">
            <header className="bg-white py-3 shadow-sm rounded-2xl sticky -top-1 z-10">
                <div className="max-w-7xl mx-auto flex items-center justify-between">
                    <div className="flex items-center gap-2">
                        <img src={logo} alt="Logo" className="w-14" />
                    </div>

                    <div>
                        <button
                            className="hover:cursor-pointer bg-blue-600 hover:bg-blue-700 text-white text-sm font-semibold px-4 py-2 rounded-md shadow-sm transition"
                            onClick={handleNavigateLogin}
                        >
                            Get Started
                        </button>
                    </div>
                </div>
            </header>

            <motion.div
                initial={{ opacity: 0, y: 20 }}
                animate={{ opacity: 1, y: 0 }}
                transition={{ duration: 0.5 }}
            >
                <section className="flex flex-col items-center justify-center text-center py-2 px-4 bg-white rounded-xl shadow p-4 md:p-6 mt-6">
                    <h1 className="text-4xl font-extrabold text-gray-900 leading-tight mb-6">
                        Contactless Access Control
                    </h1>
                    <p className="max-w-2xl mx-auto text-gray-600 mb-8 text-base md:text-lg">
                        SaaS solution using{" "}
                        <span className="font-semibold text-indigo-600">
                            AI facial recognition
                        </span>{" "}
                        to manage entry/exit securely and efficiently. Record
                        working time automatically and stay compliant.
                    </p>
                </section>
            </motion.div>

            <motion.div
                initial={{ opacity: 0, y: 20 }}
                animate={{ opacity: 1, y: 0 }}
                transition={{ duration: 0.5 }}
            >
                <section className="bg-gradient-to-br from-indigo-50 to-white py-8 px-4">
                    <div className="max-w-7xl mx-auto flex flex-col lg:flex-row items-center gap-16">
                        <div className="flex-1 space-y-8">
                            <span className="inline-block px-4 py-1.5 text-xs font-semibold tracking-wider text-indigo-600 uppercase bg-indigo-100 rounded-full">
                                Innovative Solution
                            </span>

                            <h2 className="md:text-3xl font-bold text-gray-900 leading-tight">
                                Modern{" "}
                                <span className="text-indigo-600">
                                    Access Control
                                </span>{" "}
                                System
                            </h2>

                            <p className="text-gray-600 max-w-2xl">
                                Our AI-powered facial recognition technology
                                revolutionizes construction site management by
                                automating worker entry/exit, time tracking, and
                                personnel management with unprecedented
                                accuracy.
                            </p>

                            <div className="grid grid-cols-2 gap-8 max-w-md">
                                <div className="bg-white p-6 rounded-xl shadow-sm border border-gray-100">
                                    <div className="text-4xl font-bold text-indigo-600 mb-2">
                                        80%
                                    </div>
                                    <p className="text-gray-600">
                                        Time saved on manual tracking
                                    </p>
                                </div>
                                <div className="bg-white p-6 rounded-xl shadow-sm border border-gray-100">
                                    <div className="text-4xl font-bold text-indigo-600 mb-2">
                                        50%
                                    </div>
                                    <p className="text-gray-600">
                                        Faster deployment than traditional
                                        systems
                                    </p>
                                </div>
                            </div>
                        </div>

                        <div className="flex-1 relative">
                            <div className="relative rounded-2xl overflow-hidden shadow-xl">
                                <img
                                    src={banner_home_page}
                                    alt="AI Facial Recognition Access Control System"
                                    className="w-full h-auto object-cover"
                                />
                                <div className="absolute inset-0 bg-gradient-to-t from-gray-900/30 to-transparent"></div>
                            </div>

                            <div className="absolute -bottom-6 -left-6 w-32 h-32  rounded-full mix-blend-multiply filter blur-xl opacity-70"></div>
                        </div>
                    </div>
                </section>
            </motion.div>

            <section className="py-2 px-4">
                <div className="max-w-7xl mx-auto pt-4">
                    <div className="text-center mb-16">
                        <span className="inline-block px-4 py-1.5 text-xs font-semibold tracking-wider text-indigo-600 uppercase bg-indigo-100 rounded-full">
                            Cutting-Edge Technology
                        </span>
                        <h2 className="text-3xl font-bold text-gray-900 leading-tight mt-5">
                            Advanced Access Control Features
                        </h2>
                        <p className="mt-4 text-gray-600 max-w-3xl mx-auto">
                            Our AI facial recognition system revolutionizes
                            construction site security with effortless,
                            contactless identification—no key cards needed, just
                            a quick glance.
                        </p>
                    </div>

                    <div className="grid gap-8 md:grid-cols-3">
                        <div className="group relative bg-white p-8 rounded-2xl shadow-sm hover:shadow-md transition-all duration-300 border border-gray-100 hover:border-indigo-100">
                            <div className="absolute -top-5 left-6 flex items-center justify-center w-12 h-12 rounded-xl bg-indigo-600 text-white shadow-lg">
                                <MdAddAPhoto className="h-6 w-6" />
                            </div>
                            <h3 className="mt-8 text-2xl font-bold text-gray-900">
                                Precision Recognition
                            </h3>
                            <p className="mt-4 text-gray-600">
                                Lightning-fast and highly accurate facial
                                detection, even with masks or safety gear.
                            </p>
                        </div>

                        <div className="group relative bg-white p-8 rounded-2xl shadow-sm hover:shadow-md transition-all duration-300 border border-gray-100 hover:border-indigo-100">
                            <div className="absolute -top-5 left-6 flex items-center justify-center w-12 h-12 rounded-xl bg-indigo-600 text-white shadow-lg">
                                <MdOutlineSecurity className="h-6 w-6" />
                            </div>
                            <h3 className="mt-8 text-2xl font-bold text-gray-900">
                                Operational Efficiency
                            </h3>
                            <p className="mt-4 text-gray-600">
                                Eliminates time fraud and reduces administrative
                                workload by up to 80%.
                            </p>
                        </div>

                        <div className="group relative bg-white p-8 rounded-2xl shadow-sm hover:shadow-md transition-all duration-300 border border-gray-100 hover:border-indigo-100">
                            <div className="absolute -top-5 left-6 flex items-center justify-center w-12 h-12 rounded-xl bg-indigo-600 text-white shadow-lg">
                                <MdAddModerator className="h-6 w-6" />
                            </div>
                            <h3 className="mt-8 text-2xl font-bold text-gray-900">
                                Plug-and-Play Setup
                            </h3>
                            <p className="mt-4 text-gray-600">
                                Get started in minutes with just a standard
                                camera and internet connection.
                            </p>
                        </div>
                    </div>
                </div>
            </section>
            <section className="max-w-8xl mx-auto px-4 py-12">
                <div className="rounded-2xl overflow-hidden bg-gray-100 flex flex-col md:flex-row">
                    <img
                        className="w-full md:w-1/2 bg-gray-300 flex items-center justify-center"
                        src={imageLandingPage}
                        alt="img"
                    ></img>
                    <div className="w-full md:w-1/2 p-8 md:p-12 flex flex-col justify-center bg-gray-200 items-end">
                        <h2 className="text-3xl font-bold mb-4">
                            Request Experience Now
                        </h2>
                        <p className="text-gray-700 mb-6 flex items-end">
                            Experience contactless access control solutions for
                            your construction site.
                        </p>
                    </div>
                </div>
            </section>
            <section className="max-w-7xl mx-auto py-10 px-4 sm:px-6 lg:px-8 bg-white rounded-2xl shadow-lg">
                <div className="grid grid-cols-1 md:grid-cols-2 gap-8 mb-16 items-center">
                    <h2 className="text-3xl font-extrabold text-gray-900 leading-snug">
                        Safety & Compliance: <br className="hidden md:block" />
                        <span className="text-indigo-600">
                            Guaranteed biometric data security
                        </span>
                    </h2>
                    <p className="text-gray-600 leading-relaxed text-[14px]">
                        Our FR-ACS solution complies with strict biometric data
                        regulations. We are committed to protecting workers’
                        personal information and ensuring the safety of the
                        construction site. Thanks to advanced technology, you
                        can be assured of security and transparency in
                        management.
                    </p>
                </div>

                <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-10">
                    {items.map((item, idx) => (
                        <div
                            key={idx}
                            className="bg-white border border-gray-200 rounded-2xl shadow-sm hover:shadow-md transition-all duration-300 p-4 flex flex-col"
                        >
                            <div className="overflow-hidden rounded-xl h-48 mb-4">
                                <img
                                    src={banner_home_page}
                                    alt={item.title}
                                    className="w-full h-full object-cover transition-transform duration-300 ease-in-out hover:scale-105"
                                />
                            </div>
                            <h3 className="text-lg font-semibold text-gray-900 mb-2">
                                {item.title}
                            </h3>
                            <p className="text-sm text-gray-600 flex-1">
                                {item.description}
                            </p>
                        </div>
                    ))}
                </div>
            </section>

            <section className="relative w-full h-[400px] bg-gray-700 text-white mt-6 rounded-3xl">
                <div className="max-w-6xl mx-auto h-full flex flex-col md:flex-row items-center justify-between px-6 py-10">
                    <div className="md:w-1/2 space-y-4">
                        <p className="text-sm opacity-80">Simple</p>
                        <h2 className="text-3xl font-bold leading-snug">
                            Easy to Deploy
                        </h2>
                        <p className="text-base text-gray-200">
                            No complex infrastructure required, just a camera
                            and an internet connection to get started.
                        </p>
                    </div>
                </div>
            </section>

            <section className="max-w-7xl mx-auto px-8 pt-5 py-10 bg-white text-center rounded-2xl shadow-lg mt-5">
                <h2 className="text-4xl font-bold mb-2 text-gray-900">
                    Our team
                </h2>
                <p className="text-gray-600 mb-12 max-w-xl mx-auto">
                    We are the leading experts behind the success of our
                    biometric security platform.
                </p>

                <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-5 gap-8">
                    {teamMembers.map((member, index) => (
                        <div
                            key={index}
                            className="bg-white rounded-xl border border-gray-200 p-6 shadow-sm hover:shadow-md transition-all duration-300 flex flex-col items-center text-center"
                        >
                            <img
                                src={member.srcImg}
                                alt=""
                                className="w-35 h-35 rounded-full mb-4 border-[1px] border-gray-400 object-cover object-center"
                            />

                            <h3 className="font-semibold text-lg text-gray-900">
                                {member.name}
                            </h3>
                            <p className="text-sm text-indigo-600">
                                {member.role}
                            </p>
                            <p className="text-sm text-gray-600 mt-2">
                                {member.description}
                            </p>

                            <div className="flex gap-4 mt-4 text-gray-500 text-lg">
                                <a href="#" className="hover:text-indigo-600">
                                    <i className="fa-brands fa-linkedin"></i>
                                </a>
                                <a href="#" className="hover:text-indigo-600">
                                    <i className="fa-brands fa-x-twitter"></i>
                                </a>
                                <a href="#" className="hover:text-indigo-600">
                                    <i className="fa-brands fa-dribbble"></i>
                                </a>
                            </div>
                        </div>
                    ))}
                </div>
            </section>

            <footer className="bg-white rounded-3xl max-w-7xl mx-auto px-6 py-12">
                <div className="grid grid-cols-1 md:grid-cols-3 gap-52 mb-10">
                    <div>
                        <img src={logo} alt="logo" className="w-24 mb-4" />
                        <p className="text-sm text-gray-700 mb-4">
                            Sign up for our newsletter to stay up to date on new
                            features and announcements.
                        </p>
                        <form className="flex gap-2 mb-3">
                            <input
                                type="email"
                                placeholder="Enter your email..."
                                className="flex-1 px-4 py-2 rounded-md border border-gray-300 bg-white text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
                            />
                            <button className="hover:cursor-pointer bg-indigo-600 text-white text-sm px-4 py-2 rounded-md hover:bg-indigo-700 transition">
                                Register
                            </button>
                        </form>
                        <p className="text-xs text-gray-500">
                            By signing up, you agree to our{" "}
                            <a
                                href="#"
                                className="underline hover:text-indigo-600"
                            >
                                Privacy Policy
                            </a>
                            .
                        </p>
                    </div>

                    <div className="flex flex-col gap-2 text-sm text-gray-700">
                        <h4 className="font-semibold text-gray-900 mb-3">
                            Quick Links
                        </h4>
                        <a href="#" className="hover:text-indigo-600">
                            About Us
                        </a>
                        <a href="#" className="hover:text-indigo-600">
                            Pricing
                        </a>
                        <a href="#" className="hover:text-indigo-600">
                            Docs
                        </a>
                        <a href="#" className="hover:text-indigo-600">
                            Blog
                        </a>
                    </div>

                    <div className="text-sm">
                        <h4 className="font-semibold text-gray-900 mb-3">
                            Follow us
                        </h4>
                        <ul className="space-y-3 text-gray-600">
                            <li>
                                <a
                                    href="#"
                                    className="flex items-center gap-2 hover:text-indigo-600"
                                >
                                    📘 Facebook
                                </a>
                            </li>
                            <li>
                                <a
                                    href="#"
                                    className="flex items-center gap-2 hover:text-indigo-600"
                                >
                                    📷 Instagram
                                </a>
                            </li>
                            <li>
                                <a
                                    href="#"
                                    className="flex items-center gap-2 hover:text-indigo-600"
                                >
                                    ❌ X (Twitter)
                                </a>
                            </li>
                            <li>
                                <a
                                    href="#"
                                    className="flex items-center gap-2 hover:text-indigo-600"
                                >
                                    🔗 LinkedIn
                                </a>
                            </li>
                            <li>
                                <a
                                    href="#"
                                    className="flex items-center gap-2 hover:text-indigo-600"
                                >
                                    ▶️ Youtube
                                </a>
                            </li>
                        </ul>
                    </div>
                </div>

                <div className="border-t pt-6 flex flex-col md:flex-row justify-between text-xs text-gray-500">
                    <p>© 2025 FPT. All rights reserved.</p>
                    <div className="flex gap-4 mt-2 md:mt-0">
                        <a href="#" className="hover:underline">
                            Privacy Policy
                        </a>
                        <a href="#" className="hover:underline">
                            Terms of Service
                        </a>
                        <a href="#" className="hover:underline">
                            Cookie Settings
                        </a>
                    </div>
                </div>
            </footer>
        </main>
    );
};

export default HomePage;
