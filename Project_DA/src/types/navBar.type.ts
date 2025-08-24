import type { ReactNode } from "react";

export interface IListItemNav {
    icon: ReactNode;
    label: string;
    active?: boolean;
    to: string;
}
