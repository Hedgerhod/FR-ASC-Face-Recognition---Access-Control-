import { AlertTriangle, User } from "lucide-react";
import { useNavigate } from "react-router";

interface ProfileIncompleteBannerProps {
  onComplete: () => void;
}

const ProfileIncompleteBanner: React.FC<ProfileIncompleteBannerProps> = ({
  onComplete,
}) => {
  const navigate = useNavigate();

  const handleCompleteProfile = () => {
    navigate("/customer/profile");
    onComplete();
  };

  return (
    <div className="bg-yellow-50 border border-yellow-200 rounded-lg p-4 mb-6">
      <div className="flex items-start gap-3">
        <div className="flex-shrink-0">
          <AlertTriangle className="h-5 w-5 text-yellow-600" />
        </div>
        <div className="flex-1">
          <h3 className="text-sm font-medium text-yellow-800">
            Profile Information Incomplete
          </h3>
          <div className="mt-2 text-sm text-yellow-700">
            <p>
              Please complete your profile information before adding a service
              package. This includes your full name, company details, phone
              number, and address.
            </p>
          </div>
          <div className="mt-4">
            <button
              onClick={handleCompleteProfile}
              className="inline-flex items-center gap-2 px-4 py-2 bg-yellow-600 hover:bg-yellow-700 text-white text-sm font-medium rounded-md transition-colors"
            >
              <User className="h-4 w-4" />
              Complete Profile
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};

export default ProfileIncompleteBanner;
