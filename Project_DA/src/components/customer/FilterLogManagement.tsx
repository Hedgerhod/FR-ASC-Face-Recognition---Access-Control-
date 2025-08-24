import { FaFilter, FaTimes } from "react-icons/fa";
import { FiCalendar, FiMapPin } from "react-icons/fi";
import type { IOption } from "@/common/SelectField";
import SelectMuilti from "@/common/SelectMuilti";
import { motion } from "framer-motion";
import { useEffect, type ChangeEvent } from "react";
import { useDispatch, useSelector } from "react-redux";
import type { AppDispatch } from "@/store/store";
import { useParams } from "react-router";
import { fetchAllControlPointByCustomerPackageThunk } from "@/pages/CustomerPage/ControlPoint/ControlPoint.thunk";
import { selectListControlPointByCustomerPackageID } from "@/pages/CustomerPage/ControlPoint/ControlPoint.slice";
import type { IBECreateControlPoint } from "@/types/controlPoint.type";
import { selectStaticAccessLog } from "@/pages/CustomerPage/LogManagement/LogManagement.slice";
import { EAccessResult } from "@/data/accessControl.data";
import {
    EAccessDirection,
    type IFilterDataAccessLog,
} from "@/types/accessControl.type";

interface IFilterLogManagementProps {
    elementFilter: Partial<IFilterDataAccessLog>;
    onChangeFilter: (newFilter: Partial<IFilterDataAccessLog>) => void;
    handleFilter: () => void;
    handleResetFilter: () => void;
}

