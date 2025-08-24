import { createSlice, type PayloadAction } from "@reduxjs/toolkit";
import type { DiscountCodeState } from "@/types/discount.type";
import {
  handleGetDiscountCodesThunk,
  handleCreateDiscountCodeThunk,
  handleUpdateDiscountCodeThunk,
  handleDeleteDiscountCodeThunk,
  handleUpdateDiscountCodeStatusThunk,
} from "./DiscountManagement.thunk";

const initialState: DiscountCodeState = {
  discountCodes: [],
  pagination: null,
  loading: false,
  error: null,
  message: null,
};

const discountManagementSlice = createSlice({
  name: "discountManagement",
  initialState,
  reducers: {
    setLoading: (state, action: PayloadAction<boolean>) => {
      state.loading = action.payload;
    },
    setError: (state, action: PayloadAction<string | null>) => {
      state.error = action.payload;
      state.loading = false;
    },
    setMessage: (state, action: PayloadAction<string | null>) => {
      state.message = action.payload;
    },
    clearMessage: (state) => {
      state.message = null;
    },
    clearError: (state) => {
      state.error = null;
    },
  },
  extraReducers: (builder) => {
    // Get discount codes
    builder
      .addCase(handleGetDiscountCodesThunk.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(handleGetDiscountCodesThunk.fulfilled, (state, action) => {
        state.loading = false;
        state.discountCodes = action.payload.content;
        state.pagination = action.payload;
        state.error = null;
      })
      .addCase(handleGetDiscountCodesThunk.rejected, (state, action) => {
        state.loading = false;
        state.error = action.error.message || "Failed to fetch discount codes";
      });

    // Create discount code
    builder
      .addCase(handleCreateDiscountCodeThunk.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(handleCreateDiscountCodeThunk.fulfilled, (state, action) => {
        state.loading = false;
        state.discountCodes.unshift(action.payload);
        if (state.pagination) {
          state.pagination.totalElements += 1;
        }
        state.message = "Discount code created successfully";
        state.error = null;
      })
      .addCase(handleCreateDiscountCodeThunk.rejected, (state, action) => {
        state.loading = false;
        state.error = action.error.message || "Failed to create discount code";
      });

    // Update discount code status
    builder
      .addCase(handleUpdateDiscountCodeStatusThunk.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(
        handleUpdateDiscountCodeStatusThunk.fulfilled,
        (state, action) => {
          state.loading = false;
          const index = state.discountCodes.findIndex(
            (code) => code.id === action.payload.id
          );
          if (index !== -1) {
            state.discountCodes[index] = action.payload;
          }
          // const message = action.payload.isActive
          //   ? "Discount code activated successfully"
          //   : "Discount code deactivated successfully";
          // state.message = message; // Tắt toast
          state.error = null;
        }
      )
      .addCase(
        handleUpdateDiscountCodeStatusThunk.rejected,
        (state, action) => {
          state.loading = false;
          state.error =
            action.error.message || "Failed to update discount code status";
        }
      );

    // Update discount code
    builder
      .addCase(handleUpdateDiscountCodeThunk.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(handleUpdateDiscountCodeThunk.fulfilled, (state, action) => {
        state.loading = false;
        const index = state.discountCodes.findIndex(
          (code) => code.id === action.payload.id
        );
        if (index !== -1) {
          state.discountCodes[index] = action.payload;
        }
        state.message = "Discount code updated successfully";
        state.error = null;
      })
      .addCase(handleUpdateDiscountCodeThunk.rejected, (state, action) => {
        state.loading = false;
        state.error = action.error.message || "Failed to update discount code";
      });

    // Delete discount code
    builder
      .addCase(handleDeleteDiscountCodeThunk.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(handleDeleteDiscountCodeThunk.fulfilled, (state, action) => {
        state.loading = false;
        state.discountCodes = state.discountCodes.filter(
          (code) => code.id !== action.payload
        );
        if (state.pagination) {
          state.pagination.totalElements -= 1;
        }
        state.message = "Discount code deleted successfully";
        state.error = null;
      })
      .addCase(handleDeleteDiscountCodeThunk.rejected, (state, action) => {
        state.loading = false;
        state.error = action.error.message || "Failed to delete discount code";
      });
  },
});

export const { setLoading, setError, setMessage, clearMessage, clearError } =
  discountManagementSlice.actions;

// Selectors
export const selectDiscountCodes = (state: {
  discountManagement: DiscountCodeState;
}) => state.discountManagement.discountCodes;

export const selectDiscountLoading = (state: {
  discountManagement: DiscountCodeState;
}) => state.discountManagement.loading;

export const selectDiscountError = (state: {
  discountManagement: DiscountCodeState;
}) => state.discountManagement.error;

export const selectDiscountMessage = (state: {
  discountManagement: DiscountCodeState;
}) => state.discountManagement.message;

export const selectDiscountPagination = (state: {
  discountManagement: DiscountCodeState;
}) => state.discountManagement.pagination;

export default discountManagementSlice.reducer;
