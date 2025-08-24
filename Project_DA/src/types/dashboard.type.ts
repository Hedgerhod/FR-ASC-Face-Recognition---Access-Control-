import { array, number, object, record, string, type Decoder } from "decoders";
export interface IDataStatisticDashboard {
    totalAccess: number;
    successfulAccess: number;
    failedAccess: number;
    uniqueUsers: number;
    successRate: number;
    failureRate: number;
    averageAccessPerUser: number;
    controlPointCount: number;
}

export const dataStatisticDashboardDecoder: Decoder<IDataStatisticDashboard> =
    object({
        totalAccess: number,
        successfulAccess: number,
        failedAccess: number,
        uniqueUsers: number,
        successRate: number,
        failureRate: number,
        averageAccessPerUser: number,
        controlPointCount: number,
    });

export interface IDataTopControlPoints {
    topControlPoints: Record<string, number>;
    totalControlPoints: number;
    limit: number;
}

export const dataTopControlPointsDecoder: Decoder<IDataTopControlPoints> =
    object({
        topControlPoints: record(string, number),
        totalControlPoints: number,
        limit: number,
    });

export interface IDataDailyTrends {
    dailyTrends: Record<string, number>;
    periodType: string;
    totalDays: number;
    averagePerDay: number;
}

export const dataDailyTrendsDecoder: Decoder<IDataDailyTrends> = object({
    dailyTrends: record(string, number),
    periodType: string,
    totalDays: number,
    averagePerDay: number,
});

export interface IDataPeakHours {
    peakHour: string;
    peakCount: number;
    accessByHour: Record<string, number>;
    morningRush: number;
    lunchTime: number;
    eveningRush: number;
    nightTime: number;
}

export const dataPeakHoursDecoder: Decoder<IDataPeakHours> = object({
    peakHour: string,
    peakCount: number,
    accessByHour: record(string, number),
    morningRush: number,
    lunchTime: number,
    eveningRush: number,
    nightTime: number,
});

export interface IPackageType {
    packageTypeId: number;
    packageName: string;
    maxUsers: number;
    maxFacesScansPerMonth: number;
    status: string;
    createdAt: string;
    updatedAt: string;
    packageCount: number;
}
export const packageTypeDecoder: Decoder<IPackageType> = object({
    packageTypeId: number,
    packageName: string,
    maxUsers: number,
    maxFacesScansPerMonth: number,
    status: string,
    createdAt: string,
    updatedAt: string,
    packageCount: number,
});
export interface IPopularPackagesAdmin {
    packageTypes: IPackageType[];
}

export const popularPackagesAdminDecoder: Decoder<IPopularPackagesAdmin> =
    object({
        packageTypes: array(packageTypeDecoder),
    });

export interface IAverageRetention {
    customerId: number;
    firstPayment: string;
    lastPayment: string;
    retentionDays: number;
}
export const averageRetentionDecoder: Decoder<IAverageRetention> = object({
    customerId: number,
    firstPayment: string,
    lastPayment: string,
    retentionDays: number,
});

export interface ITotalRevenue {
    totalRevenue: number;
}
export const totalRevenueDecoder: Decoder<ITotalRevenue> = object({
    totalRevenue: number,
});

export interface IFilterDashboard {
    customerPackageId: number;
    controlPointId: number;
    controlPointIds: number[];
    userId: number;
    startDate: string;
    endDate: string;
}
