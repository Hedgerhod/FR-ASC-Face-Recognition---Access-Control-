import { useParams } from "react-router";
import { format } from "date-fns";
import { jwtDecode } from "jwt-decode";
import type { IFilter, IPackageOption } from "@/types/common.type";
import { dayMap, type IScheduleGuardDetail } from "@/types/calendar.type";

type PageItem = number | "...";

export const getVisiblePages = (
    currentPage: number,
    totalPage: number,
    siblingCount = 1
): PageItem[] => {
    const DOTS: PageItem = "...";
    const totalNumbers: number = siblingCount * 2 + 5;
    const pages: PageItem[] = [];
    if (totalPage < totalNumbers) {
        return Array.from({ length: totalPage }, (_, i) => i + 1);
    }
    const leftSibling = Math.max(currentPage - siblingCount, 1);
    const rightSibling = Math.min(totalPage, currentPage + siblingCount);

    const showLeftDots = leftSibling > 2;
    const showRightDots = rightSibling < totalPage - 1;
    if (!showLeftDots && showRightDots) {
        const leftPage = Array.from({ length: 4 }, (_, i) => i + 1);
        return [...leftPage, DOTS, totalPage];
    }
    if (showLeftDots && !showRightDots) {
        const rightPages = Array.from(
            { length: 4 },
            (_, i) => totalPage - 4 + 1 + i
        );
        return [1, DOTS, ...rightPages];
    }

    if (showLeftDots && showRightDots) {
        const middlePages = Array.from(
            { length: 2 * siblingCount + 1 },
            (_, i) => leftSibling + i
        );
        return [1, DOTS, ...middlePages, DOTS, totalPage];
    }

    return pages;
};

export const formatDate = (dateString: Date) => {
    return new Date(dateString).toLocaleDateString("vi-VN", {
        year: "numeric",
        month: "2-digit",
        day: "2-digit",
        hour: "2-digit",
        minute: "2-digit",
    });
};
export const formatDateValue = (date: Date) => {
    return format(date, "yyyy-MM-dd");
};
export const formatDateValueDDMMYYYY = (date: string) => {
    return format(date, "dd-MM-yyyy");
};
export const useRouteId = (): number | null => {
    const { id } = useParams<{ id?: string }>();
    const idNumber = Number(id);
    return id && !isNaN(idNumber) ? idNumber : null;
};

export const getBadgeColorClass = (index: number): string => {
    const colorSchemes = [
        {
            bg: "bg-blue-100",
            text: "text-blue-800",
            hover: "hover:bg-blue-200",
        },
        {
            bg: "bg-green-100",
            text: "text-green-800",
            hover: "hover:bg-green-200",
        },
        {
            bg: "bg-purple-100",
            text: "text-purple-800",
            hover: "hover:bg-purple-200",
        },
        {
            bg: "bg-yellow-100",
            text: "text-yellow-800",
            hover: "hover:bg-yellow-200",
        },
        {
            bg: "bg-pink-100",
            text: "text-pink-800",
            hover: "hover:bg-pink-200",
        },
    ];
    const color = colorSchemes[index % colorSchemes.length];
    return `${color.bg} ${color.text} ${color.hover}`;
};

export const isTokenValid = (token: string) => {
    try {
        const { exp } = jwtDecode(token);
        return exp! * 1000 > Date.now();
    } catch {
        return false;
    }
};

export const handleConvertDateArrayNumber = (arrayDate: number[]): string => {
    const newDate: string = [...arrayDate].reverse().join("/");
    return newDate;
};

export const formatCurrency = (amount: number) => {
    return new Intl.NumberFormat("vi-VN", {
        style: "currency",
        currency: "VND",
    }).format(amount);
};

export const calculateDiscount = (
    option: IPackageOption,
    baseOption: IPackageOption
) => {
    if (option.durationMonths <= baseOption.durationMonths) return 0;
    const basePrice = baseOption.fee * option.durationMonths;
    return Math.round(((basePrice - option.fee) / basePrice) * 100);
};

export const handleGetCharacterString = (value: string) => {
    return value
        .split(" ")
        .map((name) => name[0])
        .join("");
};
export const getUrlMultiFilter = (elementFilter: IFilter) => {
    let valueURL: string = "";
    for (const key in elementFilter) {
        if (Object.prototype.hasOwnProperty.call(elementFilter, key)) {
            valueURL += `${key}=${elementFilter[key]}&`;
        }
    }
    return valueURL;
};
export const calculateMonths = (
    startDateStr: string,
    endDateStr: string
): number => {
    const startDate = new Date(startDateStr);
    const endDate = new Date(endDateStr);

    const startYear = startDate.getFullYear();
    const startMonth = startDate.getMonth();
    const endYear = endDate.getFullYear();
    const endMonth = endDate.getMonth();

    const months = (endYear - startYear) * 12 + (endMonth - startMonth);
    return months;
};

export const calculateDay = (endDateStr: string): number => {
    const startDate = new Date();
    const endDate = new Date(endDateStr);

    startDate.setHours(0, 0, 0, 0);
    endDate.setHours(0, 0, 0, 0);

    const diffTime = endDate.getTime() - startDate.getTime();

    const day = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
    return day;
};
export const calculateDayPackage = (
    startDateStr: string,
    endDateStr: string
): number => {
    const startDate = new Date(startDateStr);
    const endDate = new Date(endDateStr);

    startDate.setHours(0, 0, 0, 0);
    endDate.setHours(0, 0, 0, 0);

    const diffTime = endDate.getTime() - startDate.getTime();

    const day = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
    return day;
};

export const calculatePercentUsePackage = (
    userFree: number,
    dayPackage: number
): number => {
    return Math.ceil((userFree * 100) / dayPackage);
};

export const formatedHHMMDDMMYYYY = (date: Date): string => {
    const hours = date.getHours().toString().padStart(2, "0");
    const minutes = date.getMinutes().toString().padStart(2, "0");
    const dayIn = date.getDate().toString().padStart(2, "0");
    const month = (date.getMonth() + 1).toString().padStart(2, "0");
    const year = date.getFullYear();

    const formatted = `${hours}:${minutes} ${dayIn}/${month}/${year}`;
    return formatted;
};

export const handleCalculatePercentTopControlPoint = (
    countControlPoint: number,
    topControlPoints: Record<string, number>
): number => {
    let totalCount = 0;
    Object.entries(topControlPoints).map(([, count]) => {
        totalCount += count;
    });
    return (countControlPoint * 100) / totalCount;
};

export const getRandomColor = () =>
    `#${Math.floor(Math.random() * 16777215)
        .toString(16)
        .padStart(6, "0")}`;

export const convertSchedulesToEvents = (schedules: IScheduleGuardDetail[]) => {
    return schedules.map((item, index) => ({
        title: `${item.controlPointName}`,
        daysOfWeek: [dayMap[item.dayOfWeek as keyof typeof dayMap]],
        startTime: item.startTime,
        endTime: item.endTime,
        startRecur: item.effectiveFrom,
        endRecur: item.effectiveTo,
        id: item.id,
        className: index % 2 === 0 ? "event-even" : "event-odd",
        controlPointId: item.controlPointId,
        guardName: item.guardName,
    }));
};

export const maskText = (text: string, isVisible: boolean) => {
    if (isVisible) return text;
    return "*".repeat(Math.min(text.length, 12));
};
