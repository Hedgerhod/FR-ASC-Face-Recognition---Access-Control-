import FullCalendar from "@fullcalendar/react";
import dayGridPlugin from "@fullcalendar/daygrid";
import timeGridPlugin from "@fullcalendar/timegrid";
import interactionPlugin from "@fullcalendar/interaction";
import { useDispatch, useSelector } from "react-redux";
import {
  selectIsFullGrantAccess,
  selectLoading,
  selectScheduleGuard,
  selectEmployeeDetail,
} from "./EmployeeDetail.slice";
import { useEffect, useState, useCallback, useMemo } from "react";
import type { AppDispatch } from "@/store/store";
import {
  fetchEmployeeById,
  handleCancelGrantFullAccessThunk,
  handleCheckIsGrantFullRightsAccessThunk,
  handleGetScheduleGuardThunk,
} from "./EmployeeDetail.thunk";
import { useParams } from "react-router";
import {
  convertSchedulesToEvents,
  formatDateValueDDMMYYYY,
} from "@/utils/utils";
import type { EventClickArg } from "@fullcalendar/core/index.js";
import EventModel from "@/components/customer/EventModel";
import GrantFullRightsModel from "./Calendar/GrantFullRightsModel";
import { handleGetPackageServiceByCustomerPackageIdThunk } from "../PackageManager/PackageManager.thunk";
import Loading from "@/common/Loading";
import { CheckCircle, XCircle } from "lucide-react";
import { toast } from "react-toastify";

export interface IEventModel {
  controlPointName: string;
  dayOfWeek: string;
  startTime: string;
  endTime?: string;
  allDay: boolean;
  publicId: string;
  effectiveFrom: string;
  effectiveTo: string;
  extendedProps?: {
    controlPointId?: number;
    guardName?: string;
    [key: string]: any;
  };
}

