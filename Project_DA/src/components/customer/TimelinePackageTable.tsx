import type { IDataChildrenBERegisterPackage } from "@/types/servicePacket";
import SectionHeaderServicePackage from "./SectionHeaderServicePackage";
import { Calendar } from "lucide-react";
import InfoRowServicePackage from "./InfoRowServicePackage";
import { MdDateRange, MdUpdate } from "react-icons/md";
import { formatDateValueDDMMYYYY } from "@/utils/utils";

export interface ITimelinePackageTableProps {
  isPremium: boolean;
  data: IDataChildrenBERegisterPackage;
}
const TimelinePackageTable = ({
  isPremium,
  data,
}: ITimelinePackageTableProps) => {
  return (
    <div
      className={`bg-white rounded-3xl shadow-lg border ${
        isPremium ? "border-amber-200" : "border-slate-200"
      } p-8 transition-transform duration-300 hover:scale-[1.01] font-[roboto]`}
    >
      <SectionHeaderServicePackage
        icon={
          <Calendar
            className={`w-6 h-6 ${
              isPremium ? "text-yellow-500" : "text-indigo-500"
            }`}
          />
        }
        title="Timeline"
      />
      <div className="space-y-6">
        <InfoRowServicePackage
          label="Start Date"
          icon={<MdDateRange className="w-4 h-4" />}
          value={formatDateValueDDMMYYYY(data.startDate)}
        />
        <InfoRowServicePackage
          label="End Date"
          icon={<MdDateRange className="w-4 h-4" />}
          value={formatDateValueDDMMYYYY(data.endDate)}
        />
        <InfoRowServicePackage
          label="Last Updated"
          icon={<MdUpdate className="w-4 h-4" />}
          value={formatDateValueDDMMYYYY(String(data.updatedAt))}
        />
      </div>
    </div>
  );
};

export default TimelinePackageTable;
