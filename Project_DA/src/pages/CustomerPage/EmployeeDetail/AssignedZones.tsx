import CardZoneAssigned from "@/components/customer/AssignedZones/CardZoneAssigned";
import NoAreaAssign from "@/components/customer/AssignedZones/NoAreaAssign";
import type { AppDispatch } from "@/store/store";
import { useEffect, useState } from "react";
import { useDispatch, useSelector } from "react-redux";
import { handleGetAccessibleControlPointThunk } from "../LogManagement/LogManagement.thunk";
import { useParams } from "react-router";
import { selectAccessibleControlPoint } from "../LogManagement/LogManagement.slice";
import ModelDetailAssignedZones from "./ModelDetailAssignedZones";
import {
  handleGetDetailAssignedZonesThunk,
  fetchEmployeeById,
} from "./EmployeeDetail.thunk";
import ModelAddEditEmployee from "../ManagerEmployee/ModelAddEditEmployee";
import { selectEmployeeDetail } from "./EmployeeDetail.slice";
import { FaPlus } from "react-icons/fa";
import { fetchAllControlPointByCustomerPackageThunk } from "../ControlPoint/ControlPoint.thunk";
import type { IBECreateControlPoint } from "@/types/controlPoint.type";
import { handleRemoveControlPointFromEmployee } from "@/service/customer/employee.service";
import { toast } from "react-toastify";

const EmployeeAssignedZones = () => {
  const param = useParams();
  const { id: personId, customerPackageId } = param;
  const dispatch = useDispatch<AppDispatch>();
  const [showModelDetail, setShowModelDetail] = useState<boolean>(false);
  const [showEditModal, setShowEditModal] = useState<boolean>(false);
  const selectAccessible = useSelector(selectAccessibleControlPoint);
  const employeeDetail = useSelector(selectEmployeeDetail);

  const loadControlPoints = () => {
    dispatch(handleGetAccessibleControlPointThunk(personId!));
  };

  useEffect(() => {
    loadControlPoints();
  }, []);

  const handleOpenModelDetail = async (idControlPoint: number) => {
    await dispatch(
      handleGetDetailAssignedZonesThunk({
        idControlPoint,
        personId: +personId!,
      })
    );
    setShowModelDetail(true);
  };

  const handleOpenEditModal = async () => {
    // First, ensure employee detail is loaded
    await dispatch(fetchEmployeeById(+personId!));

    // Load available control points for the customer package (same as EmployeeManagement)
    await dispatch(
      fetchAllControlPointByCustomerPackageThunk(+customerPackageId!)
    );

    // Add a longer delay to ensure all data is loaded
    setTimeout(() => {
      setShowEditModal(true);
    }, 500);
  };

  const handleCloseEditModal = () => {
    setShowEditModal(false);
    // Reload data after editing
    loadControlPoints();
  };

  const handleRemoveControlPoint = async (controlPointId: number) => {
    try {
      const result = await handleRemoveControlPointFromEmployee(
        +personId!,
        controlPointId
      );

      result.match({
        ok: (val) => {
          toast.success(val.message);

          // Immediately reload data after successful deletion
          dispatch(handleGetAccessibleControlPointThunk(personId!));
          dispatch(fetchEmployeeById(+personId!));

          // Force reload again after a short delay to ensure fresh data
          setTimeout(() => {
            dispatch(handleGetAccessibleControlPointThunk(personId!));
          }, 300);
        },
        err: (error) => {
          toast.error(error.generic?.[0] || "Failed to remove control point.");
        },
      });
    } catch (error) {
      toast.error("Failed to remove control point.");
      console.error("Error removing control point:", error);
    }
  };

  // Prepare employee data for edit modal (exactly like EmployeeTable.tsx)
  const employeeDataForEdit = {
    controlPointIds:
      // Use employeeDetail.controlPoints if available, otherwise fallback to selectAccessible
      (employeeDetail.controlPoints && employeeDetail.controlPoints.length > 0
        ? employeeDetail.controlPoints.map((controlPoint) => {
            return {
              controlPointId: controlPoint.id,
              controlPointName: controlPoint.name,
              ruleIds: [],
            };
          })
        : (selectAccessible as IBECreateControlPoint[]).map((zone) => {
            return {
              controlPointId: zone.id,
              controlPointName: zone.name,
              ruleIds: [],
            };
          })) || [],
    fullName: employeeDetail.fullName,
    identifierCode: employeeDetail.identifierCode,
    isActive: employeeDetail.isActive,
    phone: employeeDetail.phone,
    role: employeeDetail.role,
    faceImageUrl: employeeDetail.faceImageUrl,
    idPerson: employeeDetail.id,
    customerPackageID: +customerPackageId!,
  };

  return (
    <div className=" bg-gradient-to-br from-slate-50 to-blue-50 p-6">
      <div className="max-w-8xl mx-auto">
        <div className="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
          <div className="p-6 border-b border-gray-200">
            <div className="flex items-center justify-between">
              <div className="flex-1">
                <h2 className="text-xl font-semibold text-gray-900">
                  Assigned Control Point
                </h2>
                <p className="text-gray-600 mt-1">
                  List of control points that employees have access to
                </p>
              </div>
              {selectAccessible.length > 0 && (
                <button
                  onClick={handleOpenEditModal}
                  className="flex items-center gap-2 px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors"
                >
                  <FaPlus className="w-4 h-4" />
                  Assign
                </button>
              )}
            </div>
          </div>

          <div className="p-6">
            {selectAccessible.length > 0 ? (
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                {selectAccessible.map((zone) => (
                  <CardZoneAssigned
                    key={zone.id}
                    dataZone={zone}
                    openModelDetail={handleOpenModelDetail}
                    onRemoveControlPoint={handleRemoveControlPoint}
                  ></CardZoneAssigned>
                ))}
              </div>
            ) : (
              <NoAreaAssign onAssignArea={handleOpenEditModal}></NoAreaAssign>
            )}
          </div>
        </div>
      </div>
      {showModelDetail && (
        <ModelDetailAssignedZones
          onHideModel={() => setShowModelDetail(false)}
          personId={+personId!}
        ></ModelDetailAssignedZones>
      )}
      {showEditModal && (
        <ModelAddEditEmployee
          employee={employeeDataForEdit}
          isUpdateEmployee={true}
          customerPackageId={customerPackageId!}
          onClose={handleCloseEditModal}
        />
      )}
    </div>
  );
};

export default EmployeeAssignedZones;
