import ModelConfirm from "@/common/ModelConfirm";
import type { IInputElement } from "@/types/common.type";
import { EModelConfirmStatus } from "@/types/modelConfirm.type";
import React, { useState, type ChangeEvent } from "react";
import { IoIosSave } from "react-icons/io";
import { LiaEdit } from "react-icons/lia";
import { MdOutlineCancel } from "react-icons/md";

const InfoRow = React.memo(
    ({ label, value, type, unEdit, classNameElement }: IInputElement) => {
        const [isEditing, setIsEditing] = useState<boolean>(false);
        const [editValue, setEditValue] = useState<string>(value);
        const [showConfirm, setShowConfirm] = useState<boolean>(false);

        const handleEditClick = () => {
            setIsEditing(true);
        };

        const handleSaveClick = () => {
            setShowConfirm(true);
        };

        const handleEditCancel = () => {
            setEditValue(value);
            setIsEditing(false);
        };

        const handleEditValueChange = (e: ChangeEvent<HTMLInputElement>) => {
            setEditValue(e.target.value);
        };

        const handleConfirm = () => {
            setIsEditing(false);
            setShowConfirm(false);
        };

        const handleCancelConfirm = () => {
            setShowConfirm(false);
        };

        return (
            <div className="grid grid-cols-[150px_1fr_auto] items-center gap-4 py-2 border-b border-gray-100 max-[1075px]:flex max-[1075px]:flex-col">
                <label className="text-gray-500 text-sm">{label}:</label>

                {isEditing ? (
                    <input
                        className="border rounded px-3 py-1 text-sm w-full ring-1 ring-indigo-200 focus:ring-indigo-400 outline-none transition"
                        title={label}
                        type={type}
                        value={editValue}
                        onChange={handleEditValueChange}
                        autoFocus
                    />
                ) : (
                    <span
                        className={`font-semibold text-sm text-gray-800 ${classNameElement}`}
                    >
                        {value}
                    </span>
                )}

                {unEdit && (
                    <div className="flex gap-2">
                        <button
                            className={`text-xs px-3 py-1 rounded-md transition-all duration-200 shadow-sm hover:cursor-pointer ${
                                isEditing
                                    ? "bg-green-500 text-white hover:bg-green-600 ring-green-300 ring-1"
                                    : "bg-indigo-50 text-indigo-600 hover:bg-indigo-100 ring-indigo-200 ring-1"
                            }`}
                            onClick={
                                isEditing ? handleSaveClick : handleEditClick
                            }
                        >
                            {isEditing ? (
                                <span className="flex items-center gap-1">
                                    <IoIosSave />
                                    Save
                                </span>
                            ) : (
                                <span className="flex items-center gap-1">
                                    <LiaEdit />
                                    Edit
                                </span>
                            )}
                        </button>

                        {isEditing && (
                            <button
                                className="text-xs px-3 py-1 rounded-md transition-all duration-200 bg-gray-100 text-gray-600 hover:bg-gray-200 ring-1 ring-gray-300 shadow-sm hover:cursor-pointer flex items-center gap-1"
                                onClick={handleEditCancel}
                            >
                                <MdOutlineCancel />
                                Cancel
                            </button>
                        )}
                    </div>
                )}

                {showConfirm && (
                    <ModelConfirm
                        title="Confirm Change"
                        detail="Are you sure you want to save changes?"
                        status={EModelConfirmStatus.INFORMATION}
                        handleAccessConfirmModel={handleConfirm}
                        handleCloseConfirmModel={handleCancelConfirm}
                    />
                )}
            </div>
        );
    }
);

export default InfoRow;
