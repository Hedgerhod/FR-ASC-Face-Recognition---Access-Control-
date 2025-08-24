import { AnimatePresence, motion } from "framer-motion";
import {
    Calendar,
    Filter,
    Search,
    X,
    RefreshCw,
    CheckCircle,
} from "lucide-react";
import { useState } from "react";
import { CgClose } from "react-icons/cg";

const FilterDashBoard = () => {
    const [isOpenFilter, setIsOpenFilter] = useState<boolean>(false);

    const handleOpenFilter = () => {
        setIsOpenFilter(true);
    };

    const handleHideFilter = () => {
        setIsOpenFilter(false);
    };

    return (
        <div className="bg-white rounded-xl shadow-sm border border-gray-100 mb-6">
            <div className="flex items-center justify-between p-4 border-b border-gray-100">
                <div className="flex items-center space-x-2">
                    <Filter className="h-5 w-5 text-blue-600" />
                    <h3 className="text-lg font-semibold text-gray-900">
                        Filter Dashboard
                    </h3>
                </div>
                <div className="flex justify-center items-center gap-4">
                    {isOpenFilter ? (
                        <CgClose
                            className="h-5 w-5 text-gray-500 hover:cursor-pointer"
                            onClick={handleHideFilter}
                        />
                    ) : (
                        <Search
                            className="h-5 w-5 text-gray-500 hover:cursor-pointer"
                            onClick={handleOpenFilter}
                        />
                    )}
                </div>
            </div>

            {/* Filter Content */}
            <AnimatePresence>
                {isOpenFilter && (
                    <motion.div
                        className="p-6 bg-white rounded-xl shadow-sm overflow-hidden"
                        initial={{ y: -40, opacity: 0 }}
                        animate={{ y: 0, opacity: 1 }}
                        exit={{ y: -40, opacity: 0 }}
                        transition={{ duration: 0.25, ease: "easeInOut" }}
                    >
                        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4 mb-6">
                            <div className="space-y-2">
                                <label className="flex items-center text-sm font-medium text-gray-700">
                                    <Calendar className="h-4 w-4 mr-2 text-gray-500" />
                                    From Date
                                </label>
                                <input
                                    type="date"
                                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-colors focus:outline-none"
                                    placeholder="YYYY-MM-DD"
                                />
                            </div>

                            <div className="space-y-2">
                                <label className="flex items-center text-sm font-medium text-gray-700">
                                    <Calendar className="h-4 w-4 mr-2 text-gray-500" />
                                    End Date
                                </label>
                                <input
                                    type="date"
                                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-colors focus:outline-none"
                                    placeholder="YYYY-MM-DD"
                                />
                            </div>

                            <div className="space-y-2">
                                <label className="flex items-center text-sm font-medium text-gray-700">
                                    <CheckCircle className="h-4 w-4 mr-2 text-gray-500" />
                                    Access Results
                                </label>
                                <select className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-colors bg-white focus:outline-none">
                                    <option value="">
                                        -- Select status --
                                    </option>
                                    <option value="GRANTED">✅ Granted</option>
                                    <option value="DENIED">❌ Denied</option>
                                </select>
                            </div>

                            <div className="space-y-2">
                                <label className="flex items-center text-sm font-medium text-gray-700">
                                    <RefreshCw className="h-4 w-4 mr-2 text-gray-500" />
                                    Cycle Type
                                </label>
                                <select className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-colors bg-white focus:outline-none">
                                    <option value="daily">📅 By day</option>
                                    <option value="weekly">📊 By week</option>
                                    <option value="monthly">
                                        📈 By monthly
                                    </option>
                                </select>
                            </div>
                        </div>

                        <div className="flex items-center justify-between pt-4 border-t border-gray-100">
                            <div className="flex items-center space-x-2 text-sm text-gray-600">
                                <div className="w-2 h-2 bg-green-500 rounded-full"></div>
                                <span>
                                    Can filter by multiple criteria at the same
                                    time
                                </span>
                            </div>

                            <div className="flex items-center space-x-3">
                                <button className="hover:cursor-pointer flex items-center space-x-2 px-4 py-2 text-gray-600 border border-gray-300 rounded-lg hover:bg-gray-50 transition-colors focus:outline-none">
                                    <X className="h-4 w-4" />
                                    <span>Clear filter</span>
                                </button>

                                <button className="hover:cursor-pointer flex items-center space-x-2 px-6 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors shadow-sm focus:outline-none">
                                    <Search className="h-4 w-4" />
                                    <span>Apply filter</span>
                                </button>
                            </div>
                        </div>

                        <div className="mt-4 pt-4 border-t border-gray-100">
                            <p className="text-sm font-medium text-gray-700 mb-3">
                                Quick Filter:
                            </p>
                            <div className="flex flex-wrap gap-2">
                                <button className="hover:cursor-pointer px-3 py-1 bg-blue-50 text-blue-700 rounded-full text-sm hover:bg-blue-100 transition-colors">
                                    📅 Today
                                </button>
                                <button className="hover:cursor-pointer px-3 py-1 bg-green-50 text-green-700 rounded-full text-sm hover:bg-green-100 transition-colors">
                                    📊 Last 7 days
                                </button>
                                <button className="hover:cursor-pointer px-3 py-1 bg-purple-50 text-purple-700 rounded-full text-sm hover:bg-purple-100 transition-colors">
                                    📈 Last 30 days
                                </button>
                                <button className="hover:cursor-pointer px-3 py-1 bg-orange-50 text-orange-700 rounded-full text-sm hover:bg-orange-100 transition-colors">
                                    ✅ Only success
                                </button>
                                <button className="hover:cursor-pointer px-3 py-1 bg-red-50 text-red-700 rounded-full text-sm hover:bg-red-100 transition-colors">
                                    ❌ Just fail
                                </button>
                            </div>
                        </div>
                    </motion.div>
                )}
            </AnimatePresence>
        </div>
    );
};

export default FilterDashBoard;
