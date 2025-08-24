import { MapPin, Shield, CheckCircle, XCircle, Info, X } from "lucide-react";
import { useSelector } from "react-redux";
import { selectAssignedZones } from "./EmployeeDetail.slice";
import { handleRemoveRuleFromEmployee } from "@/service/customer/employee.service";
import { toast } from "react-toastify";
import { useDispatch } from "react-redux";
import { handleGetAccessibleControlPointThunk } from "../LogManagement/LogManagement.thunk";
import { fetchEmployeeById } from "./EmployeeDetail.thunk";
import type { AppDispatch } from "@/store/store";

interface IModelDetailAssignedZones {
  onHideModel: () => void;
  personId?: number;
}

const ModelDetailAssignedZones = ({
  onHideModel,
  personId,
}: IModelDetailAssignedZones) => {
  const dataDetail = useSelector(selectAssignedZones);
  const dispatch = useDispatch<AppDispatch>();

  if (!dataDetail) return null;

  const handleRemoveRule = async (ruleId: number) => {
    if (!personId) {
      toast.error("Missing person ID");
      return;
    }

    try {
      const result = await handleRemoveRuleFromEmployee(personId, ruleId);

      result.match({
        ok: (val) => {
          toast.success(val.message);

          // Reload data after successful deletion
          dispatch(handleGetAccessibleControlPointThunk(personId.toString()));
          dispatch(fetchEmployeeById(personId));

          // Close the modal
          onHideModel();
        },
        err: (error) => {
          toast.error(error.generic?.[0] || "Failed to remove rule.");
        },
      });
    } catch (error) {
      toast.error("Failed to remove rule.");
      console.error("Error removing rule:", error);
    }
  };

  return (
    <div className="fixed inset-0 z-50 bg-black/40 flex justify-center items-center px-8 font-[roboto]">
      <div className="max-h-[96vh]  bg-white rounded-2xl shadow-2xl w-full max-w-2xl overflow-hidden transform transition-all duration-300 scale-100 animate-in">
        <div className="bg-gradient-to-r from-blue-600 to-indigo-700 px-6 py-5">
          <div className="flex items-center justify-between">
            <div className="flex items-center space-x-3">
              <div className="bg-white/20 rounded-lg p-2">
                <Shield className="w-6 h-6 text-white" />
              </div>
              <div>
                <h2 className="text-2xl font-bold text-white">
                  Assigned Control Point Detail
                </h2>
                <p className="text-blue-100 text-sm">
                  Control point information and access rules
                </p>
              </div>
            </div>
          </div>
        </div>

        <div className="p-6 overflow-y-auto">
          <div className="mb-8">
            <div className="flex items-center space-x-2 mb-4">
              <MapPin className="w-5 h-5 text-blue-600" />
              <h3 className="text-xl font-bold text-gray-900">Control Point</h3>
            </div>

            <div className="bg-gradient-to-br from-blue-50 to-indigo-50 rounded-xl p-5 border border-blue-100">
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div className="space-y-4">
                  <div className="flex flex-col space-y-1">
                    {/* <span className="text-sm font-medium text-gray-500 uppercase tracking-wide">
                                            ID
                                        </span>
                                        <div className="flex items-center space-x-2">
                                            <span className="bg-blue-100 text-blue-800 px-3 py-1 rounded-full text-sm font-semibold">
                                                #{dataDetail.controlPoint.id}
                                            </span>
                                        </div> */}
                  </div>

                  <div className="flex flex-col space-y-1">
                    <span className="text-sm font-medium text-gray-500 uppercase tracking-wide">
                      Name
                    </span>
                    <span className="text-gray-900 font-semibold text-lg">
                      {dataDetail.controlPoint.name}
                    </span>
                  </div>
                </div>

                <div className="space-y-4">
                  <div className="flex flex-col space-y-1">
                    <span className="text-sm font-medium text-gray-500 uppercase tracking-wide">
                      Location
                    </span>
                    <span className="text-gray-900 font-medium">
                      {dataDetail.controlPoint.location}
                    </span>
                  </div>

                  <div className="flex flex-col space-y-1">
                    <span className="text-sm font-medium text-gray-500 uppercase tracking-wide">
                      Description
                    </span>
                    <span className="text-gray-700">
                      {dataDetail.controlPoint.description}
                    </span>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div>
            <div className="flex items-center space-x-2 mb-4">
              <Info className="w-5 h-5 text-green-600" />
              <h3 className="text-xl font-bold text-gray-900">Access Rules</h3>
              <span className="bg-gray-100 text-gray-600 px-2 py-1 rounded-full text-xs font-medium">
                {dataDetail.rules.length} rules
              </span>
            </div>

            {dataDetail.rules.length > 0 ? (
              <div className="space-y-4">
                {dataDetail.rules.map((rule) => (
                  <div
                    key={rule.id}
                    className="bg-white rounded-xl p-5 border-2 border-gray-100 hover:border-green-200 transition-all duration-200 hover:shadow-md"
                  >
                    <div className="flex items-start justify-between mb-4">
                      <div className="flex items-center space-x-3">
                        <div className="bg-green-100 rounded-lg p-2">
                          <Shield className="w-4 h-4 text-green-600" />
                        </div>
                        <div>
                          {/* <h4 className="font-semibold text-gray-900">
                                                        Rule #{index + 1}
                                                    </h4> */}
                          <p className="text-sm text-gray-500">
                            Type: {rule.ruleType}
                          </p>
                        </div>
                      </div>

                      <div className="flex items-center space-x-2">
                        {rule.isActive ? (
                          <div className="flex items-center space-x-1 bg-green-100 text-green-800 px-3 py-1 rounded-full">
                            <CheckCircle className="w-4 h-4" />
                            <span className="text-sm font-medium">Active</span>
                          </div>
                        ) : (
                          <div className="flex items-center space-x-1 bg-red-100 text-red-800 px-3 py-1 rounded-full">
                            <XCircle className="w-4 h-4" />
                            <span className="text-sm font-medium">
                              Inactive
                            </span>
                          </div>
                        )}

                        {/* Delete button for rule */}
                        <button
                          onClick={() => handleRemoveRule(rule.id)}
                          className="bg-red-500 hover:bg-red-600 text-white p-2 rounded-lg transition-colors duration-200 hover:shadow-lg"
                          title="Remove rule"
                        >
                          <X className="w-4 h-4" />
                        </button>
                      </div>
                    </div>

                    <div className="bg-gray-50 rounded-lg p-4">
                      <div className="flex flex-col space-y-1">
                        <span className="text-sm font-medium text-gray-500 uppercase tracking-wide">
                          Rule Details
                        </span>
                        <p className="text-gray-700 leading-relaxed">
                          {rule.ruleDetails}
                        </p>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <div className="text-center py-12">
                <div className="bg-gray-100 rounded-full w-16 h-16 flex items-center justify-center mx-auto mb-4">
                  <Info className="w-8 h-8 text-gray-400" />
                </div>
                <p className="text-gray-500 text-lg font-medium">
                  No rules set up
                </p>
                <p className="text-gray-400 text-sm mt-1">
                  Please contact the administrator to set up access rules
                </p>
              </div>
            )}
          </div>
        </div>

        <div className="bg-gray-50 px-6 py-4 border-t border-gray-200">
          <div className="flex items-center justify-end">
            <button
              onClick={onHideModel}
              className="hover:cursor-pointer bg-gradient-to-r from-blue-600 to-indigo-700 hover:from-blue-700 hover:to-indigo-800 text-white px-6 py-2 rounded-lg font-medium transition-all duration-200 hover:shadow-lg hover:scale-105"
            >
              Close
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};

export default ModelDetailAssignedZones;
