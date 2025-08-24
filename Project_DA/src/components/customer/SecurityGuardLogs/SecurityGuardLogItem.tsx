import type { ISecurityGuardLoginLog } from "@/types/securityGuard.type";
import { handleGetCharacterString } from "@/utils/utils";
import { FaClock, FaUserCheck, FaUserTimes } from "react-icons/fa";
import { FiMapPin } from "react-icons/fi";

interface SecurityGuardLogItemProps {
  log: ISecurityGuardLoginLog;
}

const SecurityGuardLogItem: React.FC<SecurityGuardLogItemProps> = ({ log }) => {
  const getStatusBadge = (status: string) => {
    const statusConfig = {
      SUCCESS: "bg-emerald-50 text-emerald-700",
      FAILED: "bg-rose-50 text-rose-700",
    };
    
    const className = statusConfig[status as keyof typeof statusConfig] || "bg-gray-50 text-gray-700";
    
    return (
      <span className={`px-2.5 py-1 rounded-full text-xs font-medium ${className}`}>
        {status === 'SUCCESS' ? 'Success' : status === 'FAILED' ? 'Failed' : status.charAt(0) + status.slice(1).toLowerCase()}
      </span>
    );
  };

  const formatTimeOnly = (dateString: string) => {
    try {
      return new Date(dateString).toLocaleString('vi-VN', {
        day: '2-digit',
        month: '2-digit',
        year: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
      });
    } catch {
      return dateString;
    }
  };

  return (
    <div className="bg-white rounded-2xl shadow-md border border-gray-100 hover:border-blue-200 transition-all overflow-hidden">
      <div className="p-5">
        <div className="flex items-start gap-4">
          <div className="relative flex-shrink-0">
            <div className="w-12 h-12 rounded-lg bg-blue-100 flex items-center justify-center text-blue-700 font-bold text-lg">
              {handleGetCharacterString(log.guardName || "Unknown Guard")}
            </div>
            <div className={`absolute -bottom-1 -right-1 w-5 h-5 rounded-full border-2 border-white flex items-center justify-center ${
              log.loginStatus === 'SUCCESS' ? 'bg-emerald-500' : 'bg-rose-500'
            }`}>
              {log.loginStatus === 'SUCCESS' ? (
                <FaUserCheck className="text-white text-xs" />
              ) : (
                <FaUserTimes className="text-white text-xs" />
              )}
            </div>
          </div>

          <div className="flex-1 min-w-0">
            <div className="flex items-center justify-between gap-2">
              <div>
                <h3 className="text-base font-semibold text-gray-900">
                  {log.guardName || "Unknown Guard"}
                </h3>
              </div>
              <div className="flex items-center gap-2">
                {getStatusBadge(log.loginStatus)}
              </div>
            </div>

            <div className="mt-4 grid grid-cols-1 md:grid-cols-3 gap-3">
              <div className="flex items-center gap-2 text-sm text-gray-700">
                <FiMapPin className="text-gray-400" />
                <span>
                  {log.controlPointName || "Location Unknown"}
                </span>
              </div>

              <div className="flex items-center gap-2 text-sm text-gray-700">
                <FaClock className="text-gray-400" />
                <span>
                  {formatTimeOnly(log.loginTime)}
                </span>
              </div>

              <div className="text-sm text-gray-700">
                <span className={log.ipAddress ? "text-blue-600 font-medium" : "text-gray-400 italic"}>
                  {log.ipAddress ? `IP: ${log.ipAddress}` : "IP: None"}
                </span>
              </div>
            </div>

            {(log.guardEmail || log.guardPhone) && (
              <div className="mt-3 text-sm text-gray-600">
                {log.guardEmail && <div>Email: {log.guardEmail}</div>}
                {log.guardPhone && <div>Phone: {log.guardPhone}</div>}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default SecurityGuardLogItem;
