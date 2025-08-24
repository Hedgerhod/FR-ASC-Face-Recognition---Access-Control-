import { MapPin } from "lucide-react";

interface NoAreaAssignProps {
  onAssignArea?: () => void;
}

const NoAreaAssign = ({ onAssignArea }: NoAreaAssignProps) => {
  return (
    <div className="text-center py-12">
      <div className="w-16 h-16 bg-gray-100 rounded-full flex items-center justify-center mx-auto mb-4">
        <MapPin className="w-8 h-8 text-gray-400" />
      </div>
      <h3 className="text-lg font-medium text-gray-900 mb-2">
        No area assigned yet
      </h3>
      <p className="text-gray-600 mb-4">
        This employee has not been assigned to any area.
      </p>
      <button
        onClick={onAssignArea}
        className="hover:cursor-pointer px-6 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors"
      >
        Area assignment
      </button>
    </div>
  );
};

export default NoAreaAssign;