const CalendarSecurity = () => {
  const scheduleGuard = useSelector(selectScheduleGuard);
  const isFullGrantAccess = useSelector(selectIsFullGrantAccess);
  const isLoading = useSelector(selectLoading);
  const employeeDetail = useSelector(selectEmployeeDetail);
  const param = useParams();
  const { id: personalId, customerPackageId } = param;
  const dispatch = useDispatch<AppDispatch>();

  const [isShowModelEvent, setIsShowModelEvent] = useState<boolean>(false);
  const [isShowModelGrantFull, setIsShowModelGrantFull] =
    useState<boolean>(false);
  const [selectEvent, setSelectEvent] = useState<IEventModel | null>(null);

  // Check if account is locked (inactive)
  const isAccountLocked = !employeeDetail.isActive;

  const calendarEvents = useMemo(
    () => convertSchedulesToEvents(scheduleGuard.schedules),
    [scheduleGuard.schedules]
  );

  useEffect(() => {
    if (personalId) {
      dispatch(handleGetScheduleGuardThunk(+personalId));
      dispatch(fetchEmployeeById(+personalId!));
    }
  }, [dispatch, personalId]);

  useEffect(() => {
    if (customerPackageId && personalId) {
      dispatch(
        handleGetPackageServiceByCustomerPackageIdThunk(customerPackageId)
      );
      dispatch(
        handleCheckIsGrantFullRightsAccessThunk({
          guardId: personalId,
          customerPackageId: customerPackageId,
        })
      );
    }
  }, [dispatch, customerPackageId, personalId]);

  const handleShowEvent = useCallback((info: EventClickArg) => {
    setSelectEvent({
      controlPointName: info.event.title,
      dayOfWeek: info.event._def.recurringDef?.typeData.daysOfWeek[0] || "",
      startTime: info.event.start!.toLocaleTimeString("en-GB", {
        hour: "2-digit",
        minute: "2-digit",
        hour12: false,
      }),
      endTime: info.event.end?.toLocaleTimeString("en-GB", {
        hour: "2-digit",
        minute: "2-digit",
        hour12: false,
      }),
      allDay: info.event.allDay,
      publicId: info.event._def.publicId,
      effectiveFrom: formatDateValueDDMMYYYY(
        info.event._def.recurringDef?.typeData.startRecur
      ),
      effectiveTo: formatDateValueDDMMYYYY(
        info.event._def.recurringDef?.typeData.endRecur
      ),
      extendedProps: info.event.extendedProps || {},
    });
    setIsShowModelEvent(true);
  }, []);

  const handleCloseModel = useCallback(() => {
    setIsShowModelEvent(false);
    setSelectEvent(null);
  }, []);

  const handleShowModelGrantFull = useCallback(() => {
    setIsShowModelGrantFull(true);
  }, []);

  const handleCancelGrantFullAccess = async () => {
    const resultAction = await dispatch(
      handleCancelGrantFullAccessThunk({
        guardId: personalId!,
        customerPackageId: customerPackageId!,
      })
    );
    if (handleCancelGrantFullAccessThunk.fulfilled.match(resultAction)) {
      resultAction.payload.match({
        ok: (val) => {
          dispatch(
            handleCheckIsGrantFullRightsAccessThunk({
              guardId: personalId!,
              customerPackageId: customerPackageId!,
            })
          );
          toast.success(val.data);
        },
        err: (error) => {
          toast.error(error.message);
        },
      });
    }
  };
  const handleCancelShowModelGrantFull = useCallback(() => {
    setIsShowModelGrantFull(false);
  }, []);

  const headerToolbar = useMemo(
    () => ({
      left: "prev,next today",
      center: "title",
      right: "dayGridMonth,timeGridWeek,timeGridDay",
    }),
    []
  );

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-50 via-blue-50 to-indigo-100/30 p-6 font-[roboto]">
      {isLoading && <Loading />}

      <div className="max-w-8xl mx-auto">
        <div className="mb-8">
          <div className="bg-white/70 backdrop-blur-xl border border-white/20 rounded-3xl shadow-2xl overflow-hidden">
            <div className="bg-gradient-to-br from-white via-gray-50/50 to-blue-50/30 px-8 py-6 border-b border-gray-200/30">
              <div className="flex justify-between items-center gap-8">
                <div className="flex items-center gap-6">
                  <div className="relative">
                    <div className="flex items-center justify-center w-16 h-16 rounded-2xl bg-gradient-to-br from-blue-500 via-purple-600 to-indigo-700 shadow-xl">
                      <svg
                        className="w-8 h-8 text-white"
                        fill="none"
                        stroke="currentColor"
                        viewBox="0 0 24 24"
                      >
                        <path
                          strokeLinecap="round"
                          strokeLinejoin="round"
                          strokeWidth={2}
                          d="M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z"
                        />
                      </svg>
                    </div>
                    <div
                      className={`absolute -top-1 -right-1 w-5 h-5 rounded-full border-2 border-white ${
                        isFullGrantAccess ? "bg-emerald-500" : "bg-red-500"
                      }`}
                    ></div>
                  </div>
                  <div>
                    <div className="text-sm font-semibold text-gray-500 uppercase tracking-wider mb-2">
                      Security Authority
                    </div>
                    <div className="text-2xl font-bold">
                      {isFullGrantAccess ? (
                        <span className="text-emerald-600 flex items-center gap-3">
                          <svg
                            className="w-6 h-6"
                            fill="currentColor"
                            viewBox="0 0 20 20"
                          >
                            <path
                              fillRule="evenodd"
                              d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z"
                              clipRule="evenodd"
                            />
                          </svg>
                          Full Access Granted
                        </span>
                      ) : (
                        <span className="text-red-500 flex items-center gap-3">
                          Access Restricted
                        </span>
                      )}
                    </div>
                  </div>
                </div>

                <div className="flex items-center gap-4">
                  {!isFullGrantAccess ? (
                    <button
                      className={`group relative px-6 py-3 rounded-2xl font-bold text-lg transition-all duration-300 shadow-xl border ${
                        isAccountLocked
                          ? "bg-gray-400 cursor-not-allowed opacity-60"
                          : "bg-gradient-to-r from-green-500 via-green-600 to-green-700 hover:from-green-600 hover:via-green-700 hover:to-green-800 hover:cursor-pointer hover:shadow-2xl hover:scale-105 hover:-translate-y-1 active:scale-95 border-green-400/30"
                      } text-white`}
                      onClick={handleShowModelGrantFull}
                      disabled={isLoading || isAccountLocked}
                      title={
                        isAccountLocked
                          ? "Account is locked. Unlock account to grant access."
                          : "Grant full access to this guard"
                      }
                    >
                      <div className="flex items-center gap-3">
                        <CheckCircle className="w-5 h-5 group-hover:rotate-12 transition-transform duration-500" />
                        Grant Full Access
                      </div>
                      {!isAccountLocked && (
                        <div className="absolute inset-0 rounded-2xl bg-white/25 opacity-0 group-hover:opacity-100 transition-opacity duration-300"></div>
                      )}
                    </button>
                  ) : (
                    <button
                      className={`group relative px-6 py-3 rounded-2xl font-bold text-lg transition-all duration-300 shadow-xl border ${
                        isAccountLocked
                          ? "bg-gray-400 cursor-not-allowed opacity-60"
                          : "bg-gradient-to-r from-orange-500 via-orange-600 to-orange-700 hover:from-orange-600 hover:via-orange-700 hover:to-orange-800 hover:cursor-pointer hover:shadow-2xl hover:scale-110 hover:-translate-y-2 active:scale-95 border-orange-400/30"
                      } text-white`}
                      disabled={isLoading || isAccountLocked}
                      onClick={handleCancelGrantFullAccess}
                      title={
                        isAccountLocked
                          ? "Account is locked. Unlock account to cancel access."
                          : "Cancel full access for this guard"
                      }
                    >
                      <div className="flex items-center gap-3">
                        <XCircle className="w-5 h-5 group-hover:rotate-12 transition-transform duration-500" />
                        Cancel Grant Full Access
                      </div>
                      {!isAccountLocked && (
                        <div className="absolute inset-0 rounded-2xl bg-white/25 opacity-0 group-hover:opacity-100 transition-opacity duration-300"></div>
                      )}
                    </button>
                  )}
                </div>
              </div>
            </div>

            <div className="p-8">
              <div className="bg-white rounded-2xl shadow-lg overflow-hidden border border-gray-100">
                <div className="calendar-container">
                  <FullCalendar
                    plugins={[dayGridPlugin, timeGridPlugin, interactionPlugin]}
                    initialView="dayGridMonth"
                    height="auto"
                    aspectRatio={1.35}
                    dayMaxEvents={1}
                    eventTimeFormat={{
                      hour: "2-digit",
                      minute: "2-digit",
                      hour12: false,
                    }}
                    events={calendarEvents}
                    headerToolbar={headerToolbar}
                    buttonText={{
                      today: "Today",
                      month: "Month",
                      week: "Week",
                      day: "Day",
                    }}
                    eventClick={isAccountLocked ? undefined : handleShowEvent}
                    eventClassNames={`transition-opacity ${
                      isAccountLocked
                        ? "cursor-not-allowed opacity-60"
                        : "cursor-pointer hover:opacity-80"
                    }`}
                    dayHeaderClassNames="bg-gray-50 font-semibold text-gray-700"
                    viewClassNames="modern-calendar"
                    eventMouseEnter={(info) => {
                      if (!isAccountLocked) {
                        info.el.style.transform = "scale(1.02)";
                        info.el.style.zIndex = "10";
                      }
                    }}
                    eventMouseLeave={(info) => {
                      if (!isAccountLocked) {
                        info.el.style.transform = "scale(1)";
                        info.el.style.zIndex = "1";
                      }
                    }}
                  />
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      {isShowModelEvent && selectEvent && (
        <EventModel event={selectEvent} onClose={handleCloseModel} />
      )}
      {isShowModelGrantFull && (
        <GrantFullRightsModel onClose={handleCancelShowModelGrantFull} />
      )}
    </div>
  );
};

export default CalendarSecurity;
