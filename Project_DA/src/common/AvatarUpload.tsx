import type { ChangeEvent } from "react";
import { FaExclamationCircle, FaCloudUploadAlt } from "react-icons/fa";

interface IAvatarUploadProps {
    error?: string;
    id: string;
    value?: File;
    onChangeAvatar: (file: File) => void;
    avatarURL: string;
}

const AvatarUpload = ({
    onChangeAvatar,
    avatarURL,
    error,
    id,
}: IAvatarUploadProps) => {
    const handleChangeImg = (e: ChangeEvent<HTMLInputElement>) => {
        const file = e.target.files?.[0];
        if (file) onChangeAvatar(file);
    };

    return (
        <div className="flex flex-col items-center gap-3">
            <input
                type="file"
                id={id}
                name={id}
                title="avatarUpload"
                accept="image/*"
                className="hidden"
                onChange={handleChangeImg}
            />

            <label
                htmlFor={id}
                className={`group relative flex flex-col items-center justify-center w-32 h-32 rounded-full cursor-pointer transition-all ${
                    error
                        ? "ring-2 ring-red-400"
                        : "hover:ring-2 hover:ring-indigo-400"
                }`}
            >
                <div
                    className={`w-full h-full rounded-full overflow-hidden border-2 ${
                        error
                            ? "border-red-300"
                            : "border-solid border-indigo-100"
                    }`}
                >
                    <img
                        src={avatarURL}
                        alt="avatar"
                        className="w-full h-full object-cover"
                    />
                </div>

                <div
                    className={`absolute inset-0 flex flex-col items-center justify-center gap-1 rounded-full bg-black/30 group-hover:opacity-100 transition-opacity ${
                        error ? "!bg-red-500/20 !opacity-100" : ""
                    }`}
                >
                    <FaCloudUploadAlt
                        className={`text-xl text-white ${
                            error ? "text-red-500" : ""
                        }`}
                    />
                    <span
                        className={`text-xs font-medium text-white${
                            error ? "text-red-600" : ""
                        }`}
                    >
                        Change Photo
                    </span>
                </div>

                {error && (
                    <div className="absolute -top-2 -right-2 bg-red-500 text-white rounded-full p-1">
                        <FaExclamationCircle className="text-xs" />
                    </div>
                )}
            </label>

            <div className="text-center">
                <p className={`text-sm text-gray-600`}>
                    <span className="font-medium">Click to upload</span> or drag
                    and drop
                </p>
                <p className={`text-xs mt-1 text-gray-400`}>
                    SVG, PNG, JPG or GIF (max. 400x400px)
                </p>
            </div>

            {error && (
                <div className="mt-2 px-3 py-2 bg-red-50 rounded-lg text-center animate-fade-in">
                    <p className="text-red-600 text-sm flex items-center justify-center gap-1">
                        <FaExclamationCircle className="flex-shrink-0" />
                        {error}
                    </p>
                </div>
            )}
        </div>
    );
};

export default AvatarUpload;
