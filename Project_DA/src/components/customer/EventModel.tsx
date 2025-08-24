import type { IEventModel } from "@/pages/CustomerPage/EmployeeDetail/CalendarSecurity";
import { EDay } from "@/types/calendar.type";
import { Clock, MapPin, CheckCircle, Calendar, X } from "lucide-react";

export interface IEventModelProps {
    event: IEventModel;
    onClose: () => void;
}

const EventModel = ({ event, onClose }: IEventModelProps) => {
    const getDayOfWeek = (dayIndex: number) => {
        return EDay[dayIndex];
    };

    if (!event) return null;

    return (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 font-[roboto]">
            <div className="relative bg-white rounded-3xl shadow-2xl max-w-3xl w-full mx-4 animate-in zoom-in-95 slide-in-from-bottom-4 duration-300 overflow-hidden ">
                <div className="relative bg-gradient-to-br from-indigo-600 via-purple-600 to-indigo-800 p-6 text-white">
                    <div className="flex items-center gap-4 mb-4">
                        <div className="p-3 bg-white/15 backdrop-blur-sm rounded-2xl shadow-lg">
                            <MapPin
                                size={28}
                                className="text-white drop-shadow-sm"
                            />
                        </div>
                        <div>
                            <h2 className="text-2xl font-bold text-white drop-shadow-sm">
                                {event.controlPointName}
                            </h2>
                            <p className="text-indigo-100 text-sm mt-1 font-medium">
                                Control Point Location
                            </p>
                        </div>
                    </div>

                    <div className="flex items-center gap-3 flex-wrap">
                        <div className="px-3 py-1 bg-emerald-500/90 backdrop-blur-sm text-white rounded-full text-xs font-semibold flex items-center gap-2 shadow-lg">
                            <CheckCircle size={16} />
                            {event.extendedProps?.status || "Active"}
                        </div>
                        <div className="px-3 py-1 bg-white/15 backdrop-blur-sm text-white rounded-full text-xs font-medium border border-white/20">
                            ID: {event.publicId || "N/A"}
                        </div>
                    </div>
                </div>

                <div className="p-4 space-y-4 max-h-[60vh] overflow-y-auto bg-gray-50/50">
                    <div className="bg-white rounded-2xl p-4 shadow-sm border border-gray-100/50">
                        <div className="flex items-center gap-4 mb-6">
                            <div className="p-2 bg-gradient-to-br from-indigo-500 to-purple-600 text-white rounded-xl shadow-lg">
                                <Clock size={24} />
                            </div>
                            <div>
                                <h3 className="text-xl font-bold text-gray-800">
                                    Schedule Details
                                </h3>
                                <p className="text-gray-500 text-sm font-medium">
                                    Work schedule and timing information
                                </p>
                            </div>
                        </div>

                        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                            <div className="group bg-gradient-to-br from-blue-50 to-indigo-50 rounded-2xl p-4 border border-blue-100 hover:shadow-lg transition-all duration-300">
                                <div className="flex items-center gap-3 mb-4">
                                    <div className="p-2 bg-blue-500 rounded-lg">
                                        <Calendar
                                            size={18}
                                            className="text-white"
                                        />
                                    </div>
                                    <label className="text-sm font-bold text-gray-600 uppercase tracking-wide">
                                        Day of Week
                                    </label>
                                </div>
                                <div className="flex items-center gap-3">
                                    <div className="w-3 h-3 bg-gradient-to-r from-blue-500 to-indigo-500 rounded-full shadow-sm"></div>
                                    <p className="text-gray-800 font-bold text-lg">
                                        {getDayOfWeek(+event.dayOfWeek)}
                                    </p>
                                </div>
                            </div>

                            <div className="group bg-gradient-to-br from-purple-50 to-pink-50 rounded-2xl p-4 border border-purple-100 hover:shadow-lg transition-all duration-300">
                                <div className="flex items-center gap-3 mb-4">
                                    <div className="p-2 bg-purple-500 rounded-lg">
                                        <Clock
                                            size={18}
                                            className="text-white"
                                        />
                                    </div>
                                    <label className="text-sm font-bold text-gray-600 uppercase tracking-wide">
                                        Working Hours
                                    </label>
                                </div>
                                <div className="flex items-center gap-3">
                                    <div className="w-3 h-3 bg-gradient-to-r from-purple-500 to-pink-500 rounded-full shadow-sm"></div>
                                    <p className="text-gray-800 font-bold text-lg">
                                        {event.startTime} - {event.endTime}
                                    </p>
                                </div>
                            </div>

                            <div className="group bg-gradient-to-br from-emerald-50 to-teal-50 rounded-2xl p-4 border border-emerald-100 hover:shadow-lg transition-all duration-300">
                                <div className="flex items-center gap-3 mb-4">
                                    <div className="p-2 bg-emerald-500 rounded-lg">
                                        <Calendar
                                            size={18}
                                            className="text-white"
                                        />
                                    </div>
                                    <label className="text-sm font-bold text-gray-600 uppercase tracking-wide">
                                        Effective From
                                    </label>
                                </div>
                                <div className="flex items-center gap-3">
                                    <div className="w-3 h-3 bg-gradient-to-r from-emerald-500 to-teal-500 rounded-full shadow-sm"></div>
                                    <p className="text-gray-800 font-bold text-lg">
                                        {event.effectiveFrom}
                                    </p>
                                </div>
                            </div>

                            <div className="group bg-gradient-to-br from-orange-50 to-red-50 rounded-2xl p-4 border border-orange-100 hover:shadow-lg transition-all duration-300">
                                <div className="flex items-center gap-3 mb-4">
                                    <div className="p-2 bg-orange-500 rounded-lg">
                                        <Calendar
                                            size={18}
                                            className="text-white"
                                        />
                                    </div>
                                    <label className="text-sm font-bold text-gray-600 uppercase tracking-wide">
                                        Effective To
                                    </label>
                                </div>
                                <div className="flex items-center gap-3">
                                    <div className="w-3 h-3 bg-gradient-to-r from-orange-500 to-red-500 rounded-full shadow-sm"></div>
                                    <p className="text-gray-800 font-bold text-lg">
                                        {event.effectiveTo}
                                    </p>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <div className="bg-white border-t border-gray-200/50 px-4 py-3 rounded-b-3xl">
                    <div className="flex justify-end gap-4">
                        <button
                            onClick={onClose}
                            className="hover:cursor-pointer px-6 py-2 text-gray-600 bg-gray-100 hover:bg-gray-200 border-2 border-transparent hover:border-gray-300 rounded-xl font-semibold transition-all duration-200 shadow-sm hover:shadow-md transform hover:scale-105"
                        >
                            Close
                        </button>
                        <button className="hover:cursor-pointer px-6 py-2 bg-gradient-to-r from-indigo-600 to-purple-600 hover:from-indigo-700 hover:to-purple-700 text-white rounded-xl font-semibold shadow-lg hover:shadow-xl transition-all duration-200 transform hover:scale-105">
                            Edit Schedule
                        </button>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default EventModel;
