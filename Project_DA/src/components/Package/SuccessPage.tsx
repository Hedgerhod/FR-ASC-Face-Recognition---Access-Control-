import { FaCheckCircle, FaEnvelope, FaArrowRight } from "react-icons/fa";
import { useNavigate } from "react-router-dom";
import { motion } from "framer-motion";
import Confetti from "react-confetti";
import { useEffect, useState } from "react";

const SuccessPage = () => {
  const navigate = useNavigate();
  const [windowSize, setWindowSize] = useState({
    width: window.innerWidth,
    height: window.innerHeight,
  });
  const [showConfetti, setShowConfetti] = useState<boolean>(true);

  useEffect(() => {
    const handleResize = () => {
      setWindowSize({
        width: window.innerWidth,
        height: window.innerHeight,
      });
    };

    window.addEventListener("resize", handleResize);
    return () => window.removeEventListener("resize", handleResize);
  }, []);

  useEffect(() => {
    const timer = setTimeout(() => {
      setShowConfetti(false);
    }, 5000);

    return () => clearTimeout(timer);
  }, []);

  return (
    <div className="flex items-center justify-center bg-gradient-to-br from-blue-50 to-green-50 px-4 py-10">
      {showConfetti && (
        <Confetti
          width={windowSize.width}
          height={windowSize.height}
          recycle={false}
          numberOfPieces={500}
        />
      )}

      <motion.div
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.8 }}
        className="w-full max-w-md bg-white rounded-xl shadow-2xl overflow-hidden"
      >
        <div className="p-8 text-center">
          <motion.div
            initial={{ scale: 0 }}
            animate={{ scale: 1 }}
            transition={{
              type: "spring",
              stiffness: 200,
              damping: 15,
            }}
            className="inline-block mb-6"
          >
            <div className="relative">
              <FaCheckCircle className="w-20 h-20 text-green-500" />
              <div className="absolute inset-0 bg-green-100 rounded-full opacity-0 animate-ping-slow" />
            </div>
          </motion.div>

          <h1 className="text-3xl font-bold text-gray-800 mb-4">
            Package Purchased Successfully!
          </h1>

          <p className="text-gray-600 mb-6">Thank you for using our service.</p>

          <div className="bg-blue-50 rounded-lg p-4 mb-6 text-left flex items-start">
            <FaEnvelope className="text-blue-500 mt-1 mr-3 flex-shrink-0" />
            <div>
              <p className="font-medium text-gray-800">Package Details</p>
              <p className="text-sm text-gray-600">
                Have been sent to your email address.
              </p>
            </div>
          </div>

          <motion.button
            whileHover={{ scale: 1.02 }}
            whileTap={{ scale: 0.98 }}
            onClick={() => navigate("/customer/payment-history")}
            className="hover:cursor-pointer w-full bg-gradient-to-r from-blue-500 to-blue-600 text-white px-6 py-3 rounded-lg font-medium flex items-center justify-center space-x-2"
          >
            <span>Go to Payment History</span>
            <FaArrowRight className="w-4 h-4" />
          </motion.button>
        </div>

        <div className="bg-gray-50 px-8 py-4 text-center border-t border-gray-200">
          <p className="text-sm text-gray-500">
            Need help?{" "}
            <span className="text-blue-500 cursor-pointer">Contact us</span>
          </p>
        </div>
      </motion.div>
    </div>
  );
};

export default SuccessPage;
