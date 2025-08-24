import {
  fetchSecurityGuardLoginLogsByCustomerPackageThunk,
} from "@/pages/CustomerPage/SecurityGuardLogs/SecurityGuardLogs.thunk";
import type { RootState } from "@/store/store";
import type { GenericErrors } from "@/types/error.type";
import type { ISecurityGuardLoginLog, ISecurityGuardLoginLogFilters } from "@/types/securityGuard.type";
import { None, Some, type Option } from "@hqoss/monads";
import { createSlice, type PayloadAction } from "@reduxjs/toolkit";

interface ISecurityGuardLogsSlice {
  loginLogs: ISecurityGuardLoginLog[];
  totalElements: number;
  totalPages: number;
  currentPage: number;
  pageSize: number;
  hasNext: boolean;
  hasPrevious: boolean;
  filters: ISecurityGuardLoginLogFilters;
  isLoading: boolean;
  error: Option<GenericErrors>;
  message: string;
}

const initialState: ISecurityGuardLogsSlice = {
  loginLogs: [],
  totalElements: 0,
  totalPages: 0,
  currentPage: 0,
  pageSize: 10,
  hasNext: false,
  hasPrevious: false,
  filters: {
    page: 0,
    size: 10,
    sortBy: "loginTime",
    sortDirection: "desc",
  },
  isLoading: false,
  error: None,
  message: "",
};

const securityGuardLogsSlice = createSlice({
  name: "securityGuardLogs",
  initialState,
  reducers: {
    setFilters: (state, action: PayloadAction<Partial<ISecurityGuardLoginLogFilters>>) => {
      state.filters = { ...state.filters, ...action.payload };
    },
    restoreFilters: (state, action: PayloadAction<Partial<ISecurityGuardLoginLogFilters>>) => {
      // Restore filters from localStorage or navigation state
      state.filters = { ...state.filters, ...action.payload };
    },
    resetFilters: (state) => {
      // Only reset actual filter fields, keep pagination, search, and sort
      state.filters = {
        ...state.filters, // Keep existing search, sort, pagination
        // Reset only filter-specific fields
        guardPersonId: undefined,
        controlPointId: undefined,
        loginStatus: undefined,
        startDate: undefined,
        endDate: undefined,
        page: 0, // Reset to first page when filters change
      };
    },
    setError: (state, action: PayloadAction<Option<GenericErrors>>) => {
      state.error = action.payload;
    },
    clearError: (state) => {
      state.error = None;
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchSecurityGuardLoginLogsByCustomerPackageThunk.pending, (state) => {
        state.isLoading = true;
        state.error = None;
      })
      .addCase(fetchSecurityGuardLoginLogsByCustomerPackageThunk.fulfilled, (state, action) => {
        state.isLoading = false;
        if (action.payload.isOk()) {
          const data = action.payload.unwrap().data;
          state.loginLogs = data.content;
          state.totalElements = data.totalElements;
          state.totalPages = data.totalPages;
          state.currentPage = data.currentPage;
          state.pageSize = data.pageSize;
          state.hasNext = data.hasNext;
          state.hasPrevious = data.hasPrevious;
          state.message = "Security guard login logs fetched successfully";
          state.error = None;
        } else {
          const errorData = action.payload.err();
          state.error = errorData;
          state.message = "Failed to fetch security guard login logs";
        }
      })
      .addCase(fetchSecurityGuardLoginLogsByCustomerPackageThunk.rejected, (state, action) => {
        state.isLoading = false;
        state.error = Some({ general: [action.error.message || "Failed to fetch security guard login logs"] });
        state.message = "Failed to fetch security guard login logs";
      });
  },
});

export const { setFilters, restoreFilters, resetFilters, setError, clearError } = securityGuardLogsSlice.actions;

// Selectors
export const selectSecurityGuardLoginLogs = (state: RootState) => state.securityGuardLogs.loginLogs;
export const selectSecurityGuardLogsState = (state: RootState) => state.securityGuardLogs;
export const selectSecurityGuardLogsFilters = (state: RootState) => state.securityGuardLogs.filters;
export const selectSecurityGuardLogsLoading = (state: RootState) => state.securityGuardLogs.isLoading;
export const selectSecurityGuardLogsError = (state: RootState) => state.securityGuardLogs.error;

export default securityGuardLogsSlice.reducer;
