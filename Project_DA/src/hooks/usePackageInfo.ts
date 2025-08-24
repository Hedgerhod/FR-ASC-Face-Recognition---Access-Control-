import { useEffect } from "react";
import { useDispatch } from "react-redux";
import { useParams } from "react-router";
import type { AppDispatch } from "@/store/store";
import { handleGetPackageServiceByCustomerPackageIdThunk } from "@/pages/CustomerPage/PackageManager/PackageManager.thunk";

export const usePackageInfo = () => {
  const dispatch = useDispatch<AppDispatch>();
  const param = useParams();
  const { customerPackageId } = param;

  useEffect(() => {
    if (customerPackageId) {
      dispatch(
        handleGetPackageServiceByCustomerPackageIdThunk(customerPackageId)
      );
    }
  }, [dispatch, customerPackageId]);

  return { customerPackageId };
};
