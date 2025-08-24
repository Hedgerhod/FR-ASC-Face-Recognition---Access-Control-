import type { IBECreateControlPoint } from "@/types/controlPoint.type";
import { Building2, Eye, X } from "lucide-react";

interface ICardZOneAssignedProps {
  dataZone: IBECreateControlPoint;
  openModelDetail: (idControlPoint: number) => void;
  onRemoveControlPoint?: (idControlPoint: number) => void;
}
const CardZoneAssigned = ({
  dataZone,
  openModelDetail,
  onRemoveControlPoint,
}: ICardZOneAssignedProps) => {
  return (
    <div
      key={dataZone.id}
      className="bg-gradient-to-br from-white to-gray-50 rounded-xl border border-gray-200 p-6 hover:shadow-md transition-all duration-200"
    >
      <div className="flex items-start justify-between mb-4">
        <div className="flex items-center">
          <div className="w-12 h-12 bg-gradient-to-br from-blue-500 to-purple-600 rounded-lg flex items-center justify-center mr-3">
            <Building2 className="w-6 h-6 text-white" />
          </div>
          <div>
            <h3 className="font-semibold text-gray-900 text-lg">
              {dataZone.name}
            </h3>
            <p className="text-sm text-gray-500">{dataZone.location}</p>
          </div>
        </div>
        {onRemoveControlPoint && (
          <button
            className="hover:cursor-pointer p-1 text-gray-400 hover:text-red-600 rounded transition-colors"
            title="Remove control point"
            onClick={() => onRemoveControlPoint(dataZone.id)}
          >
            <X className="w-4 h-4" />
          </button>
        )}
      </div>

      <div className="space-y-3">
        <div className="flex items-center justify-between">
          <span className="text-sm text-gray-600">Status:</span>
          <span
            className={`inline-flex items-center px-2 py-1 rounded-full text-xs font-medium border 
                            bg-green-100 text-green-800 border-green-200
                        }`}
          >
            Active
          </span>
        </div>

        <div className="flex items-center justify-between">
          <span className="text-sm text-gray-600">Description:</span>
          <span className="text-sm text-gray-900">{dataZone.description}</span>
        </div>
      </div>

      <div className="flex items-center justify-end mt-4 pt-4 border-t border-gray-200">
        <button
          className="hover:cursor-pointer flex items-center text-blue-600 hover:text-blue-700 text-sm font-medium"
          onClick={() => openModelDetail(dataZone.id)}
        >
          <Eye className="w-4 h-4 mr-1" />
          Details
        </button>
      </div>
    </div>
  );
};

export default CardZoneAssigned;
