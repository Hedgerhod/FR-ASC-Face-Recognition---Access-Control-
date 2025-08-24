import { FaMoneyBill1Wave } from "react-icons/fa6";
import { IoReload } from "react-icons/io5";

interface IHeaderDashBoard {
    onReload: () => void;
}
const HeaderDashBoard = ({ onReload }: IHeaderDashBoard) => {
    return (
        <div className="bg-white border-b border-gray-200  rounded-xl">
            <div className="max-w-8xl mx-auto px-4 sm:px-6 lg:px-8">
                <div className="flex items-center justify-between h-16">
                    <div className="flex items-center">
                        <FaMoneyBill1Wave className="h-8 w-8 text-green-600 mr-3" />
                        <h1 className="text-2xl font-bold text-gray-900">
                            Payment Statistics Dashboard
                        </h1>
                    </div>
                    <div className="flex items-center space-x-4">
                        <div className="text-sm text-gray-500">
                            Update:{" "}
                            <span className="italic">
                                {new Date().toLocaleString("vi-VN")}
                            </span>
                        </div>
                        <IoReload
                            className="hover:cursor-pointer h-4 w-4"
                            title="Reload Data"
                            onClick={onReload}
                        ></IoReload>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default HeaderDashBoard;
