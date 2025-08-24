import { handleRegisterSalerThunk } from "@/pages/AdminPage/Admin.thunk";
import type { AppDispatch } from "@/store/store";
import React, { useState } from "react";
import { useDispatch } from "react-redux";
import { toast } from "react-toastify";

interface RegisterSalerModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSuccess: () => void;
}

const RegisterSalerModal: React.FC<RegisterSalerModalProps> = ({
  isOpen,
  onClose,
  onSuccess,
}) => {
  const dispatch = useDispatch<AppDispatch>();
  const [formData, setFormData] = useState({
    email: "",
    fullName: "",
  });
  const [errors, setErrors] = useState<Record<string, string>>({});
  const [isBackdropMouseDown, setIsBackdropMouseDown] = useState(false);

  const handleClose = () => {
    setFormData({ email: "", fullName: "" });
    setErrors({});
    onClose();
  };

  const handleInputChange = (field: keyof typeof formData, value: string) => {
    setFormData((prev) => ({ ...prev, [field]: value }));
    if (errors[field]) {
      setErrors((prev) => ({ ...prev, [field]: "" }));
    }
  };

  const validateForm = (): boolean => {
    const newErrors: Record<string, string> = {};
    if (!formData.email.trim()) newErrors.email = "Email is required";
    else if (!/\S+@\S+\.\S+/.test(formData.email))
      newErrors.email = "Invalid email";
    if (!formData.fullName.trim()) newErrors.fullName = "Full name is required";
    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = async () => {
    if (!validateForm()) return;
    try {
      await dispatch(handleRegisterSalerThunk(formData)).unwrap();
      toast.success("Seller registered successfully. Username and password sent to email.");
      setFormData({ email: "", fullName: "" }); // Reset form
      setErrors({}); // Clear errors
      onSuccess();
    } catch (err: unknown) {
      const apiMsg =
        (typeof err === "object" &&
          err &&
          "err" in err &&
          (err as { err?: { general?: string[] } }).err?.general?.[0]) ||
        (typeof err === "object" &&
          err &&
          "message" in err &&
          (err as { message: string }).message) ||
        "Error registering seller";
      toast.error(apiMsg);
    }
  };

  if (!isOpen) return null;

  return (
    <div
      className="fixed inset-0 backdrop-blur-sm flex items-center justify-center z-50 outline-none"
      tabIndex={-1}
      onMouseDown={(e) => {
        if (e.target === e.currentTarget) setIsBackdropMouseDown(true);
        else setIsBackdropMouseDown(false);
      }}
      onMouseUp={(e) => {
        if (e.target === e.currentTarget && isBackdropMouseDown) handleClose();
        setIsBackdropMouseDown(false);
      }}
    >
      <div className="bg-white rounded-lg shadow-xl transform transition-all sm:max-w-lg w-full p-6 relative">
        <button
          className="absolute top-2 right-2 text-gray-400 hover:text-gray-700 text-xl font-bold"
          onClick={handleClose}
          aria-label="Close"
        >
          ×
        </button>
        <h3
          className="text-lg leading-6 font-medium text-gray-900 mb-6 text-center outline-none select-none"
          tabIndex={-1}
        >
          Register New Seller
        </h3>
        <div className="space-y-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Full Name *
            </label>
            <input
              type="text"
              value={formData.fullName}
              onChange={(e) => handleInputChange("fullName", e.target.value)}
              className={`w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 ${
                errors.fullName
                  ? "border-red-500 focus:ring-red-500"
                  : "border-gray-300 focus:ring-blue-500"
              }`}
            />
            {errors.fullName && (
              <p className="mt-1 text-sm text-red-600">{errors.fullName}</p>
            )}
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Email *
            </label>
            <input
              type="email"
              value={formData.email}
              onChange={(e) => handleInputChange("email", e.target.value)}
              className={`w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 ${
                errors.email
                  ? "border-red-500 focus:ring-red-500"
                  : "border-gray-300 focus:ring-blue-500"
              }`}
            />
            {errors.email && (
              <p className="mt-1 text-sm text-red-600">{errors.email}</p>
            )}
          </div>
          <div className="text-sm text-gray-600 bg-gray-50 p-3 rounded-lg">
            <p><strong>Note:</strong> Username and password will be automatically generated:</p>
            <ul className="mt-2 space-y-1">
              <li>• Username: Generated from email address</li>
              <li>• Password: Random secure password will be sent via email</li>
            </ul>
          </div>
        </div>
        <div className="mt-6 flex justify-end space-x-2">
          <button
            onClick={handleClose}
            className="px-4 py-2 bg-gray-300 text-gray-700 rounded hover:bg-gray-400 order-1"
          >
            Cancel
          </button>
          <button
            onClick={handleSubmit}
            className="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700 order-2"
          >
            Register
          </button>
        </div>
      </div>
    </div>
  );
};

export default RegisterSalerModal;
