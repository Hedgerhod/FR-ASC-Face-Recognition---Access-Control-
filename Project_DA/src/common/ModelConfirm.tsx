import { FaCircleInfo } from "react-icons/fa6";
import { RiErrorWarningFill } from "react-icons/ri";
import { IoIosCloudDone } from "react-icons/io";
import {
    EModelConfirmStatus,
    type IModelConfirmObjectElement,
    type IModelConfirmProps,
} from "@/types/modelConfirm.type";

const ModelConfirm = ({
    title,
    detail,
    status,
    handleAccessConfirmModel,
    handleCloseConfirmModel,
}: IModelConfirmProps) => {
    const modelConfirmElement: Record<
        EModelConfirmStatus,
        IModelConfirmObjectElement
    > = {
        [EModelConfirmStatus.INFORMATION]: {
            icon: <FaCircleInfo className="text-blue-500 size-6" />,
            styleButton: "bg-blue-500 hover:bg-blue-600",
            ringColor: "ring-blue-200",
            iconBg: "bg-blue-100",
            titleButton: "OK",
        },
        [EModelConfirmStatus.SUCCESS]: {
            icon: <IoIosCloudDone className="text-green-500 size-6" />,
            styleButton: "bg-green-500 hover:bg-green-600",
            ringColor: "ring-green-200",
            iconBg: "bg-green-100",
            titleButton: "Done",
        },
        [EModelConfirmStatus.WARNING]: {
            icon: <RiErrorWarningFill className="text-red-600 size-6" />,
            styleButton: "bg-red-600 hover:bg-red-700",
            ringColor: "ring-red-200",
            iconBg: "bg-red-100",
            titleButton: "Proceed",
        },
    };

    const currentModelConfirm = modelConfirmElement[status];

    return (
        <div
            className="relative z-10 font-[roboto]"
            aria-labelledby="modal-title"
            role="dialog"
            aria-modal="true"
        >
            <div
                className="fixed inset-0 bg-black/30 transition-opacity"
                aria-hidden="true"
            ></div>

            <div className="fixed inset-0 z-10 w-screen overflow-y-auto">
                <div className="flex min-h-full items-end justify-center p-4 text-center sm:items-center sm:p-0">
                    <div
                        className={`relative transform overflow-hidden rounded-lg bg-white text-left shadow-xl transition-all sm:my-8 sm:w-full sm:max-w-lg ring-2 ${currentModelConfirm.ringColor}`}
                    >
                        <div className="bg-white px-6 pt-5 pb-4 sm:p-6 sm:pb-4">
                            <div className="sm:flex sm:items-start">
                                <div
                                    className={`mx-auto flex size-12 shrink-0 items-center justify-center rounded-full ${currentModelConfirm.iconBg} sm:mx-0 sm:size-10`}
                                >
                                    {currentModelConfirm.icon}
                                </div>
                                <div className="mt-3 text-center sm:mt-0 sm:ml-4 sm:text-left">
                                    <h3
                                        className="text-lg font-semibold text-gray-900"
                                        id="modal-title"
                                    >
                                        {title}
                                    </h3>
                                    <div className="mt-2">
                                        <p className="text-sm text-gray-600 leading-relaxed">
                                            {detail}
                                        </p>
                                    </div>
                                </div>
                            </div>
                        </div>
                        <div className="bg-gray-50 px-4 py-3 sm:flex sm:flex-row-reverse sm:px-6">
                            <button
                                type="button"
                                onClick={handleAccessConfirmModel}
                                className={`inline-flex w-full justify-center rounded-md px-4 py-2 text-sm font-semibold text-white shadow-sm ${currentModelConfirm.styleButton} sm:ml-3 sm:w-auto hover:cursor-pointer`}
                            >
                                {currentModelConfirm.titleButton}
                            </button>
                            <button
                                type="button"
                                onClick={handleCloseConfirmModel}
                                className="mt-3 inline-flex w-full justify-center rounded-md bg-white px-4 py-2 text-sm font-semibold text-gray-900 shadow-sm ring-1 ring-gray-300 hover:bg-gray-100 sm:mt-0 sm:w-auto hover:cursor-pointer"
                            >
                                Cancel
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default ModelConfirm;
