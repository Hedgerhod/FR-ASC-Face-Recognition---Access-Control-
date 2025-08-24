import type { ReactElement } from "react";

interface ICardProps {
    idx: string | number;
    title: string;
    bg: string;
    value?: string;
    icon?: ReactElement;
    iconBg?: string;
    onClickCard?: () => void;
}

const Card = (props: ICardProps) => {
    return (
        <div
            key={props.idx}
            title={props.title}
            className={`${props.bg} rounded-xl px-4 py-3 sm:px-6 sm:py-4 flex items-center justify-between shadow w-full max-[600px]:max-w-[200px]`}
            onClick={props.onClickCard}
        >
            <div className="flex flex-col">
                <p className="text-sm text-gray-500 truncate max-[600px]:hidden">
                    {props.title}
                </p>
                <p className="text-xl font-bold text-gray-800">{props.value}</p>
            </div>
            <div className={`${props.iconBg} rounded-full p-3 sm:p-3.5`}>
                {props.icon}
            </div>
        </div>
    );
};

export default Card;
