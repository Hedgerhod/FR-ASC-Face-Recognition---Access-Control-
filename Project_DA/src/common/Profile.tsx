import defaultAvatar from "@/assets/img/defaul_avtar.jpg";
import { useProfileValidation } from "@/hooks/useProfileValidation";
import { selectLoading, selectProfile } from "@/pages/Auth/Auth.slice";
import {
    handleGetDataProfileThunk,
    handleUpdateProfileThunk,
} from "@/pages/Auth/Auth.thunk";
import type { AppDispatch } from "@/store/store";
import {
    Building,
    CheckCircle,
    Edit3,
    Mail,
    MapPin,
    Phone,
    Save,
    Shield,
    User,
    X,
} from "lucide-react";
import { useEffect, useState } from "react";
import { useDispatch, useSelector } from "react-redux";
import { toast } from "react-toastify";
import Loading from "./Loading";
import ContactPage from "@/components/customer/ContactsCustomer/ContactPage";

const Profile = () => {
    const dispatch = useDispatch<AppDispatch>();
    const userData = useSelector(selectProfile);
    const isLoading = useSelector(selectLoading);
    const [isEditing, setIsEditing] = useState(false);
    const [formData, setFormData] = useState({
        fullName: "",
        email: "",
        companyName: "",
        representativeName: "",
        customerEmail: "",
        phone: "",
        address: "",
    });

    // Use the custom validation hook
    const { errors, validateForm, clearFieldError, clearErrors } =
        useProfileValidation({ formData });

    useEffect(() => {
        dispatch(handleGetDataProfileThunk());
    }, [dispatch]);

    useEffect(() => {
        if (userData) {
            setFormData({
                fullName: userData.fullName || "",
                email: userData.email || "",
                companyName: userData.companyName || "",
                representativeName: userData.representativeName || "",
                customerEmail: userData.customerEmail || "",
                phone: userData.phone || "",
                address: userData.address || "",
            });
        }
    }, [userData]);

    const handleInputChange = (field: string, value: string) => {
        console.log(`Updating ${field}:`, value);
        setFormData((prev) => ({
            ...prev,
            [field]: value,
        }));

        // Clear error for this field when user starts typing
        if (errors[field]) {
            clearFieldError(field);
        }
    };

    const handleEditClick = () => {
        console.log("Edit button clicked, current formData:", formData);
        console.log("Current userData:", userData);
        // Ensure form data is up to date before entering edit mode
        if (userData) {
            setFormData({
                fullName: userData.fullName || "",
                email: userData.email || "",
                companyName: userData.companyName || "",
                representativeName: userData.representativeName || "",
                customerEmail: userData.customerEmail || "",
                phone: userData.phone || "",
                address: userData.address || "",
            });
        }
        setIsEditing(true);
    };

    const handleSave = async () => {
        // Validate form before saving
        if (!validateForm()) {
            toast.error("Please fix the validation errors before saving");
            return;
        }

        try {
            const result = await dispatch(
                handleUpdateProfileThunk(formData)
            ).unwrap();
            result.match({
                ok: () => {
                    toast.success("Profile updated successfully!");
                    setIsEditing(false);
                    clearErrors(); // Clear any remaining errors
                },
                err: () => {
                    toast.error("Failed to update profile");
                },
            });
        } catch {
            toast.error("An error occurred while updating profile");
        }
    };

    const handleCancel = () => {
        setFormData({
            fullName: userData?.fullName || "",
            email: userData?.email || "",
            companyName: userData?.companyName || "",
            representativeName: userData?.representativeName || "",
            customerEmail: userData?.customerEmail || "",
            phone: userData?.phone || "",
            address: userData?.address || "",
        });
        clearErrors(); // Clear validation errors
        setIsEditing(false);
    };

    if (isLoading) {
        return <Loading />;
    }

    return (
        <div className="flex-1 p-4 md:p-6 lg:p-10 bg-gradient-to-br from-indigo-50 to-white overflow-auto font-[roboto]">
            <div className="max-w-7xl mx-auto">
                <div className="grid grid-cols-1 xl:grid-cols-3 gap-6 lg:gap-8">
                    <div className="xl:col-span-2">
                        <div className="bg-white rounded-2xl shadow-lg overflow-hidden relative">
                            {/* Edit button in top-right corner */}
                            <div className="absolute top-4 right-4 z-20 pointer-events-auto">
                                {isEditing ? (
                                    <div className="flex gap-2">
                                        <button
                                            onClick={handleSave}
                                            className="bg-green-600 hover:bg-green-700 text-white px-3 py-2 rounded-lg flex items-center gap-2 transition text-sm font-medium shadow-lg"
                                        >
                                            <Save className="w-4 h-4" />
                                            Save
                                        </button>
                                        <button
                                            onClick={handleCancel}
                                            className="bg-gray-600 hover:bg-gray-700 text-white px-3 py-2 rounded-lg flex items-center gap-2 transition text-sm font-medium shadow-lg"
                                        >
                                            <X className="w-4 h-4" />
                                            Cancel
                                        </button>
                                    </div>
                                ) : (
                                    <button
                                        onClick={handleEditClick}
                                        className="bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded-lg flex items-center gap-2 transition text-sm font-medium shadow-lg hover:shadow-xl transform hover:scale-105"
                                    >
                                        <Edit3 className="w-4 h-4" />
                                        Edit Profile
                                    </button>
                                )}
                            </div>

                            <div className="relative bg-gradient-to-r from-blue-600 to-purple-600 p-6 md:p-8 text-white">
                                <div className="flex flex-col sm:flex-row items-start gap-4 sm:gap-6">
                                    <div className="w-20 h-20 sm:w-24 sm:h-24 bg-white bg-opacity-20 rounded-full flex items-center justify-center backdrop-blur-sm flex-shrink-0">
                                        <img
                                            src={defaultAvatar}
                                            alt="avt"
                                            className="rounded-3xl w-full h-full object-cover"
                                        />
                                    </div>
                                    <div className="flex-1 min-w-0">
                                        <div className="flex flex-col sm:flex-row sm:items-start sm:justify-between gap-4">
                                            <div className="flex-1 min-w-0">
                                                <h2 className="text-xl sm:text-2xl font-bold mb-1 truncate">
                                                    {isEditing ? (
                                                        <div>
                                                            <input
                                                                type="text"
                                                                value={
                                                                    formData.fullName
                                                                }
                                                                onChange={(e) =>
                                                                    handleInputChange(
                                                                        "fullName",
                                                                        e.target
                                                                            .value
                                                                    )
                                                                }
                                                                className={`bg-white bg-opacity-20 rounded px-2 py-1 text-gray-900 placeholder-gray-600 placeholder-opacity-70 w-48 sm:w-64 ${
                                                                    errors.fullName
                                                                        ? "border-2 border-red-500"
                                                                        : ""
                                                                }`}
                                                                placeholder="Enter full name"
                                                            />
                                                            {errors.fullName && (
                                                                <div className="flex items-center gap-1 mt-1">
                                                                    <X className="w-4 h-4 text-red-500" />
                                                                    <span className="text-red-200 text-xs">
                                                                        {
                                                                            errors.fullName
                                                                        }
                                                                    </span>
                                                                </div>
                                                            )}
                                                        </div>
                                                    ) : (
                                                        userData?.fullName ||
                                                        "nguyettta"
                                                    )}
                                                </h2>
                                                <p className="text-blue-100 mb-2 truncate">
                                                    @
                                                    {userData?.username ||
                                                        "anh nguyet"}
                                                </p>
                                                <div className="flex flex-wrap gap-2">
                                                    <span className="inline-flex items-center gap-1 px-2 py-1 bg-green-500 bg-opacity-20 rounded-full text-xs">
                                                        <CheckCircle className="w-3 h-3" />
                                                        Active
                                                    </span>
                                                    <span className="inline-flex items-center gap-1 px-2 py-1 bg-green-500 bg-opacity-20 rounded-full text-xs">
                                                        <CheckCircle className="w-3 h-3" />
                                                        Verified
                                                    </span>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>

                            <div className="p-8">
                                <h4 className="text-lg font-semibold text-gray-900 mb-6">
                                    Personal Information
                                </h4>
                                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                                    <div className="flex items-center gap-3 p-4 bg-gray-50 rounded-lg">
                                        <Mail className="w-5 h-5 text-blue-600" />
                                        <div className="flex-1">
                                            <p className="text-sm text-gray-500">
                                                Email Address
                                            </p>
                                            {isEditing ? (
                                                <div>
                                                    <input
                                                        type="email"
                                                        value={formData.email}
                                                        onChange={(e) =>
                                                            handleInputChange(
                                                                "email",
                                                                e.target.value
                                                            )
                                                        }
                                                        className={`w-full mt-1 px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 ${
                                                            errors.email
                                                                ? "border-red-500 focus:ring-red-500"
                                                                : "border-gray-300"
                                                        }`}
                                                        placeholder="Enter email"
                                                    />
                                                    {errors.email && (
                                                        <div className="flex items-center gap-1 mt-1">
                                                            <X className="w-4 h-4 text-red-500" />
                                                            <span className="text-red-500 text-xs">
                                                                {errors.email}
                                                            </span>
                                                        </div>
                                                    )}
                                                </div>
                                            ) : (
                                                <p className="font-medium text-gray-900">
                                                    {userData?.email}
                                                </p>
                                            )}
                                        </div>
                                    </div>
                                    <div className="flex items-center gap-3 p-4 bg-gray-50 rounded-lg">
                                        <Phone className="w-5 h-5 text-blue-600" />
                                        <div className="flex-1">
                                            <p className="text-sm text-gray-500">
                                                Phone Number
                                            </p>
                                            {isEditing ? (
                                                <div>
                                                    <input
                                                        type="tel"
                                                        value={formData.phone}
                                                        onChange={(e) =>
                                                            handleInputChange(
                                                                "phone",
                                                                e.target.value
                                                            )
                                                        }
                                                        className={`w-full mt-1 px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 ${
                                                            errors.phone
                                                                ? "border-red-500 focus:ring-red-500"
                                                                : "border-gray-300"
                                                        }`}
                                                        placeholder="Enter phone number"
                                                    />
                                                    {errors.phone && (
                                                        <div className="flex items-center gap-1 mt-1">
                                                            <X className="w-4 h-4 text-red-500" />
                                                            <span className="text-red-500 text-xs">
                                                                {errors.phone}
                                                            </span>
                                                        </div>
                                                    )}
                                                </div>
                                            ) : (
                                                <p className="font-medium text-gray-900">
                                                    {userData?.phone || "None"}
                                                </p>
                                            )}
                                        </div>
                                    </div>
                                    <div className="flex items-center gap-3 p-4 bg-gray-50 rounded-lg">
                                        <MapPin className="w-5 h-5 text-blue-600" />
                                        <div className="flex-1">
                                            <p className="text-sm text-gray-500">
                                                Address
                                            </p>
                                            {isEditing ? (
                                                <div>
                                                    <input
                                                        type="text"
                                                        value={formData.address}
                                                        onChange={(e) =>
                                                            handleInputChange(
                                                                "address",
                                                                e.target.value
                                                            )
                                                        }
                                                        className={`w-full mt-1 px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 ${
                                                            errors.address
                                                                ? "border-red-500 focus:ring-red-500"
                                                                : "border-gray-300"
                                                        }`}
                                                        placeholder="Enter address"
                                                    />
                                                    {errors.address && (
                                                        <div className="flex items-center gap-1 mt-1">
                                                            <X className="w-4 h-4 text-red-500" />
                                                            <span className="text-red-500 text-xs">
                                                                {errors.address}
                                                            </span>
                                                        </div>
                                                    )}
                                                </div>
                                            ) : (
                                                <p className="font-medium text-gray-900">
                                                    {userData?.address ||
                                                        "None"}
                                                </p>
                                            )}
                                        </div>
                                    </div>
                                    <div className="flex items-center gap-3 p-4 bg-gray-50 rounded-lg">
                                        <Shield className="w-5 h-5 text-blue-600" />
                                        <div>
                                            <p className="text-sm text-gray-500">
                                                Role
                                            </p>
                                            <span className="inline-flex items-center px-2 py-1 bg-blue-100 text-blue-800 text-xs font-medium rounded-full">
                                                {userData?.roleName}
                                            </span>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                        <ContactPage
                            data={userData.customerContacts}
                        ></ContactPage>
                    </div>

                    <div className="space-y-6">
                        <div className="bg-white rounded-2xl shadow-lg p-6">
                            <h4 className="text-lg font-semibold text-gray-900 mb-4">
                                Company Information
                            </h4>
                            <div className="space-y-4">
                                <div className="flex items-center gap-3 p-3 bg-gray-50 rounded-lg">
                                    <Building className="w-5 h-5 text-blue-600" />
                                    <div className="flex-1">
                                        <p className="text-sm text-gray-500">
                                            Company
                                        </p>
                                        {isEditing ? (
                                            <div>
                                                <input
                                                    type="text"
                                                    value={formData.companyName}
                                                    onChange={(e) =>
                                                        handleInputChange(
                                                            "companyName",
                                                            e.target.value
                                                        )
                                                    }
                                                    className={`w-full mt-1 px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 ${
                                                        errors.companyName
                                                            ? "border-red-500 focus:ring-red-500"
                                                            : "border-gray-300"
                                                    }`}
                                                    placeholder="Enter company name"
                                                />
                                                {errors.companyName && (
                                                    <div className="flex items-center gap-1 mt-1">
                                                        <X className="w-4 h-4 text-red-500" />
                                                        <span className="text-red-500 text-xs">
                                                            {errors.companyName}
                                                        </span>
                                                    </div>
                                                )}
                                            </div>
                                        ) : (
                                            <p className="font-medium text-gray-900">
                                                {userData?.companyName ||
                                                    "None"}
                                            </p>
                                        )}
                                    </div>
                                </div>
                                <div className="flex items-center gap-3 p-3 bg-gray-50 rounded-lg">
                                    <User className="w-5 h-5 text-blue-600" />
                                    <div className="flex-1">
                                        <p className="text-sm text-gray-500">
                                            Representative
                                        </p>
                                        {isEditing ? (
                                            <div>
                                                <input
                                                    type="text"
                                                    value={
                                                        formData.representativeName
                                                    }
                                                    onChange={(e) =>
                                                        handleInputChange(
                                                            "representativeName",
                                                            e.target.value
                                                        )
                                                    }
                                                    className={`w-full mt-1 px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 ${
                                                        errors.representativeName
                                                            ? "border-red-500 focus:ring-red-500"
                                                            : "border-gray-300"
                                                    }`}
                                                    placeholder="Enter representative name"
                                                />
                                                {errors.representativeName && (
                                                    <div className="flex items-center gap-1 mt-1">
                                                        <X className="w-4 h-4 text-red-500" />
                                                        <span className="text-red-500 text-xs">
                                                            {
                                                                errors.representativeName
                                                            }
                                                        </span>
                                                    </div>
                                                )}
                                            </div>
                                        ) : (
                                            <p className="font-medium text-gray-900">
                                                {userData?.representativeName ||
                                                    "None"}
                                            </p>
                                        )}
                                    </div>
                                </div>
                            </div>
                        </div>

                        <div className="bg-white rounded-2xl shadow-lg p-6">
                            <h4 className="text-lg font-semibold text-gray-900 mb-4">
                                Account Timeline
                            </h4>
                            <div className="space-y-3">
                                <div className="flex items-center gap-3">
                                    <div className="w-2 h-2 bg-green-500 rounded-full"></div>
                                    <div>
                                        <p className="text-sm font-medium text-gray-900">
                                            Account Created
                                        </p>
                                        <p className="text-xs text-gray-500">
                                            {userData?.createdAt
                                                ? String(userData.createdAt)
                                                : "N/A"}
                                        </p>
                                    </div>
                                </div>
                                <div className="flex items-center gap-3">
                                    <div className="w-2 h-2 bg-blue-500 rounded-full"></div>
                                    <div>
                                        <p className="text-sm font-medium text-gray-900">
                                            Last Updated
                                        </p>
                                        <p className="text-xs text-gray-500">
                                            {userData?.updatedAt
                                                ? String(userData.updatedAt)
                                                : "N/A"}
                                        </p>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <div className="bg-white rounded-2xl shadow-lg p-6">
                            <h4 className="text-lg font-semibold text-gray-900 mb-4">
                                Quick Stats
                            </h4>
                            <div className="space-y-3">
                                <div className="flex items-center justify-between">
                                    <span className="text-sm text-gray-600">
                                        Additional Contacts
                                    </span>
                                    <span className="text-sm font-medium text-gray-900">
                                        {userData?.customerContacts?.length ||
                                            0}
                                    </span>
                                </div>
                                <div className="flex items-center justify-between">
                                    <span className="text-sm text-gray-600">
                                        Email Status
                                    </span>
                                    <span
                                        className={`text-xs px-2 py-1 rounded-full ${
                                            userData?.emailVerified
                                                ? "bg-green-100 text-green-800"
                                                : "bg-red-100 text-red-800"
                                        }`}
                                    >
                                        {userData?.emailVerified
                                            ? "Verified"
                                            : "Unverified"}
                                    </span>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default Profile;
