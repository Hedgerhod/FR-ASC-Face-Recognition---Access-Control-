import type { JSX } from "react";

export interface IModelConfirmProps {
    title: string;
    detail: string;
    status: EModelConfirmStatus;
    handleAccessConfirmModel: () => void;
    handleCloseConfirmModel: () => void;
}

export const enum EModelConfirmStatus {
    SUCCESS = "success",
    INFORMATION = "information",
    WARNING = "warning",
}

export interface IModelConfirmObjectElement {
    icon: JSX.Element;
    styleButton: string;
    titleButton: string;
    ringColor: string;
    iconBg: string;
}
