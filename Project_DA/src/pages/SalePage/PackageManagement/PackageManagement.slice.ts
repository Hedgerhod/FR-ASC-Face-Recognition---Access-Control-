import type { IPackageManageSlice } from "@/types/servicePacket";
import { None, Some } from "@hqoss/monads";
import { createSlice } from "@reduxjs/toolkit";
import {
  fetchAllPackageThunk,
  handleRegisterPackageThunk,
  handleFetchDiscountPackageThunk,
  handleGetAllPurchasedPackageServiceThunk,
  createPackageWithType,
  activatePackageThunk,
  deactivatePackageThunk,
  updatePackageTypeThunk,
} from "./PackageManagement.thunk";
import type { RootState } from "@/store/store";

const initialState: IPackageManageSlice = {
  listPackage: [],
  listPackagePurchased: [],
  listDiscount: [],
  isLoading: false,
  message: "",
  error: None,
};

const packageManagementSlice = createSlice({
  name: "salePackageManagement",
  initialState,
  reducers: {
    initializePackage: () => initialState,
    clearMessage: (state) => {
      state.message = "";
    },
    clearError: (state) => {
      state.error = None;
    },
  },
  extraReducers(builder) {
    builder.addCase(fetchAllPackageThunk.pending, (state) => {
      state.isLoading = true;
      state.error = None;
    });
    builder.addCase(fetchAllPackageThunk.fulfilled, (state, action) => {
      state.isLoading = false;
      action.payload.match({
        ok: (list) => {
          state.listPackage = list.data!.content;
          state.error = None;
        },
        err: (error) => {
          state.listPackage = [];
          state.error = Some(error);
        },
      });
    });
    builder.addCase(fetchAllPackageThunk.rejected, (state) => {
      state.isLoading = false;
      state.error = Some({ general: ["Error call Api slice"] });
    });
    builder.addCase(handleRegisterPackageThunk.pending, (state) => {
      state.isLoading = true;
      state.error = None;
    });
    builder.addCase(handleRegisterPackageThunk.fulfilled, (state, action) => {
      state.isLoading = false;
      action.payload.match({
        ok: (data) => {
          state.message = data.message;
          state.error = None;
        },
        err: (error) => {
          state.error = Some(error);
        },
      });
    });
    builder.addCase(handleRegisterPackageThunk.rejected, (state) => {
      state.isLoading = false;
      state.error = Some({ general: ["Error call Api slice"] });
    });
    builder.addCase(handleFetchDiscountPackageThunk.pending, (state) => {
      state.isLoading = true;
      state.error = None;
    });
    builder.addCase(
      handleFetchDiscountPackageThunk.fulfilled,
      (state, action) => {
        state.isLoading = false;
        action.payload.match({
          ok: (data) => {
            state.listDiscount = data.data!.content;
            state.error = None;
          },
          err: (error) => {
            state.error = Some(error);
          },
        });
      }
    );
    builder.addCase(handleFetchDiscountPackageThunk.rejected, (state) => {
      state.isLoading = false;
      state.error = Some({ general: ["Error call Api slice"] });
    });
    builder.addCase(
      handleGetAllPurchasedPackageServiceThunk.pending,
      (state) => {
        state.isLoading = true;
        state.error = None;
      }
    );
    builder.addCase(
      handleGetAllPurchasedPackageServiceThunk.fulfilled,
      (state, action) => {
        state.isLoading = false;
        action.payload.match({
          ok: (data) => {
            state.listPackagePurchased = data!.data;
            state.error = None;
          },
          err: (error) => {
            state.error = Some(error);
          },
        });
      }
    );
    builder.addCase(
      handleGetAllPurchasedPackageServiceThunk.rejected,
      (state) => {
        state.isLoading = false;
        state.error = Some({ general: ["Error call Api slice"] });
      }
    );
    builder.addCase(createPackageWithType.pending, (state) => {
      state.isLoading = true;
      state.error = None;
    });
    builder.addCase(createPackageWithType.fulfilled, (state, action) => {
      state.isLoading = false;
      action.payload.match({
        ok: (data) => {
          // Check if the response indicates success
          if (data && data.success) {
            state.message = "Package created successfully!";
            state.listPackage = [];
            state.error = None;
          } else {
            // If success is false, treat as error
            const errorMessage =
              data?.description || data?.message || "Create package failed";
            state.error = Some({ general: [errorMessage] });
          }
        },
        err: (error) => {
          state.error = Some(error);
        },
      });
    });
    builder.addCase(createPackageWithType.rejected, (state) => {
      state.isLoading = false;
      state.error = Some({ general: ["Failed to create package"] });
    });

    // Activate Package
    builder.addCase(activatePackageThunk.pending, (state) => {
      state.isLoading = true;
      state.error = None;
    });
    builder.addCase(activatePackageThunk.fulfilled, (state, action) => {
      state.isLoading = false;
      action.payload.match({
        ok: (data) => {
          // Check if the response indicates success
          if (data && data.success) {
            state.message = "Package activated successfully!";
            state.listPackage = [];
            state.error = None;
          } else {
            // If success is false, treat as error
            const errorMessage =
              data?.description || data?.message || "Activate package failed";
            state.error = Some({ general: [errorMessage] });
          }
        },
        err: (error) => {
          state.error = Some(error);
        },
      });
    });
    builder.addCase(activatePackageThunk.rejected, (state) => {
      state.isLoading = false;
      state.error = Some({ general: ["Failed to activate package"] });
    });

    // Deactivate Package
    builder.addCase(deactivatePackageThunk.pending, (state) => {
      state.isLoading = true;
      state.error = None;
    });
    builder.addCase(deactivatePackageThunk.fulfilled, (state, action) => {
      state.isLoading = false;
      action.payload.match({
        ok: (data) => {
          // Check if the response indicates success
          if (data && data.success) {
            state.message = "Package deactivated successfully!";
            state.listPackage = [];
            state.error = None;
          } else {
            // If success is false, treat as error
            const errorMessage =
              data?.description || data?.message || "Deactivate package failed";
            state.error = Some({ general: [errorMessage] });
          }
        },
        err: (error) => {
          state.error = Some(error);
        },
      });
    });
    builder.addCase(deactivatePackageThunk.rejected, (state) => {
      state.isLoading = false;
      state.error = Some({ general: ["Failed to deactivate package"] });
    });

    // Update Package Type
    builder.addCase(updatePackageTypeThunk.pending, (state) => {
      state.isLoading = true;
      state.error = None;
    });
    builder.addCase(updatePackageTypeThunk.fulfilled, (state, action) => {
      state.isLoading = false;
      action.payload.match({
        ok: (data) => {
          // Check if the response indicates success
          if (data && data.success) {
            state.message = "Package type updated successfully!";
            state.listPackage = [];
            state.error = None;
          } else {
            // If success is false, treat as error
            const errorMessage =
              data?.description ||
              data?.message ||
              "Update package type failed";
            state.error = Some({ general: [errorMessage] });
          }
        },
        err: (error) => {
          state.error = Some(error);
        },
      });
    });
    builder.addCase(updatePackageTypeThunk.rejected, (state) => {
      state.isLoading = false;
      state.error = Some({ general: ["Failed to update package type"] });
    });
  },
});

export const selectListPackage = (state: RootState) =>
  state.salePackageManagement.listPackage;
export const selectListDiscount = (state: RootState) =>
  state.salePackageManagement.listDiscount;
export const selectListPackagePurchased = (state: RootState) =>
  state.salePackageManagement.listPackagePurchased;
export const selectLoading = (state: RootState) =>
  state.salePackageManagement.isLoading;
export const selectMessage = (state: RootState) =>
  state.salePackageManagement.message;
export const selectError = (state: RootState) =>
  state.salePackageManagement.error;
export const { initializePackage, clearMessage, clearError } =
  packageManagementSlice.actions;
export default packageManagementSlice.reducer;
