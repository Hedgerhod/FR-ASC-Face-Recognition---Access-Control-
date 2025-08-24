import { useState, useEffect } from "react";
import { banner_login } from "@/assets/images";

const slides = [
    {
        title: "Smarter Access Control",
        subtitle: "Powered by AI",
        description:
            "Seamless, secure, and AI-powered facial recognition access management.",
        image: banner_login,
    },
    {
        title: "Real-Time Monitoring",
        subtitle: "Always in Control",
        description:
            "Stay updated with live access logs and intelligent notifications.",
        image: banner_login,
    },
    {
        title: "Next-Gen Identity",
        subtitle: "Frictionless Access",
        description:
            "Boost efficiency and security with cutting-edge smart verification.",
        image: banner_login,
    },
];

const Carousel = () => {
    const [index, setIndex] = useState(0);

    useEffect(() => {
        const interval = setInterval(
            () => setIndex((prev) => (prev + 1) % slides.length),
            5000
        );
        return () => clearInterval(interval);
    }, []);

    return (
        <div className="w-full max-w-md text-left transition-all duration-700 ease-in-out text-white">
            <div className="mb-6">
                <h3 className="text-2xl md:text-3xl font-bold leading-snug tracking-tight mb-2">
                    {slides[index].title}
                </h3>
                <p className="text-cyan-300 font-semibold text-lg mb-3 tracking-wide">
                    {slides[index].subtitle}
                </p>
                <p className="text-white/90 text-sm md:text-base leading-relaxed">
                    {slides[index].description}
                </p>
            </div>

            <div className="relative mt-6 group transition-all duration-300">
                <div className="absolute inset-0 bg-black/30 rounded-2xl z-10 group-hover:bg-black/10 transition-all"></div>
                <img
                    src={slides[index].image}
                    alt="Slide visual"
                    className="w-full max-w-[320px] mx-auto rounded-2xl border border-white/20 shadow-xl transition duration-300 group-hover:scale-105"
                />
                <div className="absolute -bottom-8 left-1/2 -translate-x-1/2 text-xs text-white/60 italic z-20">
                    Visualizing Smart Identity
                </div>
            </div>

            <div className="mt-8 flex justify-center gap-2">
                {slides.map((_, i) => (
                    <span
                        key={i}
                        onClick={() => setIndex(i)}
                        className={`w-3 h-3 rounded-full cursor-pointer transition-all duration-300 ${
                            i === index
                                ? "bg-cyan-300 shadow-md"
                                : "bg-white/30 hover:bg-white/50"
                        }`}
                    ></span>
                ))}
            </div>
        </div>
    );
};

export default Carousel;
