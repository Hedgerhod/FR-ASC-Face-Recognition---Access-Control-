import { MoonLoader } from "react-spinners";

interface ILoadingProps {
    classNameProps?: string;
    backdropBlur?: boolean;
}

const Loading = ({
    classNameProps = "",
    backdropBlur = true,
}: ILoadingProps) => {
    return (
        <div
            className={`fixed inset-0 flex justify-center items-center z-50 ${
                backdropBlur
                    ? "backdrop-blur-[1px] bg-gray-100/10"
                    : "bg-transparent"
            } ${classNameProps}`}
        >
            <MoonLoader color="#4F46E5" size={60} />
        </div>
    );
};

export default Loading;
