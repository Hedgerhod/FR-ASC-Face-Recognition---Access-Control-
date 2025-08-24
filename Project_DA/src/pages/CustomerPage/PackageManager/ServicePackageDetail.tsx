import { IoMdArrowRoundBack } from "react-icons/io";
import { useNavigate, useParams } from "react-router";
import DeactivateServicePackage from "./ModelDeactivateCommon/DeactivateServicePackage";
import { useEffect, useState } from "react";
import { useDispatch, useSelector } from "react-redux";
import type { AppDispatch } from "@/store/store";
import {
  handleGetPackageServiceByCustomerPackageIdThunk,
  handleRenewPackageThunk,
} from "./PackageManager.thunk";
import {
  selectDataSuccessDeactivate,
  selectLoading,
  selectPackageService,
} from "./PackageManager.slice";
import PackageDetailTable from "@/components/customer/PackageDetailTable";
import TimelinePackageTable from "@/components/customer/TimelinePackageTable";
import HeaderActionServicePackageDetail from "@/components/customer/HeaderActionServicePackageDetail";
import BannerInfoPackageService from "./ModelDeactivateCommon/BannerInfoPackageService";
import ModelDeactivateServicePackage from "./ModelDeactivateCommon/ModelDeactivateServicePackage";
import ModelSuccessDeactivate from "./ModelDeactivateCommon/ModelSuccessDeactivate";
import { E_STATUS_PACKAGE } from "@/types/servicePacket";
import ModelRenewPackage from "./ModelRenewPackage/ModelRenewPackage";
import Loading from "@/common/Loading";
import EditCustomerPackageModal from "@/components/customer/EditCustomerPackageModal";
import { handleUpdateCustomerPackageService } from "@/service/Package/package.service";
import type { IUpdateCustomerPackageRequest } from "@/types/servicePacket";
import { toast } from "react-toastify";

const ServicePackageDetail = () => {
  const navigate = useNavigate();
  const param = useParams();
  const { customerPackageId } = param;
  const dispatch = useDispatch<AppDispatch>();
  const data = useSelector(selectPackageService);
  const isPremium: boolean = data.packageName.includes("Premium");
  const isLoading = useSelector(selectLoading);
  const [showModelDeactivatePackage, setShowModelDeactivatePackage] =
    useState<boolean>(false);
  const [showModelSuccess, setShowModelSuccess] = useState<boolean>(false);
  const [showModelRenew, setShowModelRenew] = useState<boolean>(false);
  const [showEditModal, setShowEditModal] = useState<boolean>(false);
  const dataSuccessDeactivate = useSelector(selectDataSuccessDeactivate);

  useEffect(() => {
    dispatch(
      handleGetPackageServiceByCustomerPackageIdThunk(customerPackageId!)
    );
  }, [dispatch, customerPackageId]);

  const handleShowDeactivatePackage = () => {
    setShowModelDeactivatePackage(true);
  };
  const handleCancelShowModel = () => {
    setShowModelDeactivatePackage(false);
  };
  const handleCancelModelSuccess = () => {
    setShowModelSuccess(false);
  };
  const handleNavigateUpdatePackage = () => {
    navigate(`/customer/service/updateService/${customerPackageId}`);
  };
  const handleRenewPackage = async () => {
    await dispatch(handleRenewPackageThunk(customerPackageId!));
    setShowModelRenew(true);
  };
  const handleCancelModelRenew = () => {
    setShowModelRenew(false);
  };

  const handleOpenEditModal = () => {
    setShowEditModal(true);
  };

  const handleCloseEditModal = () => {
    setShowEditModal(false);
  };

  const handleEditPackage = async (
    customerPackageId: number,
    updateData: IUpdateCustomerPackageRequest
  ) => {
    try {
      const result = await handleUpdateCustomerPackageService(
        customerPackageId,
        updateData
      );

      result.match({
        ok: () => {
          toast.success("Package updated successfully!");
          setShowEditModal(false);
          // Refresh the package data
          dispatch(
            handleGetPackageServiceByCustomerPackageIdThunk(
              customerPackageId.toString()
            )
          );
        },
        err: (error) => {
          const errorMessage = error.general?.[0] || "Failed to update package";
          toast.error(errorMessage);
        },
      });
    } catch {
      toast.error("An unexpected error occurred");
    }
  };

  return (
    <div className="flex-1 overflow-auto ml-5 max-[1600px]:p-3 font-[roboto] min-[1600px]:px-28">
      {isLoading && <Loading></Loading>}
      <div className="container">
        <button
          className="hover:cursor-pointer mt-3 flex items-center gap-2 text-sm font-medium text-gray-600 hover:text-indigo-600 transition mb-6 group"
          onClick={() => navigate("/customer/service")}
        >
          <IoMdArrowRoundBack className="w-5 h-5 transition-transform group-hover:-translate-x-1" />
          <span>Back</span>
        </button>
      </div>

      <HeaderActionServicePackageDetail
        data={data}
        updatePackage={handleNavigateUpdatePackage}
        renewPackage={handleRenewPackage}
        editPackage={handleOpenEditModal}
      ></HeaderActionServicePackageDetail>

      <BannerInfoPackageService
        data={data}
        isPremium={isPremium}
      ></BannerInfoPackageService>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-8 mb-10">
        <PackageDetailTable
          data={data}
          isPremium={isPremium}
        ></PackageDetailTable>
        <TimelinePackageTable
          data={data}
          isPremium={isPremium}
        ></TimelinePackageTable>
      </div>
      {data.status === E_STATUS_PACKAGE.Active && (
        <DeactivateServicePackage
          showModel={handleShowDeactivatePackage}
        ></DeactivateServicePackage>
      )}
      {showModelDeactivatePackage && (
        <ModelDeactivateServicePackage
          hiddenModel={handleCancelShowModel}
          setShowModelSuccess={setShowModelSuccess}
        ></ModelDeactivateServicePackage>
      )}
      {showModelSuccess && (
        <ModelSuccessDeactivate
          data={dataSuccessDeactivate}
          onCloseModel={handleCancelModelSuccess}
        ></ModelSuccessDeactivate>
      )}
      {showModelRenew && (
        <ModelRenewPackage
          onCloseModel={handleCancelModelRenew}
        ></ModelRenewPackage>
      )}
      {showEditModal && (
        <EditCustomerPackageModal
          isOpen={showEditModal}
          onClose={handleCloseEditModal}
          onSubmit={handleEditPackage}
          packageData={data}
          loading={isLoading}
        />
      )}
    </div>
  );
};

export default ServicePackageDetail;
