import type { IInitStateSlice } from "@/types/auth.type";
import { None, Some } from "@hqoss/monads";
import { createSlice } from "@reduxjs/toolkit";
import {
    handleAddContactThunk,
    handleDeleteContactThunk,
    handleGetDataProfileThunk,
    handleLoginThunk,
    handleLoginWithGoogleThunk,
    handleLogoutThunk,
    handleUpdateContactThunk,
    handleUpdateProfileThunk,
} from "./Auth.thunk";
import type { RootState } from "@/store/store";
import { InitDataProfile } from "@/data/auth.data";

const initialState: IInitStateSlice = {
    user: { email: "", roles: [], username: "" },
    error: None,
    profile: InitDataProfile,
    message: "",
    isLoading: false,
};

const authManagement = createSlice({
    name: "auth",
    initialState,
    reducers: {
        initializeAuth: () => initialState,
    },
    extraReducers: (builder) => {
        builder.addCase(handleLoginThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(handleLoginThunk.fulfilled, (state, action) => {
            action.payload.match({
                ok: (res) => {
                    state.user.email = res.data.email;
                    state.user.username = res.data.username;
                    state.user.roles = res.data.roles;
                    localStorage.setItem("accessToken", res.data.token);
                    localStorage.setItem("refreshToken", res.data.refreshToken);

                    const userObject = {
                        username: res.data.username,
                        roles: res.data.roles,
                        email: res.data.email,
                    };

                    localStorage.setItem("user", JSON.stringify(userObject));

                    // Dispatch user changed event to trigger notification setup
                    window.dispatchEvent(new CustomEvent("userChanged"));
                },
                err: (error) => {
                    state.user = { email: "", roles: [], username: "" };
                    state.error = Some(error);
                },
            });
            state.isLoading = false;
        });
        builder.addCase(handleLoginThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(handleGetDataProfileThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(
            handleGetDataProfileThunk.fulfilled,
            (state, action) => {
                action.payload.match({
                    ok: (res) => {
                        state.profile = res.data;
                    },
                    err: (error) => {
                        state.error = Some(error);
                    },
                });
                state.isLoading = false;
            }
        );
        builder.addCase(handleUpdateProfileThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(handleUpdateProfileThunk.fulfilled, (state, action) => {
            action.payload.match({
                ok: (res) => {
                    state.profile = res.data;
                },
                err: (error) => {
                    state.error = Some(error);
                },
            });
            state.isLoading = false;
        });
        builder.addCase(handleUpdateProfileThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error updating profile"] });
        });
        builder.addCase(handleGetDataProfileThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(handleLoginWithGoogleThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(
            handleLoginWithGoogleThunk.fulfilled,
            (state, action) => {
                action.payload.match({
                    ok: (res) => {
                        console.log(res);
                    },
                    err: (error) => {
                        state.error = Some(error);
                    },
                });
                state.isLoading = false;
            }
        );
        builder.addCase(handleLoginWithGoogleThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(handleAddContactThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(handleAddContactThunk.fulfilled, (state, action) => {
            action.payload.match({
                ok: (res) => {
                    console.log(res);
                },
                err: (error) => {
                    state.error = Some(error);
                },
            });
            state.isLoading = false;
        });
        builder.addCase(handleAddContactThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(handleDeleteContactThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(handleDeleteContactThunk.fulfilled, (state, action) => {
            action.payload.match({
                ok: (res) => {
                    console.log(res);
                },
                err: (error) => {
                    state.error = Some(error);
                },
            });
            state.isLoading = false;
        });
        builder.addCase(handleDeleteContactThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(handleUpdateContactThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(handleUpdateContactThunk.fulfilled, (state, action) => {
            action.payload.match({
                ok: (res) => {
                    console.log(res);
                },
                err: (error) => {
                    state.error = Some(error);
                },
            });
            state.isLoading = false;
        });
        builder.addCase(handleUpdateContactThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(handleLogoutThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(handleLogoutThunk.fulfilled, (state, action) => {
            action.payload.match({
                ok: (res) => {
                    console.log(res);
                },
                err: (error) => {
                    state.error = Some(error);
                },
            });
            state.isLoading = false;
        });
        builder.addCase(handleLogoutThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
    },
});

export const selectEmail = (state: RootState) =>
    state.authManagement?.user?.email;
export const selectMessage = (state: RootState) => state.authManagement.message;
export const selectLoading = (state: RootState) =>
    state.authManagement.isLoading;
export const selectRoles = (state: RootState) =>
    state.authManagement?.user?.roles;
export const selectUser = (state: RootState) => state.authManagement?.user;
export const selectProfile = (state: RootState) => state.authManagement.profile;

export const { initializeAuth } = authManagement.actions;
export default authManagement.reducer;