const FilterLogManagement = ({
    elementFilter,
    onChangeFilter,
    handleFilter,
    handleResetFilter,
}: IFilterLogManagementProps) => {
    const dispatch = useDispatch<AppDispatch>();
    const param = useParams();
    const { customerPackageId } = param;

    useEffect(() => {
        dispatch(
            fetchAllControlPointByCustomerPackageThunk(+customerPackageId!)
        );
    }, []);
    const listControlPointByCustomerPackageId = useSelector(
        selectListControlPointByCustomerPackageID
    );
    const listSelectControlPoint: IOption[] =
        listControlPointByCustomerPackageId.map(
            (controlPoint: IBECreateControlPoint) => {
                return {
                    value: String(controlPoint.id),
                    label: controlPoint.name,
                };
            }
        );
    const handlePickFilter = (e: ChangeEvent<HTMLInputElement>) => {
        const { name, value } = e.target;
        onChangeFilter({ ...elementFilter, [name]: value });
    };

    const handleChoiceFilterControlPoint = (controlPoint: IOption) => {
        onChangeFilter({
            ...elementFilter,
            controlPointId: +controlPoint.value,
        });
    };

    return (
        <motion.aside
            initial={{ x: -100, opacity: 0 }}
            animate={{ x: 0, opacity: 1 }}
            exit={{ x: -100, opacity: 0 }}
            transition={{ duration: 0.3, ease: "easeInOut" }}
            className="lg:w-80 bg-white border-r border-gray-100 p-6 hidden lg:block"
        >
            <div className="flex items-center justify-between mb-6">
                <div className="flex items-center space-x-3">
                    <FaFilter className="text-blue-600 text-lg" />
                    <h2 className="text-lg font-semibold text-gray-800">
                        Filters
                    </h2>
                </div>
            </div>

            <div className="space-y-6">
                <div className="bg-gray-50 rounded-xl p-3 border border-gray-200">
                    <h3 className="text-sm font-medium text-gray-700 mb-3 flex items-center">
                        <span className="w-2 h-2 bg-blue-500 rounded-full mr-2"></span>
                        Access Status
                    </h3>
                    <div className="space-y-1">
                        <label className="flex items-center space-x-3 p-2 rounded-lg hover:bg-gray-100 transition-colors cursor-pointer">
                            <div className="relative">
                                <input
                                    type="radio"
                                    name="accessResult"
                                    value={EAccessResult.GRANTED}
                                    checked={
                                        elementFilter?.accessResult ===
                                        EAccessResult.GRANTED
                                    }
                                    onChange={handlePickFilter}
                                />
                            </div>
                            <span className="text-sm font-medium text-gray-700">
                                Granted
                            </span>
                        </label>
                        <label className="flex items-center space-x-3 p-2 rounded-lg hover:bg-gray-100 transition-colors cursor-pointer">
                            <div className="relative">
                                <input
                                    type="radio"
                                    name="accessResult"
                                    value={EAccessResult.DENIED}
                                    checked={
                                        elementFilter?.accessResult ===
                                        EAccessResult.DENIED
                                    }
                                    onChange={handlePickFilter}
                                />
                            </div>
                            <span className="text-sm font-medium text-gray-700">
                                Denied
                            </span>
                        </label>
                    </div>
                </div>

                <div className="bg-gray-50 rounded-xl p-3 border border-gray-200">
                    <h3 className="text-sm font-medium text-gray-700 mb-3 flex items-center">
                        <span className="w-2 h-2 bg-purple-500 rounded-full mr-2"></span>
                        Control Points
                    </h3>
                    <SelectMuilti
                        id="controlPoint"
                        isMulti={false}
                        options={listSelectControlPoint}
                        placeholder={
                            <div className="flex items-center text-gray-400">
                                <FiMapPin className="mr-2" />
                                <span>Select control point</span>
                            </div>
                        }
                        valueProps={
                            elementFilter?.controlPointId
                                ? listSelectControlPoint.find(
                                      (option) =>
                                          +option.value ===
                                          elementFilter?.controlPointId
                                  )
                                : undefined
                        }
                        onChangeSelect={
                            handleChoiceFilterControlPoint as (
                                values: IOption | readonly IOption[] | null
                            ) => void
                        }
                    />
                </div>
                <div className="bg-gray-50 rounded-xl p-3 border border-gray-200">
                    <h3 className="text-sm font-medium text-gray-700 mb-3 flex items-center">
                        <span className="w-2 h-2 bg-cyan-500 rounded-full mr-2"></span>
                        Access Direction
                    </h3>
                    <div className="space-y-1">
                        <label className="flex items-center space-x-3 p-2 rounded-lg hover:bg-gray-100 transition-colors cursor-pointer">
                            <div className="relative">
                                <input
                                    type="radio"
                                    name="accessDirection"
                                    value={EAccessDirection.CHECK_IN}
                                    checked={
                                        elementFilter?.accessDirection ===
                                        EAccessDirection.CHECK_IN
                                    }
                                    onChange={handlePickFilter}
                                />
                            </div>
                            <span className="text-sm font-medium text-gray-700">
                                Check In
                            </span>
                        </label>
                        <label className="flex items-center space-x-3 p-2 rounded-lg hover:bg-gray-100 transition-colors cursor-pointer">
                            <div className="relative">
                                <input
                                    type="radio"
                                    name="accessDirection"
                                    value={EAccessDirection.CHECK_OUT}
                                    checked={
                                        elementFilter?.accessDirection ===
                                        EAccessDirection.CHECK_OUT
                                    }
                                    onChange={handlePickFilter}
                                />
                            </div>
                            <span className="text-sm font-medium text-gray-700">
                                Check Out
                            </span>
                        </label>
                    </div>
                </div>
                <div className="bg-gray-50 rounded-xl p-4 border border-gray-200">
                    <h3 className="text-sm font-medium text-gray-700 mb-3 flex items-center">
                        <span className="w-2 h-2 bg-amber-500 rounded-full mr-2"></span>
                        Time Range
                    </h3>
                    <div className="grid grid-cols-2 gap-4">
                        <div className="flex flex-col space-y-1">
                            <label
                                htmlFor="start-date"
                                className="text-sm font-medium text-gray-700 flex items-center"
                            >
                                <FiCalendar className="mr-2 text-gray-400" />
                                Start Date
                            </label>
                            <div className="relative">
                                <input
                                    id="start-date"
                                    type="datetime-local"
                                    name="startTime"
                                    onChange={handlePickFilter}
                                    value={elementFilter?.startTime ?? ""}
                                    className="w-full pl-2 pr-3 py-2.5 border border-gray-300 rounded-lg bg-white text-sm focus:ring-2 focus:ring-blue-500 focus:border-blue-500 hover:border-blue-400 transition-all shadow-sm"
                                />
                            </div>
                        </div>

                        <div className="flex flex-col space-y-1">
                            <label
                                htmlFor="end-date"
                                className="text-sm font-medium text-gray-700 flex items-center"
                            >
                                <FiCalendar className="mr-2 text-gray-400" />
                                End Date
                            </label>
                            <div className="relative">
                                <input
                                    id="end-date"
                                    type="datetime-local"
                                    name="endTime"
                                    onChange={handlePickFilter}
                                    value={elementFilter?.endTime ?? ""}
                                    className="w-full pl-2 pr-3 py-2.5 border border-gray-300 rounded-lg bg-white text-sm focus:ring-2 focus:ring-blue-500 focus:border-blue-500 hover:border-blue-400 transition-all shadow-sm"
                                />
                            </div>
                        </div>
                    </div>
                </div>

                <div className="grid grid-cols-2 gap-3">
                    <button
                        className="hover:cursor-pointer w-full bg-white border border-gray-300 text-gray-700 py-2.5 px-4 rounded-lg text-sm font-medium hover:bg-gray-50 hover:border-gray-400 transition-colors flex items-center justify-center"
                        onClick={handleResetFilter}
                    >
                        <FaTimes className="mr-2" />
                        Reset
                    </button>
                    <button
                        className="hover:cursor-pointer w-full bg-blue-600 text-white py-2.5 px-4 rounded-lg text-sm font-medium hover:bg-blue-700 transition-colors flex items-center justify-center"
                        onClick={handleFilter}
                    >
                        <FaFilter className="mr-2" />
                        Apply
                    </button>
                </div>
            </div>
        </motion.aside>
    );
};

export default FilterLogManagement;
