import { useEffect, useState } from "react";
import {
  fetchGuardSchedulesByControlPoint,
  deleteGuardSchedule,
} from "@/service/customer/guardSchedule.service";
import type { IGuardSchedule } from "@/types/guardSchedule.type";
import { FaCalendarAlt, FaClock, FaPlus, FaTrash } from "react-icons/fa";
import LoadingData from "@/common/LoadingData";
import AssignGuardModal from "./AssignGuardModal";
import ConfirmModal from "./ConfirmModal";
import { toast } from "react-toastify";

interface GuardScheduleCalendarProps {
  controlPointId: number;
  customerPackageId: number;
}

const DAYS_OF_WEEK = [
  { key: "MON", label: "Monday", short: "Mon" },
  { key: "TUE", label: "Tuesday", short: "Tue" },
  { key: "WED", label: "Wednesday", short: "Wed" },
  { key: "THU", label: "Thursday", short: "Thu" },
  { key: "FRI", label: "Friday", short: "Fri" },
  { key: "SAT", label: "Saturday", short: "Sat" },
  { key: "SUN", label: "Sunday", short: "Sun" },
];

const GuardScheduleCalendar = ({
  controlPointId,
  customerPackageId,
}: GuardScheduleCalendarProps) => {
  const [schedules, setSchedules] = useState<IGuardSchedule[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [selectedYear, setSelectedYear] = useState(new Date().getFullYear());
  const [selectedWeek, setSelectedWeek] = useState<string>("");
  const [showAssignModal, setShowAssignModal] = useState(false);
  const [selectedDay, setSelectedDay] = useState<string>("");
  const [showConfirmModal, setShowConfirmModal] = useState(false);
  const [scheduleToDelete, setScheduleToDelete] = useState<{
    id: string;
    guardName: string;
  } | null>(null);

  // Generate years from 2020 to 2030
  const years = Array.from({ length: 11 }, (_, i) => 2020 + i);

  // Generate weeks for the selected year
  const generateWeeks = (year: number) => {
    const weeks = [];

    // Find the first Monday of the year
    const jan1 = new Date(year, 0, 1);
    const firstMonday = new Date(jan1);
    const dayOfWeek = jan1.getDay(); // 0 = Sunday, 1 = Monday, etc.

    // Calculate days to add to get to Monday
    const daysToAdd = dayOfWeek === 0 ? 1 : 8 - dayOfWeek;
    firstMonday.setDate(jan1.getDate() + daysToAdd);

    const currentDate = new Date(firstMonday);
    let weekNumber = 1;

    while (currentDate.getFullYear() === year) {
      const weekStart = new Date(currentDate);
      const weekEnd = new Date(currentDate);
      weekEnd.setDate(weekEnd.getDate() + 6);

      const startDay = weekStart.getDate().toString().padStart(2, "0");
      const startMonth = (weekStart.getMonth() + 1).toString().padStart(2, "0");
      const endDay = weekEnd.getDate().toString().padStart(2, "0");
      const endMonth = (weekEnd.getMonth() + 1).toString().padStart(2, "0");

      // Format dates for API (YYYY-MM-DD)
      const effectiveFrom = `${year}-${startMonth}-${startDay}`;
      const effectiveTo = `${year}-${endMonth}-${endDay}`;

      weeks.push({
        value: `${startDay}/${startMonth} To ${endDay}/${endMonth}`,
        label: `Week ${weekNumber} (${startDay}/${startMonth} - ${endDay}/${endMonth})`,
        weekNumber,
        startDate: weekStart,
        endDate: weekEnd,
        effectiveFrom,
        effectiveTo,
      });

      currentDate.setDate(currentDate.getDate() + 7);
      weekNumber++;
    }

    return weeks;
  };

  const weeks = generateWeeks(selectedYear);

  const fetchSchedules = async (
    effectiveFrom?: string,
    effectiveTo?: string
  ) => {
    setLoading(true);
    setError(null);
    try {
      const result = await fetchGuardSchedulesByControlPoint(
        controlPointId,
        effectiveFrom,
        effectiveTo
      );
      result.match({
        ok: (data) => {
          setSchedules(data.data);
        },
        err: () => {
          setError("Failed to load schedules");
        },
      });
    } catch {
      setError("An unexpected error occurred");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchSchedules();
  }, [controlPointId]);

  useEffect(() => {
    // Always set a default week if none is selected
    if (!selectedWeek && weeks.length > 0) {
      const currentDate = new Date();
      let defaultWeek = weeks.find(
        (week) => currentDate >= week.startDate && currentDate <= week.endDate
      );

      // If no current week found, use the first week of the year
      if (!defaultWeek) {
        defaultWeek = weeks[0];
      }

      if (defaultWeek) {
        setSelectedWeek(defaultWeek.value);
        fetchSchedules(defaultWeek.effectiveFrom, defaultWeek.effectiveTo);
      }
    }
  }, [weeks, selectedWeek]);

  // Handle week selection change
  const handleWeekChange = (weekValue: string) => {
    setSelectedWeek(weekValue);
    if (weekValue) {
      const selectedWeekData = weeks.find((week) => week.value === weekValue);
      if (selectedWeekData) {
        fetchSchedules(
          selectedWeekData.effectiveFrom,
          selectedWeekData.effectiveTo
        );
      }
    } else {
      fetchSchedules(); // Load all schedules if no week selected
    }
  };

  // Handle year selection change
  const handleYearChange = (year: number) => {
    setSelectedYear(year);

    // Generate weeks for the new year
    const newWeeks = generateWeeks(year);

    // Try to find the same week in the new year
    if (selectedWeek) {
      const correspondingWeek = newWeeks.find(
        (week) => week.value === selectedWeek
      );

      if (correspondingWeek) {
        // Week exists in new year, keep it
        fetchSchedules(
          correspondingWeek.effectiveFrom,
          correspondingWeek.effectiveTo
        );
      } else {
        // Week doesn't exist in new year, use first week
        const firstWeek = newWeeks[0];
        if (firstWeek) {
          setSelectedWeek(firstWeek.value);
          fetchSchedules(firstWeek.effectiveFrom, firstWeek.effectiveTo);
        } else {
          // Fallback: fetch all data
          fetchSchedules();
        }
      }
    } else {
      // No week selected, use first week
      const firstWeek = newWeeks[0];
      if (firstWeek) {
        setSelectedWeek(firstWeek.value);
        fetchSchedules(firstWeek.effectiveFrom, firstWeek.effectiveTo);
      } else {
        fetchSchedules();
      }
    }
  };

  const getSchedulesForDay = (dayKey: string) => {
    return schedules.filter((schedule) => schedule.dayOfWeek === dayKey);
  };

  const formatTime = (time: string) => {
    return time.substring(0, 5); // Remove seconds, keep HH:MM
  };

  const handleDayClick = (dayKey: string) => {
    // Check if the selected week is in the past
    if (selectedWeek) {
      const selectedWeekData = weeks.find(
        (week) => week.value === selectedWeek
      );
      if (selectedWeekData) {
        const today = new Date();
        today.setHours(0, 0, 0, 0); // Reset time to start of day

        // Check if the entire week is in the past
        if (selectedWeekData.endDate < today) {
          toast.error("Cannot add schedules for past weeks");
          return;
        }

        // Get the specific day's date within the selected week
        const dayIndex = DAYS_OF_WEEK.findIndex((day) => day.key === dayKey);
        if (dayIndex !== -1) {
          // Calculate the specific day's date within the selected week
          const dayDate = new Date(selectedWeekData.startDate);

          // Simply add the day index to get the correct day
          dayDate.setDate(dayDate.getDate() + dayIndex);

          // Check if this specific day is in the past (but allow today)
          if (dayDate < today) {
            toast.error("Cannot add schedules for past dates");
            return;
          }
        }
      }
    }

    setSelectedDay(dayKey);
    setShowAssignModal(true);
  };

  const handleScheduleCreated = () => {
    // Refresh schedules after creating new one
    if (selectedWeek) {
      const selectedWeekData = weeks.find(
        (week) => week.value === selectedWeek
      );
      if (selectedWeekData) {
        fetchSchedules(
          selectedWeekData.effectiveFrom,
          selectedWeekData.effectiveTo
        );
      }
    }
  };

  const handleDeleteSchedule = async (
    scheduleId: string,
    guardName: string
  ) => {
    setScheduleToDelete({ id: scheduleId, guardName });
    setShowConfirmModal(true);
  };

  const handleConfirmDelete = async () => {
    if (!scheduleToDelete) return;

    try {
      const result = await deleteGuardSchedule(scheduleToDelete.id);
      result.match({
        ok: (data) => {
          toast.success(data.message || "Schedule deleted successfully");
          // Refresh schedules
          if (selectedWeek) {
            const selectedWeekData = weeks.find(
              (week) => week.value === selectedWeek
            );
            if (selectedWeekData) {
              fetchSchedules(
                selectedWeekData.effectiveFrom,
                selectedWeekData.effectiveTo
              );
            }
          }
        },
        err: (error) => {
          toast.error(error.general[0] || "Failed to delete schedule");
        },
      });
    } catch {
      toast.error("An unexpected error occurred");
    }
  };

  if (loading) {
    return (
      <div className="bg-white rounded-xl shadow p-6">
        <div className="flex justify-center py-8">
          <LoadingData titleLoading="Loading guard schedules..." />
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="bg-white rounded-xl shadow p-6">
        <div className="text-center py-8 text-gray-500">
          <FaCalendarAlt className="mx-auto text-4xl text-gray-300 mb-4" />
          <p className="text-lg font-medium text-gray-600 mb-2">
            Unable to load schedules
          </p>
          <p className="text-sm text-gray-500">{error}</p>
        </div>
      </div>
    );
  }

  return (
    <div className="bg-white rounded-xl shadow p-6">
      {/* Year and Week Selector */}
      <div className="mb-6 p-4 bg-blue-50 rounded-lg border border-blue-200">
        <div className="flex flex-col sm:flex-row gap-4">
          <div className="flex items-center gap-3">
            <label className="text-red-600 font-bold text-sm underline">
              YEAR
            </label>
            <select
              value={selectedYear}
              onChange={(e) => {
                handleYearChange(Number(e.target.value));
              }}
              className="px-3 py-2 border border-gray-300 rounded-md bg-white text-gray-700 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            >
              {years.map((year) => (
                <option key={year} value={year}>
                  {year}
                </option>
              ))}
            </select>
          </div>

          <div className="flex items-center gap-3">
            <label className="text-black font-bold text-sm">WEEK</label>
            <select
              value={selectedWeek}
              onChange={(e) => handleWeekChange(e.target.value)}
              className="px-3 py-2 border border-gray-300 rounded-md bg-white text-gray-700 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            >
              {weeks.map((week) => (
                <option key={week.value} value={week.value}>
                  {week.value}
                </option>
              ))}
            </select>
          </div>
        </div>
      </div>

      {/* Always show calendar grid */}
      <div className="grid grid-cols-7 gap-2">
        {/* Day Headers */}
        {DAYS_OF_WEEK.map((day) => (
          <div
            key={day.key}
            className="text-center py-2 px-1 bg-gray-50 rounded-lg"
          >
            <div className="text-xs font-semibold text-gray-600">
              {day.short}
            </div>
          </div>
        ))}

        {/* Schedule Cells */}
        {DAYS_OF_WEEK.map((day, dayIndex) => {
          const daySchedules = getSchedulesForDay(day.key);

          // Check if this specific day is in the past
          const isPastDay = selectedWeek
            ? (() => {
                const selectedWeekData = weeks.find(
                  (week) => week.value === selectedWeek
                );
                if (selectedWeekData) {
                  const today = new Date();
                  today.setHours(0, 0, 0, 0);

                  // Check if the entire week is in the past
                  if (selectedWeekData.endDate < today) {
                    return true; // All days in this week are past days
                  }

                  // Calculate the specific day's date within the selected week
                  const dayDate = new Date(selectedWeekData.startDate);

                  // Simply add the day index to get the correct day
                  dayDate.setDate(dayDate.getDate() + dayIndex);

                  const isPast = dayDate < today;
                  if (isPast) {
                    console.log("Past day in display:", {
                      dayKey: DAYS_OF_WEEK[dayIndex].key,
                      dayDate: dayDate.toISOString(),
                      today: today.toISOString(),
                      selectedWeek: selectedWeekData.value,
                    });
                  }
                  return isPast;
                }
                return false;
              })()
            : false;

          return (
            <div
              key={day.key}
              className={`min-h-[120px] p-2 border border-gray-200 rounded-lg flex flex-col ${
                isPastDay
                  ? "bg-gray-100 cursor-not-allowed opacity-60"
                  : "bg-white cursor-pointer hover:bg-gray-50 transition-colors duration-200"
              }`}
              onClick={() => !isPastDay && handleDayClick(day.key)}
            >
              {daySchedules.length > 0 ? (
                <div className="space-y-2 flex-grow overflow-y-auto">
                  {daySchedules.map((schedule) => (
                    <div
                      key={schedule.id}
                      className="p-2 bg-gradient-to-r from-blue-50 to-indigo-50 border border-blue-200 rounded-md"
                    >
                      <div className="flex items-center justify-between mb-1">
                        <div className="flex items-center gap-1">
                          <FaClock className="text-xs text-blue-600" />
                          <span className="text-xs font-semibold text-blue-800">
                            {formatTime(schedule.startTime)} -{" "}
                            {formatTime(schedule.endTime)}
                          </span>
                        </div>
                        <FaTrash
                          className="text-xs text-gray-400 hover:text-red-500 cursor-pointer transition-colors"
                          onClick={(e) => {
                            e.stopPropagation(); // Prevent day click
                            handleDeleteSchedule(
                              schedule.id,
                              schedule.guardName
                            );
                          }}
                        />
                      </div>
                      <div className="text-xs text-blue-700">
                        {schedule.guardName}
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                /* Show different content for past dates */
                <div className="flex flex-col items-center justify-center h-full text-gray-400">
                  {isPastDay ? (
                    <>
                      <FaCalendarAlt className="text-2xl mb-2" />
                    </>
                  ) : (
                    <>
                      <FaPlus className="text-2xl mb-2" />
                      <span className="text-sm">Click to add</span>
                    </>
                  )}
                </div>
              )}
            </div>
          );
        })}
      </div>

      {/* Assign Guard Modal */}
      <AssignGuardModal
        isOpen={showAssignModal}
        onClose={() => setShowAssignModal(false)}
        controlPointId={controlPointId}
        customerPackageId={customerPackageId}
        selectedDay={selectedDay}
        selectedWeek={selectedWeek}
        onScheduleCreated={handleScheduleCreated}
      />

      {/* Confirm Delete Modal */}
      <ConfirmModal
        isOpen={showConfirmModal}
        onClose={() => {
          setShowConfirmModal(false);
          setScheduleToDelete(null);
        }}
        onConfirm={handleConfirmDelete}
        title="Delete Schedule"
        message={`Are you sure you want to delete the schedule for ${scheduleToDelete?.guardName}?`}
        confirmText="Delete"
        cancelText="Cancel"
        type="danger"
      />
    </div>
  );
};

export default GuardScheduleCalendar;
