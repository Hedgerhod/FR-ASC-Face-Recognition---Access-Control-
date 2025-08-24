import {
  fetchAllDiscountCodes,
  fetchAllPurchasedPackageService,
  handleActivatePackageService,
  handleCreatePackageService,
  handleCreatePackageWithTypeService,
  handleDeactivatePackageService,
  handleGetPackageService,
  handleRegisterPackageService,
  handleUpdatePackageTypeService,
} from "@/service/Sale/package.service";
import type {
  IGetDataBe,
  IGroupedPackageResponse,
  IPagination,
} from "@/types/common.type";
import type { GenericErrors } from "@/types/error.type";
import type {
  IBEListRegisterPackage,
  IBERegisterPackage,
  IDiscountCodeBE,
} from "@/types/servicePacket";
import type { Result } from "@hqoss/monads";
import { createAsyncThunk } from "@reduxjs/toolkit";

export const fetchAllPackageThunk = createAsyncThunk<
  Result<IGetDataBe<IGroupedPackageResponse>, GenericErrors>,
  IPagination
>(
  "salePackageManagement/listPackage",
  async ({ page = 0, size = 5 }: IPagination) => {
    return await handleGetPackageService(page, size);
  }
);

export const handleRegisterPackageThunk = createAsyncThunk<
  Result<IBERegisterPackage, GenericErrors>,
  { packageId: number; locationName: string; area: string }
>(
  "salePackageManagement/registerPackage",
  async ({ packageId, locationName, area }) => {
    return await handleRegisterPackageService(packageId, locationName, area);
  }
);

export const handleFetchDiscountPackageThunk = createAsyncThunk<
  Result<IGetDataBe<IDiscountCodeBE>, GenericErrors>
>("salePackageManagement/allDiscount", async () => {
  return await fetchAllDiscountCodes();
});

export const handleGetAllPurchasedPackageServiceThunk = createAsyncThunk<
  Result<IBEListRegisterPackage, GenericErrors>
>("salePackageManagement/getAllPackageService", async () => {
  return await fetchAllPurchasedPackageService();
});

export const handleCreatePackageThunk = createAsyncThunk<
  Result<IBERegisterPackage, GenericErrors>,
  { packageName: string; time: number; maxUsers: number; fee: number }
>(
  "salePackageManagement/createPackage",
  async ({ packageName, time, maxUsers, fee }) => {
    return await handleCreatePackageService(packageName, time, maxUsers, fee);
  }
);

export const activatePackageThunk = createAsyncThunk<
  Result<IBERegisterPackage, GenericErrors>,
  number
>("salePackageManagement/activatePackage", async (packageId) => {
  return await handleActivatePackageService(packageId);
});

export const deactivatePackageThunk = createAsyncThunk<
  Result<IBERegisterPackage, GenericErrors>,
  number
>("salePackageManagement/deactivatePackage", async (packageId) => {
  return await handleDeactivatePackageService(packageId);
});

export const createPackageWithType = createAsyncThunk<
  Result<IBERegisterPackage, GenericErrors>,
  {
    packageName: string;
    maxUsers: number;
    maxFacesScansPerMonth: number;
    durationMonths: number[];
    fees: number[];
  }
>(
  "salePackageManagement/createPackageWithType",
  async ({
    packageName,
    maxUsers,
    maxFacesScansPerMonth,
    durationMonths,
    fees,
  }) => {
    return await handleCreatePackageWithTypeService(
      packageName,
      maxUsers,
      maxFacesScansPerMonth,
      durationMonths,
      fees
    );
  }
);

export const updatePackageTypeThunk = createAsyncThunk<
  Result<IBERegisterPackage, GenericErrors>,
  {
    packageTypeId: number;
    updateData: {
      packageName?: string;
      maxUsers?: number;
      maxFacesScansPerMonth?: number;
      packages?: Array<{
        id: number; // Required, not optional
        durationMonths: number;
        fee: number;
        status: string;
      }>;
    };
  }
>(
  "salePackageManagement/updatePackageType",
  async ({ packageTypeId, updateData }) => {
    return await handleUpdatePackageTypeService(packageTypeId, updateData);
  }
);
