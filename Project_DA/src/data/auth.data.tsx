import type { IInputFormField } from "@/common/InputField";
import type {
    IDataProfile,
    IFormLogin,
    IFormRegister,
} from "@/types/auth.type";
import { Phone } from "lucide-react";
import {
    FaBuilding,
    FaEnvelope,
    FaLock,
    FaMapMarkerAlt,
    FaPhone,
    FaUser,
} from "react-icons/fa";
import { MdEmail, MdOutlineMapsHomeWork } from "react-icons/md";

export const dataFormLoginDefault: IFormLogin = {
    username: "",
    password: "",
};

export const formRegisterStep2: IInputFormField[] = [
    {
        id: "username",
        label: "Username*",
        classNameProps: "col-span-1",
        icon: (
            <FaUser className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
        ),
        placeholder: "Username",
        type: "text",
    },
    {
        id: "companyName",
        label: "Company Name",
        classNameProps: "col-span-1",
        icon: (
            <FaBuilding className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
        ),
        placeholder: "Company name",
        type: "text",
    },
    {
        id: "password",
        label: "Password*",
        classNameProps: "col-span-1",
        icon: (
            <FaLock className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
        ),
        placeholder: "Create password",
        type: "password",
    },
    {
        id: "confirmPassword",
        label: "Confirm Password*",
        classNameProps: "col-span-1",
        icon: (
            <FaLock className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
        ),
        placeholder: "Confirm password",
        type: "password",
    },
    {
        id: "representativeName",
        label: "Representative Name",
        classNameProps: "col-span-1",
        icon: (
            <MdOutlineMapsHomeWork className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
        ),
        placeholder: "Representative name",
        type: "text",
    },
    {
        id: "address",
        label: "Address",
        classNameProps: "col-span-1 sm:col-span-2",
        icon: (
            <FaMapMarkerAlt className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
        ),
        placeholder: "Address",
        type: "text",
    },
];

export const initDataFormRegister: IFormRegister = {
    username: "",
    password: "",
    email: "",
    fullName: "",
    companyName: "",
    address: "",
    phone: "",
    representativeName: "",
    confirmPassword: "",
};

export const formRegisterStep1: IInputFormField[] = [
    {
        id: "fullName",
        label: "Full name*",
        classNameProps: "",
        icon: (
            <FaUser className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
        ),
        placeholder: "Enter your name",
        type: "text",
    },
    {
        id: "email",
        label: "Email*",
        classNameProps: "",
        icon: (
            <FaEnvelope className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
        ),
        placeholder: "example@domain.com",
        type: "email",
    },
    {
        id: "phone",
        label: "Phone number*",
        classNameProps: "",
        icon: (
            <FaPhone className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
        ),
        placeholder: "09xxxxxxxx",
        type: "tel",
    },
];

export const InitDataProfile: IDataProfile = {
    userId: "",
    username: "",
    fullName: "",
    email: "",
    isActive: true,
    emailVerified: true,
    createdAt: new Date(),
    updatedAt: new Date(),
    roleName: "",
    customerId: 3,
    companyName: "",
    representativeName: "",
    customerEmail: "@fpt.edu.vn",
    phone: "",
    address: " Thất, Hà Nội",
    customerActive: true,
    customerCreatedAt: new Date(),
    customerUpdatedAt: new Date(),
    customerContacts: [
        {
            id: 1,
            customerId: 3,
            contactName: null,
            contactEmail: "anhlvhe1789@fpt.edu.vn",
            contactPhone: "0123456789",
            position: null,
            createdAt: new Date(),
            updatedAt: new Date(),
        },
    ],
};

export const formFieldsAddEditContact: IInputFormField[] = [
    {
        id: "contactEmail",
        label: "Contact Email",
        type: "text",
        placeholder: "SEP@gmail.com....",
        icon: <MdEmail className="absolute left-3 top-2  text-gray-400 h-5" />,
        classNameProps: "sm:col-span-1",
    },
    {
        id: "contactPhone",
        label: "Contact Phone",
        type: "text",
        placeholder: "01123...",
        icon: <Phone className="absolute left-3 top-2 text-gray-400 h-5" />,
        classNameProps: "sm:col-span-1",
    },
];
