import { MapPin, Building } from "lucide-react";
import { useSelector } from "react-redux";
import { selectPackageService } from "@/pages/CustomerPage/PackageManager/PackageManager.slice";

interface PackageInfoCardProps {
  className?: string;
  showPackageName?: boolean;
}

const PackageInfoCard = ({
  className = "",
  showPackageName = true,
}: PackageInfoCardProps) => {
  const packageData = useSelector(selectPackageService);

  // Nếu không có dữ liệu package, không hiển thị gì
  if (!packageData || !packageData.locationName) {
    return null;
  }

  return (
    <div
      className={`bg-white border border-gray-200 rounded-lg p-3 ${className}`}
    >
      <div className="flex items-center space-x-3">
        {showPackageName && (
          <div className="flex items-center space-x-1">
            <Building className="w-4 h-4 text-blue-600" />
            <span className="text-xs font-medium text-gray-600">Package:</span>
            <span className="text-xs font-semibold text-gray-900">
              {packageData.packageName}
            </span>
          </div>
        )}

        <div className="flex items-center space-x-1">
          <MapPin className="w-4 h-4 text-blue-600" />
          <span className="text-xs font-medium text-gray-600">Location:</span>
          <span className="text-xs font-semibold text-gray-900">
            {packageData.locationName}
          </span>
        </div>

        {packageData.area && (
          <div className="flex items-center space-x-1">
            <MapPin className="w-4 h-4 text-blue-600" />
            <span className="text-xs font-medium text-gray-600">Area:</span>
            <span className="text-xs font-semibold text-gray-900">
              {packageData.area}
            </span>
          </div>
        )}
      </div>
    </div>
  );
};

export default PackageInfoCard;
