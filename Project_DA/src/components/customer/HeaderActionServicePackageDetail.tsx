import {
  E_STATUS_PACKAGE,
  type IDataChildrenBERegisterPackage,
} from "@/types/servicePacket";
import { calculateDay } from "@/utils/utils";
import { Edit3, RotateCcw } from "lucide-react";
import { memo } from "react";
import { MdUpgrade } from "react-icons/md";
interface IHeaderActionServicePackageDetailProps {
  data: IDataChildrenBERegisterPackage;
  updatePackage: () => void;
  renewPackage: () => void;
  editPackage: () => void;
}
const HeaderActionServicePackageDetail = memo(
  ({
    data,
    updatePackage,
    renewPackage,
    editPackage,
  }: IHeaderActionServicePackageDetailProps) => {
    return (
      <div className="flex flex-wrap gap-4 mb-5 justify-between">
        <div>
          <h1 className="text-3xl font-bold text-slate-800 mb-2">
            Package Overview
          </h1>
          <p className="text-slate-600">
            Complete service package management and insights
          </p>
        </div>
        <div className="flex gap-4 items-center ">
          {data.status === E_STATUS_PACKAGE.Active && (
            <button
              className="hover:cursor-pointer bg-white text-slate-700 px-8 py-4 border-2 border-slate-200 rounded-2xl font-semibold flex items-center gap-3 hover:bg-slate-100 hover:text-indigo-700 transition-all duration-300 hover:scale-105 shadow-md hover:shadow-indigo-100"
              onClick={editPackage}
            >
              <Edit3 className="w-5 h-5" />
              <span className="max-[650px]:hidden">Edit Package</span>
            </button>
          )}
          <button
            className={`px-8 py-4 rounded-2xl font-semibold flex items-center gap-3 transition-all duration-300 shadow-lg 
                                ${
                                  calculateDay(data.endDate) > 7
                                    ? "bg-gray-400 cursor-not-allowed text-white"
                                    : "bg-indigo-600 hover:bg-indigo-700 text-white hover:scale-105 hover:shadow-indigo-300 cursor-pointer"
                                }
                            `}
            title={
              calculateDay(data.endDate) > 7
                ? "Deadline less than 7 is renewed"
                : "Renew"
            }
            disabled={calculateDay(data.endDate) > 7}
            onClick={renewPackage}
          >
            <RotateCcw className="w-5 h-5" />
            <span className="max-[650px]:hidden">Renew Package</span>
          </button>
          {data.status === E_STATUS_PACKAGE.Active && (
            <button
              className="hover:cursor-pointer bg-gradient-to-r from-teal-400 to-cyan-500 text-white px-8 py-4 rounded-2xl font-semibold flex items-center gap-2 transition-all duration-300 hover:scale-105 shadow-md hover:shadow-cyan-500/50"
              onClick={updatePackage}
            >
              <MdUpgrade className="w-6 h-6" />
              <span className="max-[650px]:hidden">Upgrade Package</span>
            </button>
          )}
        </div>
      </div>
    );
  }
);

export default HeaderActionServicePackageDetail;
