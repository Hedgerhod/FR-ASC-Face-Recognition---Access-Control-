import type {
    IReasonsDeactivate,
    IStepDeactivate,
} from "@/types/servicePacket";

export const steps: IStepDeactivate[] = [
    {
        id: 1,
        title: "Select Reason",
    },
    {
        id: 2,
        title: "Confirm Details",
    },
    {
        id: 3,
        title: "Final Confirmation",
    },
];

export const reasons: IReasonsDeactivate[] = [
    {
        id: "cost",
        label: "Cost optimization",
        description: "Reducing expenses",
    },
    {
        id: "unused",
        label: "Package not being used",
        description: "Low or no usage detected",
    },
    {
        id: "upgrade",
        label: "Upgrading to different package",
        description: "Moving to a better option",
    },
    { id: "other", label: "Other", description: "Custom reason" },
];

export const stepsUpdatePackage: IStepDeactivate[] = [
    {
        id: 1,
        title: "Review Package Upgrade",
    },
    {
        id: 2,
        title: "Confirm & Proceed",
    },
];
