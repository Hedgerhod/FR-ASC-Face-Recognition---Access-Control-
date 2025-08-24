import { fetchSecurityGuardLoginLogsByCustomerPackageService } from "@/service/customer/securityGuard.service";
import type { IBEData } from "@/types/common.type";
import type { GenericErrors } from "@/types/error.type";
import type { ISecurityGuardLoginLog, ISecurityGuardLoginLogFilters } from "@/types/securityGuard.type";
import type { Result } from "@hqoss/monads";
import { createAsyncThunk } from "@reduxjs/toolkit";

export const fetchSecurityGuardLoginLogsByCustomerPackageThunk = createAsyncThunk<
  Result<
    IBEData<{
      content: ISecurityGuardLoginLog[];
      currentPage: number;
      totalElements: number;
      totalPages: number;
      pageSize: number;
      hasNext: boolean;
      hasPrevious: boolean;
    }>,
    GenericErrors
  >,
  { customerPackageId: number; filters?: ISecurityGuardLoginLogFilters }
>(
  "securityGuardLogs/fetchSecurityGuardLoginLogsByCustomerPackage",
  async ({ customerPackageId, filters = {} }) => {
    return await fetchSecurityGuardLoginLogsByCustomerPackageService(
      customerPackageId,
      filters
    );
  }
);
