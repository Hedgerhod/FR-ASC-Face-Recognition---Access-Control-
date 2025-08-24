import type { IAdminState } from "@/types/admin.type";
import { None, Some } from "@hqoss/monads";
import { createSlice } from "@reduxjs/toolkit";
import {
  handleGetUserListThunk,
  handleRegisterSalerThunk,
  handleActivateUserThunk,
  handleDeactivateUserThunk,
} from "./Admin.thunk";
import type { RootState } from "@/store/store";

const initialState: IAdminState = {
  users: [],
  isLoading: false,
  error: None,
  message: "",
  pagination: null,
};

const adminManagement = createSlice({
  name: "admin",
  initialState,
  reducers: {
    clearAdminMessage: (state) => {
      state.message = "";
      state.error = None;
    },
  },
  extraReducers: (builder) => {
    // Get User List
    builder.addCase(handleGetUserListThunk.pending, (state) => {
      state.isLoading = true;
      state.error = None;
    });
    builder.addCase(handleGetUserListThunk.fulfilled, (state, action) => {
      if (action.payload.ok) {
        const { content, ...paginationInfo } = action.payload.ok;
        state.users = content;
        state.pagination = paginationInfo;
      } else if (action.payload.err) {
        state.error = Some({ general: [...action.payload.err.general] });
      }
      state.isLoading = false;
    });
    builder.addCase(handleGetUserListThunk.rejected, (state) => {
      state.isLoading = false;
      state.error = Some({ general: ["Error fetching user list"] });
    });

    // Register Saler
    builder.addCase(handleRegisterSalerThunk.pending, (state) => {
      state.isLoading = true;
      state.error = None;
    });
    builder.addCase(handleRegisterSalerThunk.fulfilled, (state, action) => {
      if (action.payload.ok) {
        state.message = action.payload.ok.message;
      } else if (action.payload.err) {
        state.error = Some({ general: [...action.payload.err.general] });
      }
      state.isLoading = false;
    });
    builder.addCase(handleRegisterSalerThunk.rejected, (state) => {
      state.isLoading = false;
      state.error = Some({ general: ["Error registering saler"] });
    });

    // Activate User
    builder.addCase(handleActivateUserThunk.pending, (state) => {
      state.isLoading = true;
      state.error = None;
    });
    builder.addCase(handleActivateUserThunk.fulfilled, (state, action) => {
      if (action.payload.ok) {
        state.message = action.payload.ok.message;
        const { userId } = action.payload.ok;
        const userIndex = state.users.findIndex(
          (user) => user.userID === userId
        );
        if (userIndex !== -1) {
          state.users[userIndex].isActive = true;
        }
      } else if (action.payload.err) {
        state.error = Some({ general: [...action.payload.err.general] });
      }
      state.isLoading = false;
    });
    builder.addCase(handleActivateUserThunk.rejected, (state) => {
      state.isLoading = false;
      state.error = Some({ general: ["Error activating user"] });
    });

    // Deactivate User
    builder.addCase(handleDeactivateUserThunk.pending, (state) => {
      state.isLoading = true;
      state.error = None;
    });
    builder.addCase(handleDeactivateUserThunk.fulfilled, (state, action) => {
      if (action.payload.ok) {
        state.message = action.payload.ok.message;
        const { userId } = action.payload.ok;
        const userIndex = state.users.findIndex(
          (user) => user.userID === userId
        );
        if (userIndex !== -1) {
          state.users[userIndex].isActive = false;
        }
      } else if (action.payload.err) {
        state.error = Some({ general: [...action.payload.err.general] });
      }
      state.isLoading = false;
    });
    builder.addCase(handleDeactivateUserThunk.rejected, (state) => {
      state.isLoading = false;
      state.error = Some({ general: ["Error deactivating user"] });
    });
  },
});

export const selectAdminUsers = (state: RootState) =>
  state.adminManagement.users;
export const selectAdminLoading = (state: RootState) =>
  state.adminManagement.isLoading;
export const selectAdminError = (state: RootState) =>
  state.adminManagement.error;
export const selectAdminMessage = (state: RootState) =>
  state.adminManagement.message;
export const selectAdminPagination = (state: RootState) =>
  state.adminManagement.pagination;
export const { clearAdminMessage } = adminManagement.actions;
export default adminManagement.reducer;
