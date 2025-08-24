import type { IDataChildrenBERegisterPackage } from "@/types/servicePacket";
import SectionHeaderServicePackage from "./SectionHeaderServicePackage";
import { User, User2 } from "lucide-react";
import InfoRowServicePackage from "./InfoRowServicePackage";
import { FaServicestack } from "react-icons/fa";
import { calculatePercentUsePackage } from "@/utils/utils";

export interface IPackageDetailTableProps {
  isPremium: boolean;
  data: IDataChildrenBERegisterPackage;
}
const PackageDetailTable = ({ isPremium, data }: IPackageDetailTableProps) => {
  return (
    <div
      className={`bg-white rounded-3xl shadow-lg border ${
        isPremium ? "border-amber-200" : "border-slate-200"
      } p-8 transition-transform duration-300 hover:scale-[1.01] font-[roboto]`}
    >
      <SectionHeaderServicePackage
        icon={
          <User
            className={`w-6 h-6 ${
              isPremium ? "text-yellow-500" : "text-indigo-500"
            }`}
          />
        }
        title="Package Details"
      />
      <div className="space-y-6">
        <InfoRowServicePackage
          label="Max Users"
          icon={<User2 className="w-4 h-4" />}
          value={data.maxUsers}
        />
        <InfoRowServicePackage
          label="Billing Cycle"
          icon={<FaServicestack className="w-4 h-4" />}
          value="Monthly"
        />
        <div className="flex justify-between items-center py-3">
          <span className="text-slate-600 font-medium">
            Availability Face Scan
          </span>
          <div className="flex items-center gap-3">
            <div className="w-24 h-2 bg-slate-200 rounded-full overflow-hidden relative">
              <div
                className="absolute left-0 top-0 h-full rounded-full bg-gradient-to-r from-indigo-500 to-purple-600 animate-pulse"
                style={{
                  width:
                    calculatePercentUsePackage(
                      data.usedFacesScans,
                      data.maxFacesScansPerMonth
                    ) > 0
                      ? calculatePercentUsePackage(
                          data.usedFacesScans,
                          data.maxFacesScansPerMonth
                        )
                      : 0,
                }}
              ></div>
            </div>
            <span className="text-slate-800 font-bold">
              {data.usedFacesScans} / {data.maxFacesScansPerMonth}
            </span>
          </div>
        </div>
      </div>
    </div>
  );
};

export default PackageDetailTable;
