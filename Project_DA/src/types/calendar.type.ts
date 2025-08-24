import { array, boolean, number, object, string, type Decoder } from "decoders";

export enum DayOfWeek {
    SUN = 0,
    MON = 1,
    TUE = 2,
    WED = 3,
    THU = 4,
    FRI = 5,
    SAT = 6,
}
export enum EDay {
    Sunday,
    Monday,
    Tuesday,
    Wednesday,
    Thursday,
    Friday,
    Saturday,
}

export const dayMap: Record<string, DayOfWeek> = {
    SUN: DayOfWeek.SUN,
    MON: DayOfWeek.MON,
    TUE: DayOfWeek.TUE,
    WED: DayOfWeek.WED,
    THU: DayOfWeek.THU,
    FRI: DayOfWeek.FRI,
    SAT: DayOfWeek.SAT,
};

export interface IScheduleGuardDetail {
    id: string;
    guardId: number;
    guardName: string;
    controlPointId: number;
    controlPointName: string;
    dayOfWeek: string;
    startTime: string;
    endTime: string;
    effectiveFrom: string;
    effectiveTo: string;
}

export const scheduleGuardDetailDecoder: Decoder<IScheduleGuardDetail> = object(
    {
        id: string,
        guardId: number,
        guardName: string,
        controlPointId: number,
        controlPointName: string,
        dayOfWeek: string,
        startTime: string,
        endTime: string,
        effectiveFrom: string,
        effectiveTo: string,
    }
);

export interface IScheduleGuard {
    schedules: IScheduleGuardDetail[];
    fullAccessPermissions: string[];
    guardId: number;
    guardName: string;
    hasAnyAccess: boolean;
}

export const scheduleGuardDecoder: Decoder<IScheduleGuard> = object({
    schedules: array(scheduleGuardDetailDecoder),
    fullAccessPermissions: array(string),
    guardId: number,
    guardName: string,
    hasAnyAccess: boolean,
});
