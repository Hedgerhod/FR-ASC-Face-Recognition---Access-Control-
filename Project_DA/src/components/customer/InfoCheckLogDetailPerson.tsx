import { EAccessResult } from "@/data/accessControl.data";
import {
    EAccessDirection,
    type IAccessLogDetail,
} from "@/types/accessControl.type";
import { handleGetCharacterString } from "@/utils/utils";
import { FaClock, FaEllipsisV, FaUserCheck, FaUserTimes } from "react-icons/fa";
import { FiMapPin } from "react-icons/fi";

interface IInfoCheckLogDetailPersonProps {
    logInfo: IAccessLogDetail;
}
const InfoCheckLogDetailPerson = ({
    logInfo,
}: IInfoCheckLogDetailPersonProps) => {
    return (
        <div className="bg-white rounded-2xl shadow-md border border-gray-100 hover:border-blue-200 transition-all overflow-hidden">
            <div className="p-5">
                <div className="flex items-start gap-4">
                    <div className="relative flex-shrink-0">
                        <div className="w-12 h-12 rounded-lg bg-blue-100 flex items-center justify-center text-blue-700 font-bold text-lg">
                            {handleGetCharacterString(logInfo.personName)}
                        </div>
                        <div
                            className={`absolute -bottom-1 -right-1 w-5 h-5 rounded-full border-2 border-white flex items-center justify-center ${
                                logInfo.accessResult === EAccessResult.GRANTED
                                    ? "bg-emerald-500"
                                    : "bg-rose-500"
                            }`}
                        >
                            {logInfo.accessResult === EAccessResult.GRANTED ? (
                                <FaUserCheck className="text-white text-xs" />
                            ) : (
                                <FaUserTimes className="text-white text-xs" />
                            )}
                        </div>
                    </div>

                    <div className="flex-1 min-w-0">
                        <div className="flex items-center justify-between gap-2">
                            <div>
                                <h3 className="text-base font-semibold text-gray-900">
                                    {logInfo.personName}
                                </h3>
                                <div className="flex justify-center items-center gap-2">
                                    <p className="text-sm text-gray-500 mt-0.5">
                                        ID: {logInfo.registeredPersonId}
                                    </p>
                                    <div className="flex items-center gap-1 mt-1">
                                        <span
                                            className={`px-2 py-0.5 rounded-full text-xs font-medium inline-flex items-center gap-1 ${
                                                logInfo.accessDirection ===
                                                EAccessDirection.CHECK_IN
                                                    ? "bg-blue-100 text-blue-800"
                                                    : "bg-orange-100 text-orange-800"
                                            }`}
                                        >
                                            {logInfo.accessDirection ===
                                            EAccessDirection.CHECK_IN ? (
                                                <>
                                                    <span className="inline-block w-2 h-2 rounded-full bg-blue-600"></span>
                                                    Check-in
                                                </>
                                            ) : (
                                                <>
                                                    <span className="inline-block w-2 h-2 rounded-full bg-orange-500"></span>
                                                    Check-out
                                                </>
                                            )}
                                        </span>
                                    </div>
                                </div>
                            </div>
                            <div className="flex items-center gap-2">
                                <span
                                    className={`px-2.5 py-1 rounded-full text-xs font-medium ${
                                        logInfo.accessResult ===
                                        EAccessResult.GRANTED
                                            ? "bg-emerald-50 text-emerald-700"
                                            : "bg-rose-50 text-rose-700"
                                    }`}
                                >
                                    {logInfo.accessResult ===
                                    EAccessResult.GRANTED
                                        ? "Granted"
                                        : "Denied"}
                                </span>
                            </div>
                        </div>

                        <div className="mt-4 grid grid-cols-1 md:grid-cols-3 gap-3">
                            <div className="flex items-center gap-2 text-sm text-gray-700">
                                <FiMapPin className="text-gray-400" />
                                <span>
                                    {logInfo.controlPointName ||
                                        "Location Unknown"}
                                </span>
                            </div>

                            <div className="flex items-center gap-2 text-sm text-gray-700">
                                <FaClock className="text-gray-400" />
                                <span>
                                    {new Date(
                                        logInfo.accessTime
                                    ).toLocaleTimeString("vi-VN", {
                                        hour: "2-digit",
                                        minute: "2-digit",
                                        timeZone: "UTC",
                                    })}
                                </span>
                            </div>

                            <div className="text-sm text-gray-700">
                                <span className="text-xs text-gray-500 italic">
                                    {new Date(
                                        logInfo.accessTime
                                    ).toLocaleDateString("en-VN", {
                                        weekday: "long",
                                        day: "numeric",
                                        month: "long",
                                        year: "numeric",
                                        timeZone: "Asia/Ho_Chi_Minh",
                                    })}
                                </span>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default InfoCheckLogDetailPerson;
