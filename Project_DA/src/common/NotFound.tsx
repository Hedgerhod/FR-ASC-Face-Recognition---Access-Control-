import { img_not_found } from "@/assets/images";
import { useNavigate } from "react-router-dom";

const NotFound = () => {
    const navigate = useNavigate();

    return (
        <div className="w-screen h-screen flex flex-col justify-center items-center text-center bg-[#f9fafb] px-4">
            <img
                src={img_not_found}
                alt="Page not found"
                className=" mb-6 w-2/5"
            />
            <h1 className="text-3xl md:text-4xl font-bold text-gray-800 mb-2">
                Oh no! We lost this page
            </h1>
            <p className="text-gray-500 text-sm md:text-base max-w-md mb-6">
                We searched everywhere but couldn’t find what you’re looking
                for. Let’s get you back home.
            </p>
            <button
                onClick={() => navigate(-1)}
                className="bg-indigo-600 text-white font-semibold px-6 py-2 rounded-lg hover:bg-indigo-700 transition shadow hover:cursor-pointer"
            >
                Back to Homepage
            </button>
        </div>
    );
};

export default NotFound;
