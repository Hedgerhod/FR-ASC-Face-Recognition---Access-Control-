import type { IInputFormField } from "@/common/InputField";
import { BookLock, Cctv, Pyramid, SwitchCamera } from "lucide-react";

export const formFieldsConfigData: IInputFormField[] = [
    {
        id: "name",
        label: "Name Config",
        type: "text",
        placeholder: "Enter Name Config",
        icon: <Cctv className="absolute left-3 text-gray-400 w-5 h-5" />,
        classNameProps: "col-span-full",
    },
    {
        id: "clientId",
        label: "Client ID",
        type: "text",
        placeholder: "Enter Client ID",
        icon: <Pyramid className="absolute left-3 text-gray-400 w-5 h-5" />,
        classNameProps: "sm:col-span-1",
    },
    {
        id: "clientSecret",
        label: "Client Secret",
        type: "text",
        placeholder: "Enter Client Secret",
        icon: <BookLock className="absolute left-3 text-gray-400 w-5 h-5" />,
        classNameProps: "sm:col-span-1",
    },
];

export const formFieldsDeviceData: IInputFormField[] = [
    {
        id: "tuyaDeviceId",
        label: "Tuya Device Id",
        type: "text",
        placeholder: "Enter Tuya Device Id",
        icon: (
            <SwitchCamera className="absolute left-3 text-gray-400 w-5 h-5" />
        ),
        classNameProps: "col-span-full",
    },
];
