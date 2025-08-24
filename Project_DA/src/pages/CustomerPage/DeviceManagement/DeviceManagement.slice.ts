import type { IInitDeviceManagementSlice } from "@/types/device.type";
import { None, Some } from "@hqoss/monads";
import { createSlice } from "@reduxjs/toolkit";
import {
    getAllDeviceManagementThunk,
    getAllIntegrationConfigThunk,
    getAllRegionMappingThunk,
    getIntegrationConfigByIdThunk,
    handleAddNewDeviceThunk,
    handleCreateConfigDeviceThunk,
    handleDeleteConfigDeviceThunk,
    handleDeleteDeviceThunk,
    handleEditConfigDeviceThunk,
    handleToggleDeviceThunk,
    handleUpdateDeviceThunk,
} from "./DeviceManagement.thunk";
import type { RootState } from "@/store/store";

const initialState: IInitDeviceManagementSlice = {
    dataDeviceManagement: [],
    dataIntegrationConfig: [],
    dataRegionMapping: [],
    isLoading: false,
    message: "",
    error: None,
};

const deviceManagement = createSlice({
    name: "deviceManagement",
    initialState,
    reducers: {
        initializeDeviceManagement: () => initialState,
    },
    extraReducers: (builder) => {
        builder.addCase(getAllIntegrationConfigThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(
            getAllIntegrationConfigThunk.fulfilled,
            (state, action) => {
                state.isLoading = false;
                action.payload.match({
                    ok: (list) => {
                        state.dataIntegrationConfig = list.data;
                        state.error = None;
                    },
                    err: (error) => {
                        state.error = Some(error);
                    },
                });
            }
        );
        builder.addCase(getAllIntegrationConfigThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(getAllDeviceManagementThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(
            getAllDeviceManagementThunk.fulfilled,
            (state, action) => {
                state.isLoading = false;
                action.payload.match({
                    ok: (list) => {
                        state.dataDeviceManagement = list.data;
                        state.error = None;
                    },
                    err: (error) => {
                        state.error = Some(error);
                    },
                });
            }
        );
        builder.addCase(getAllDeviceManagementThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(getAllRegionMappingThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(getAllRegionMappingThunk.fulfilled, (state, action) => {
            state.isLoading = false;
            action.payload.match({
                ok: (list) => {
                    state.dataRegionMapping = list.data;
                    state.error = None;
                },
                err: (error) => {
                    state.error = Some(error);
                },
            });
        });
        builder.addCase(getAllRegionMappingThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(handleCreateConfigDeviceThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(
            handleCreateConfigDeviceThunk.fulfilled,
            (state, action) => {
                state.isLoading = false;
                action.payload.match({
                    ok: (list) => {
                        console.log(list);
                        state.error = None;
                    },
                    err: (error) => {
                        state.error = Some(error);
                    },
                });
            }
        );
        builder.addCase(handleCreateConfigDeviceThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(handleDeleteConfigDeviceThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(
            handleDeleteConfigDeviceThunk.fulfilled,
            (state, action) => {
                state.isLoading = false;
                action.payload.match({
                    ok: (list) => {
                        console.log(list);
                        state.error = None;
                    },
                    err: (error) => {
                        state.error = Some(error);
                    },
                });
            }
        );
        builder.addCase(handleDeleteConfigDeviceThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(getIntegrationConfigByIdThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(
            getIntegrationConfigByIdThunk.fulfilled,
            (state, action) => {
                state.isLoading = false;
                action.payload.match({
                    ok: (list) => {
                        console.log(list);
                        state.error = None;
                    },
                    err: (error) => {
                        state.error = Some(error);
                    },
                });
            }
        );
        builder.addCase(getIntegrationConfigByIdThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(handleEditConfigDeviceThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(
            handleEditConfigDeviceThunk.fulfilled,
            (state, action) => {
                state.isLoading = false;
                action.payload.match({
                    ok: (list) => {
                        console.log(list);
                        state.error = None;
                    },
                    err: (error) => {
                        state.error = Some(error);
                    },
                });
            }
        );
        builder.addCase(handleEditConfigDeviceThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(handleToggleDeviceThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(handleToggleDeviceThunk.fulfilled, (state, action) => {
            state.isLoading = false;
            action.payload.match({
                ok: (data) => {
                    console.log(data);
                    state.error = None;
                },
                err: (error) => {
                    state.error = Some(error);
                },
            });
        });
        builder.addCase(handleToggleDeviceThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(handleDeleteDeviceThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(handleDeleteDeviceThunk.fulfilled, (state, action) => {
            state.isLoading = false;
            action.payload.match({
                ok: (data) => {
                    console.log(data);
                    state.error = None;
                },
                err: (error) => {
                    state.error = Some(error);
                },
            });
        });
        builder.addCase(handleDeleteDeviceThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(handleAddNewDeviceThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(handleAddNewDeviceThunk.fulfilled, (state, action) => {
            state.isLoading = false;
            action.payload.match({
                ok: (data) => {
                    console.log(data);
                    state.error = None;
                },
                err: (error) => {
                    state.error = Some(error);
                },
            });
        });
        builder.addCase(handleAddNewDeviceThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(handleUpdateDeviceThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(handleUpdateDeviceThunk.fulfilled, (state, action) => {
            state.isLoading = false;
            action.payload.match({
                ok: (data) => {
                    console.log(data);
                    state.error = None;
                },
                err: (error) => {
                    state.error = Some(error);
                },
            });
        });
        builder.addCase(handleUpdateDeviceThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
    },
});

export const selectDeviceManagement = (state: RootState) => {
    return state.deviceManagement.dataDeviceManagement;
};
export const selectIntegrationConfig = (state: RootState) => {
    return state.deviceManagement.dataIntegrationConfig;
};
export const selectRegionMapping = (state: RootState) => {
    return state.deviceManagement.dataRegionMapping;
};
export const selectLoading = (state: RootState) => {
    return state.deviceManagement.isLoading;
};
export const { initializeDeviceManagement } = deviceManagement.actions;

export default deviceManagement.reducer;
