import { MapPin, Building, Calendar } from "lucide-react";
import { useSelector } from "react-redux";
import { selectPackageService } from "@/pages/CustomerPage/PackageManager/PackageManager.slice";

interface PackageInfoBannerProps {
  className?: string;
}

const PackageInfoBanner = ({ className = "" }: PackageInfoBannerProps) => {
  const packageData = useSelector(selectPackageService);

  // Nếu không có dữ liệu package, không hiển thị gì
  if (!packageData || !packageData.locationName) {
    return null;
  }

  return (
    <div
      className={`bg-gradient-to-r from-blue-50 to-indigo-50 border border-blue-200 rounded-lg p-4 mb-6 ${className}`}
    >
      <div className="flex items-center justify-between">
        <div className="flex items-center space-x-4">
          <div className="flex items-center space-x-2">
            <Building className="w-5 h-5 text-blue-600" />
            <span className="text-sm font-medium text-gray-600">Package:</span>
            <span className="text-sm font-semibold text-gray-900">
              {packageData.packageName}
            </span>
          </div>

          <div className="flex items-center space-x-2">
            <MapPin className="w-5 h-5 text-blue-600" />
            <span className="text-sm font-medium text-gray-600">Location:</span>
            <span className="text-sm font-semibold text-gray-900">
              {packageData.locationName}
            </span>
          </div>

          {packageData.area && (
            <div className="flex items-center space-x-2">
              <MapPin className="w-5 h-5 text-blue-600" />
              <span className="text-sm font-medium text-gray-600">Area:</span>
              <span className="text-sm font-semibold text-gray-900">
                {packageData.area}
              </span>
            </div>
          )}
        </div>

        <div className="flex items-center space-x-2">
          <Calendar className="w-4 h-4 text-blue-600" />
          <span className="text-xs text-gray-500">
            Valid until: {new Date(packageData.endDate).toLocaleDateString()}
          </span>
        </div>
      </div>
    </div>
  );
};

export default PackageInfoBanner;
