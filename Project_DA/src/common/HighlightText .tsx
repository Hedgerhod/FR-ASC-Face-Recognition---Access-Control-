import React from "react";

const HighlightText = ({
    children,
    type = "lock",
}: {
    children: React.ReactNode;
    type?: "lock" | "open";
}) => (
    <span
        className={`font-bold ${
            type === "lock" ? "text-blue-600" : "text-green-600"
        }`}
    >
        {children}
    </span>
);

export default HighlightText;
