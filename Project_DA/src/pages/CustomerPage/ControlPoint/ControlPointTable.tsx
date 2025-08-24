import LoadingData from "@/common/LoadingData";
import type { IBEControlPointFromAPI } from "@/types/controlPoint.type";
import { MdEditSquare } from "react-icons/md";
import { MdDelete } from "react-icons/md";
import { FaEye } from "react-icons/fa";

interface IControlPointTable {
  controlPoints: IBEControlPointFromAPI[];
  loading: boolean;
  onRowClick?: (controlPoint: IBEControlPointFromAPI) => void;
  onEdit?: (controlPoint: IBEControlPointFromAPI) => void;
  onDelete?: (controlPoint: IBEControlPointFromAPI) => void;
  onViewDetails?: (controlPoint: IBEControlPointFromAPI) => void;
}

const ControlPointTable = ({
  controlPoints,
  loading,
  onRowClick,
  onEdit,
  onDelete,
  onViewDetails,
}: IControlPointTable) => {
  return (
    <>
      <table className="text-sm text-left text-gray-700 w-full">
        <thead className="bg-gray-100 text-gray-500 uppercase text-xs">
          <tr>
            <th className="px-6 py-3">STT</th>
            <th className="px-6 py-3">Name</th>
            <th className="px-6 py-3">Location</th>
            <th className="px-6 py-3">Description</th>
            <th className="px-6 py-3 text-center">Action</th>
          </tr>
        </thead>
        <tbody className="divide-y divide-gray-200 w-full">
          {loading ? (
            <tr>
              <td colSpan={5} className="text-center py-6">
                <LoadingData titleLoading="Loading Control Point..."></LoadingData>
              </td>
            </tr>
          ) : controlPoints.length == 0 ? (
            <tr>
              <td colSpan={5} className="text-center py-6 text-gray-400 italic">
                <span>
                  No Control Point added yet or Click <b>View All</b> to get a
                  list of Control Point
                </span>
              </td>
            </tr>
          ) : (
            controlPoints.map((item, idx) => (
              <tr
                key={idx}
                className="hover:bg-gray-50 transition-colors duration-200 hover:cursor-pointer even:bg-gray-50/50"
                onClick={() => onRowClick && onRowClick(item)}
              >
                <td className="px-6 py-4 font-medium text-gray-900 whitespace-nowrap">
                  {idx + 1}
                </td>
                <td className="px-6 py-4 font-medium text-gray-900 whitespace-nowrap">
                  {item.name}
                </td>

                <td className="px-6 py-4 text-gray-700 font-medium">
                  {item.location}
                </td>
                <td className="px-6 py-4 text-gray-700 font-medium">
                  {item.description}
                </td>

                <td className="px-6 py-4 whitespace-nowrap text-center">
                  <div className="flex gap-3 items-center justify-center">
                    <button
                      className="hover:cursor-pointer text-blue-600 hover:text-blue-800 transition-colors duration-200 p-2 rounded-lg hover:bg-blue-50"
                      title="View Details"
                      onClick={(e) => {
                        e.stopPropagation();
                        if (onViewDetails) {
                          onViewDetails(item);
                        }
                      }}
                    >
                      <FaEye className="h-4 w-4" />
                    </button>
                    <button
                      className="hover:cursor-pointer text-indigo-600 hover:text-indigo-900 transition-colors duration-200 p-2 rounded-lg hover:bg-indigo-50"
                      title="Edit"
                      onClick={(e) => {
                        e.stopPropagation();
                        if (onEdit) {
                          onEdit(item);
                        }
                      }}
                    >
                      <MdEditSquare className="h-4 w-4" />
                    </button>
                    <button
                      className="hover:cursor-pointer text-red-600 hover:text-red-900 transition-colors duration-200 p-2 rounded-lg hover:bg-red-50"
                      title="Delete"
                      onClick={(e) => {
                        e.stopPropagation();
                        if (onDelete) {
                          onDelete(item);
                        }
                      }}
                    >
                      <MdDelete className="h-4 w-4" />
                    </button>
                  </div>
                </td>
              </tr>
            ))
          )}
        </tbody>
      </table>
    </>
  );
};
export default ControlPointTable;
