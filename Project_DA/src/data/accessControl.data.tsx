import type {
    IAccessLogDetail,
    IFilterDataAccessLog,
    ISummaryAccessLog,
} from "@/types/accessControl.type";
import type { IBECreateControlPoint } from "@/types/controlPoint.type";
import type {
    IAverageRetention,
    IDataDailyTrends,
    IDataPeakHours,
    IDataStatisticDashboard,
    IPackageType,
} from "@/types/dashboard.type";
import type { ReactNode } from "react";
import { FaUserCheck, FaUserTimes } from "react-icons/fa";
import { IoMdTime } from "react-icons/io";
import { RiShieldUserLine } from "react-icons/ri";

export const initAccessControl: IAccessLogDetail = {
    id: 0,
    registeredPersonId: 0,
    personName: "",
    controlPointId: 0,
    controlPointName: "",
    accessTime: new Date(),
    accessResult: "",
    deviceId: "",
    notes: "",
    createdAt: new Date(),
    updatedAt: new Date(),
};
export const initStaticAccessLog: ISummaryAccessLog = {
    totalLogs: 0,
    grantedLogs: 0,
    deniedLogs: 0,
    activeToday: 0,
};

export enum EStaticAccessLog {
    totalLogs = "Total Logs",
    grantedLogs = "Granted",
    deniedLogs = "Denied",
    activeToday = "Active Today",
}
export interface IInfoCardAccessLog {
    label: string;
    icon: ReactNode;
}
export const infoCardAccessLog: IInfoCardAccessLog[] = [
    {
        label: "Total Logs",
        icon: (
            <div className="bg-blue-100 p-2 rounded-lg">
                <RiShieldUserLine className="text-blue-600" />
            </div>
        ),
    },
    {
        label: "Granted",
        icon: (
            <div className="bg-emerald-100 p-2 rounded-lg">
                <FaUserCheck className="text-emerald-600" />
            </div>
        ),
    },
    {
        label: "Denied",
        icon: (
            <div className="bg-rose-100 p-2 rounded-lg">
                <FaUserTimes className="text-rose-600" />
            </div>
        ),
    },
];

export enum EAccessResult {
    GRANTED = "GRANTED",
    DENIED = "DENIED",
}

export const initFilterDataAccessLog: IFilterDataAccessLog = {
    customerPackageId: 0,
    personId: 0,
    controlPointId: 0,
    accessResult: EAccessResult.GRANTED,
    startTime: "",
    endTime: "",
    personName: "",
    page: 0,
    size: 10,
};

export const initAccessibleControlPoint: IBECreateControlPoint = {
    id: 25,
    name: "Tầng 4",
    location: "Tầng 4",
    description: "Dãy trọ 4 phòng",
    customerPackageID: 14,
};

export const initDashBoardHome: IDataStatisticDashboard = {
    totalAccess: 0,
    successfulAccess: 0,
    failedAccess: 0,
    uniqueUsers: 0,
    successRate: 0,
    failureRate: 0,
    averageAccessPerUser: 0,
    controlPointCount: 0,
};

export const initTopControlPoints: Record<string, number> = {
    "Điểm k": 16,
    "Điểm đặc biệt của khu 3 ": 10,
    "Điểm A": 9,
    "Điểm B": 1,
};

export const initDataDailyTrend: IDataDailyTrends = {
    dailyTrends: {
        "2025-07-06": 4,
        "2025-07-08": 8,
        "2025-07-23": 4,
        "2025-07-27": 24,
        "2025-08-02": 4,
    },
    periodType: "daily",
    totalDays: 5,
    averagePerDay: 8.8,
};
export const initDataPeakHours: IDataPeakHours = {
    peakHour: "10:00",
    peakCount: 15,
    accessByHour: {
        hour_4: 3,
        hour_5: 9,
        hour_9: 4,
        hour_10: 15,
        hour_14: 3,
        hour_15: 6,
        hour_17: 4,
    },
    morningRush: 4,
    lunchTime: 0,
    eveningRush: 4,
    nightTime: 12,
};

export const initDataPopularPackages: IPackageType[] = [
    {
        packageTypeId: 0,
        packageName: "",
        maxUsers: 0,
        maxFacesScansPerMonth: 0,
        status: "",
        createdAt: "",
        updatedAt: "",
        packageCount: 1,
    },
];

export const initDataAverageRetention: IAverageRetention[] = [
    {
        customerId: 0,
        firstPayment: "",
        lastPayment: "",
        retentionDays: 0,
    },
];
