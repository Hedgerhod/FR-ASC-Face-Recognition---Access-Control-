import type { RootState } from "@/store/store";
import type {
    IInitStateRegisterSlice,
    IStateRegisterStep1,
} from "@/types/auth.type";
import { None, Some } from "@hqoss/monads";
import { createSlice, type PayloadAction } from "@reduxjs/toolkit";
import { handleRegisterThunk } from "../Auth.thunk";

const initialState: IInitStateRegisterSlice = {
    formStepFirst: { email: "", fullName: "", phone: "" },
    isLoading: false,
    message: "",
    error: None,
    stepRegister: 1,
};

const registerManagement = createSlice({
    name: "register",
    initialState,
    reducers: {
        initializeRegister: () => initialState,
        setFormSlice(
            state,
            action: PayloadAction<Partial<IStateRegisterStep1>>
        ) {
            state.formStepFirst = { ...state.formStepFirst, ...action.payload };
        },
        setStepSlice(state, action: PayloadAction<number>) {
            state.stepRegister = action.payload;
        },
        resetRegisterSlice(state) {
            state.stepRegister = 1;
            state.formStepFirst = { email: "", fullName: "", phone: "" };
        },
    },
    extraReducers: (builder) => {
        builder.addCase(handleRegisterThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(handleRegisterThunk.fulfilled, (state, action) => {
            action.payload.match({
                ok: (data) => {
                    state.message = data.message;
                },
                err: (error) => {
                    console.log("error:", error);

                    state.error = Some(error);
                },
            });
            state.isLoading = false;
        });
        builder.addCase(handleRegisterThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
    },
});

export const selectFormStep1 = (state: RootState) =>
    state.registerManagement.formStepFirst;
export const selectStep = (state: RootState) =>
    state.registerManagement.stepRegister;
export const selectLoading = (state: RootState) =>
    state.registerManagement.isLoading;
export const {
    initializeRegister,
    setFormSlice,
    setStepSlice,
    resetRegisterSlice,
} = registerManagement.actions;
export default registerManagement.reducer;
