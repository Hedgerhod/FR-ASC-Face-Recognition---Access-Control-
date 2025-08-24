import LoadingData from "@/common/LoadingData";
import {
  createGuardSchedule,
  fetchSecurityGuards,
} from "@/service/customer/guardSchedule.service";
import type {
  ICreateGuardScheduleRequest,
  IDaySchedule,
  ISecurityGuard,
} from "@/types/guardSchedule.type";
import { useEffect, useState } from "react";
import { FaCalendarAlt, FaTimes, FaUserShield } from "react-icons/fa";
import { toast } from "react-toastify";

interface AssignGuardModalProps {
  isOpen: boolean;
  onClose: () => void;
  controlPointId: number;
  customerPackageId: number;
  selectedDay: string;
  selectedWeek: string;
  onScheduleCreated: () => void;
}

const AssignGuardModal = ({
  isOpen,
  onClose,
  controlPointId,
  customerPackageId,
  selectedDay,
  selectedWeek,
  onScheduleCreated,
}: AssignGuardModalProps) => {
  const [guards, setGuards] = useState<ISecurityGuard[]>([]);
  const [loading, setLoading] = useState(false);
  const [creating, setCreating] = useState(false);
  const [selectedGuard, setSelectedGuard] = useState<number | null>(null);
  const [daySchedules, setDaySchedules] = useState<IDaySchedule[]>([]);
  const [effectiveFrom, setEffectiveFrom] = useState("");
  const [effectiveTo, setEffectiveTo] = useState("");
  const [currentDate, setCurrentDate] = useState("");
  const [isInitialLoad, setIsInitialLoad] = useState(true);

  // Function to get current date in YYYY-MM-DD format
  const getCurrentDate = () => {
    const now = new Date();
    const year = now.getFullYear();
    const month = String(now.getMonth() + 1).padStart(2, "0");
    const day = String(now.getDate()).padStart(2, "0");
    return `${year}-${month}-${day}`;
  };

  useEffect(() => {
    // Update current date every time the component mounts or when modal opens
    const newCurrentDate = getCurrentDate();
    setCurrentDate(newCurrentDate);
  }, [isOpen]);

  // Update current date periodically to ensure accuracy
  useEffect(() => {
    const interval = setInterval(() => {
      setCurrentDate(getCurrentDate());
    }, 60000); // Update every minute

    return () => clearInterval(interval);
  }, []);

  // Monitor date changes and provide real-time validation
  useEffect(() => {
    if (effectiveFrom && effectiveFrom < currentDate && !isInitialLoad) {
      // Don't show toast error automatically, just reset the value
      setEffectiveFrom("");
    }
  }, [effectiveFrom, currentDate, isInitialLoad]);

  useEffect(() => {
    if (effectiveTo && effectiveTo < currentDate && !isInitialLoad) {
      // Don't show toast error automatically, just reset the value
      setEffectiveTo("");
    }
  }, [effectiveTo, currentDate, isInitialLoad]);

  // Function to validate if a date is in the past
  const isDateInPast = (dateString: string) => {
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    const inputDate = new Date(dateString);
    return inputDate < today;
  };

  // Function to handle date changes with validation
  const handleDateChange = (field: "from" | "to", value: string) => {
    // Additional check: ensure the date is not before current date
    if (value && value < currentDate) {
      toast.error(
        `${
          field === "from" ? "Effective From" : "Effective To"
        } date cannot be in the past`
      );
      return;
    }

    if (field === "from") {
      setEffectiveFrom(value);
    } else {
      setEffectiveTo(value);
    }
  };

  useEffect(() => {
    if (isOpen) {
      fetchGuards();
      setIsInitialLoad(true);
      // Parse selected week to get effective dates
      if (selectedWeek) {
        const weekParts = selectedWeek.split(" To ");
        if (weekParts.length === 2) {
          const [startDate, endDate] = weekParts;
          const [startDay, startMonth] = startDate.split("/");
          const [endDay, endMonth] = endDate.split("/");
          const currentYear = new Date().getFullYear();

          const proposedFromDate = `${currentYear}-${startMonth}-${startDay}`;
          const proposedToDate = `${currentYear}-${endMonth}-${endDay}`;

          // Only set dates if they are not in the past
          if (proposedFromDate >= currentDate) {
            setEffectiveFrom(proposedFromDate);
          } else {
            setEffectiveFrom(currentDate);
            // Remove automatic toast error - let user see the adjusted date in the input field
          }

          if (proposedToDate >= currentDate) {
            setEffectiveTo(proposedToDate);
          } else {
            setEffectiveTo(currentDate);
            // Remove automatic toast error - let user see the adjusted date in the input field
          }
        }
      }
    } else {
      setIsInitialLoad(false);
    }
  }, [isOpen, selectedWeek, currentDate]);

  // Reset isInitialLoad after a short delay to allow for initial setup
  useEffect(() => {
    if (isOpen && isInitialLoad) {
      const timer = setTimeout(() => {
        setIsInitialLoad(false);
      }, 1000); // Wait 1 second before allowing validation toasts
      return () => clearTimeout(timer);
    }
  }, [isOpen, isInitialLoad]);

  const fetchGuards = async () => {
    setLoading(true);
    try {
      const result = await fetchSecurityGuards(customerPackageId);
      result.match({
        ok: (data) => {
          setGuards(data.data.content);
        },
        err: () => {
          toast.error("Failed to load security guards");
        },
      });
    } catch {
      toast.error("An unexpected error occurred");
    } finally {
      setLoading(false);
    }
  };

  const handleAddSchedule = () => {
    if (!selectedGuard) {
      toast.error("Please select a guard");
      return;
    }

    const newSchedule: IDaySchedule = {
      dayOfWeek: selectedDay,
      startTime: "08:00:00",
      endTime: "17:00:00",
    };

    setDaySchedules([...daySchedules, newSchedule]);
  };

  const handleRemoveSchedule = (index: number) => {
    setDaySchedules(daySchedules.filter((_, i) => i !== index));
  };

  const handleUpdateSchedule = (
    index: number,
    field: keyof IDaySchedule,
    value: string
  ) => {
    const updatedSchedules = [...daySchedules];
    updatedSchedules[index] = {
      ...updatedSchedules[index],
      [field]: value,
    };
    setDaySchedules(updatedSchedules);
  };

  const handleSubmit = async () => {
    if (!selectedGuard) {
      toast.error("Please select a guard");
      return;
    }

    if (daySchedules.length === 0) {
      toast.error("Please add at least one schedule");
      return;
    }

    if (!effectiveFrom || !effectiveTo) {
      toast.error("Please set effective dates");
      return;
    }

    // Validate that dates are not in the past
    if (isDateInPast(effectiveFrom)) {
      toast.error("Effective From date cannot be in the past");
      return;
    }

    if (isDateInPast(effectiveTo)) {
      toast.error("Effective To date cannot be in the past");
      return;
    }

    if (effectiveFrom > effectiveTo) {
      toast.error("Effective From date cannot be after Effective To date");
      return;
    }

    setCreating(true);
    try {
      const scheduleData: ICreateGuardScheduleRequest = {
        guardId: selectedGuard,
        controlPointId,
        daySchedules,
        effectiveFrom,
        effectiveTo,
      };

      const result = await createGuardSchedule(scheduleData);
      result.match({
        ok: (data) => {
          toast.success(data.message || "Schedule created successfully");
          onScheduleCreated();
          onClose();
        },
        err: (error) => {
          toast.error(error.general[0] || "Failed to create schedule");
        },
      });
    } catch {
      toast.error("An unexpected error occurred");
    } finally {
      setCreating(false);
    }
  };

  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40">
      <div className="bg-white rounded-2xl shadow-2xl p-8 w-full max-w-2xl max-h-[90vh] overflow-y-auto">
        <div className="flex items-center justify-between mb-6">
          <div className="flex items-center gap-3">
            <FaUserShield className="text-indigo-500 text-2xl" />
            <h2 className="text-xl font-bold text-gray-800">
              Assign Guard to Schedule
            </h2>
          </div>
          <button
            onClick={onClose}
            className="text-gray-400 hover:text-gray-700 text-2xl"
          >
            <FaTimes />
          </button>
        </div>

        {loading ? (
          <div className="flex justify-center py-8">
            <LoadingData titleLoading="Loading security guards..." />
          </div>
        ) : (
          <div className="space-y-6">
            {/* Guard Selection */}
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Select Security Guard
              </label>
              <select
                value={selectedGuard || ""}
                onChange={(e) => setSelectedGuard(Number(e.target.value))}
                className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-indigo-500"
              >
                <option value="">Choose a guard</option>
                {guards.map((guard) => (
                  <option key={guard.id} value={guard.id}>
                    {guard.fullName} - {guard.identifierCode}
                  </option>
                ))}
              </select>
            </div>

            {/* Effective Dates */}
            <div className="grid grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Effective From
                </label>
                <input
                  type="date"
                  value={effectiveFrom}
                  onChange={(e) => handleDateChange("from", e.target.value)}
                  onBlur={(e) => {
                    if (e.target.value && e.target.value < currentDate) {
                      toast.error("Effective From date cannot be in the past");
                      setEffectiveFrom(currentDate);
                    }
                  }}
                  min={currentDate}
                  className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-indigo-500"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Effective To
                </label>
                <input
                  type="date"
                  value={effectiveTo}
                  onChange={(e) => handleDateChange("to", e.target.value)}
                  onBlur={(e) => {
                    if (e.target.value && e.target.value < currentDate) {
                      toast.error("Effective To date cannot be in the past");
                      setEffectiveTo(currentDate);
                    }
                  }}
                  min={currentDate}
                  className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-indigo-500"
                />
              </div>
            </div>

            {/* Day Schedules */}
            <div>
              <div className="flex items-center justify-between mb-4">
                <h3 className="text-lg font-semibold text-gray-800">
                  Day Schedules
                </h3>
                <button
                  onClick={handleAddSchedule}
                  className="px-4 py-2 bg-indigo-600 text-white rounded-md hover:bg-indigo-700 transition"
                >
                  Add Schedule
                </button>
              </div>

              {daySchedules.length === 0 ? (
                <div className="text-center py-8 text-gray-500">
                  <FaCalendarAlt className="mx-auto text-4xl text-gray-300 mb-4" />
                  <p>No schedules added yet</p>
                </div>
              ) : (
                <div className="space-y-3">
                  {daySchedules.map((schedule, index) => (
                    <div
                      key={index}
                      className="p-4 border border-gray-200 rounded-lg"
                    >
                      <div className="flex items-center justify-between mb-3">
                        <h4 className="font-medium text-gray-800">
                          Schedule {index + 1}
                        </h4>
                        <button
                          onClick={() => handleRemoveSchedule(index)}
                          className="text-red-600 hover:text-red-800"
                        >
                          <FaTimes />
                        </button>
                      </div>

                      <div className="grid grid-cols-2 gap-4">
                        <div>
                          <label className="block text-sm font-medium text-gray-700 mb-1">
                            Start Time
                          </label>
                          <input
                            type="time"
                            value={schedule.startTime.substring(0, 5)}
                            onChange={(e) =>
                              handleUpdateSchedule(
                                index,
                                "startTime",
                                e.target.value + ":00"
                              )
                            }
                            className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-indigo-500"
                          />
                        </div>

                        <div>
                          <label className="block text-sm font-medium text-gray-700 mb-1">
                            End Time
                          </label>
                          <input
                            type="time"
                            value={schedule.endTime.substring(0, 5)}
                            onChange={(e) =>
                              handleUpdateSchedule(
                                index,
                                "endTime",
                                e.target.value + ":00"
                              )
                            }
                            className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-indigo-500"
                          />
                        </div>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>

            {/* Action Buttons */}
            <div className="flex justify-end gap-3 pt-4">
              <button
                onClick={onClose}
                className="px-4 py-2 border border-gray-300 text-gray-700 rounded-md hover:bg-gray-50 transition"
              >
                Cancel
              </button>
              <button
                onClick={handleSubmit}
                disabled={creating}
                className="px-4 py-2 bg-indigo-600 text-white rounded-md hover:bg-indigo-700 transition disabled:bg-gray-300 disabled:cursor-not-allowed"
              >
                {creating ? "Creating..." : "Create Schedule"}
              </button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

export default AssignGuardModal;
