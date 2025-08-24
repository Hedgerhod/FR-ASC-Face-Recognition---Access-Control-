import type { GenericErrors } from "@/types/error.type";
import { None, Some, type Option } from "@hqoss/monads";
import { createSlice } from "@reduxjs/toolkit";
import {
    createControlPointThunk,
    fetchAllControlPointByCustomerPackageThunk,
    fetchAllControlPointThunk,
    deleteControlPointThunk,
    searchControlPointsByNameThunk,
    handleDeleteControlPointRuleThunk,
    handleGetAllControlPointServiceUnassignedByCustomerPackageIdThunk,
} from "./ControlPoint.thunk";
import type { IBEControlPointFromAPI } from "@/types/controlPoint.type";
import type { RootState } from "@/store/store";

// Initial state for IBEControlPointFromAPI
const InitControlPointFromAPI: IBEControlPointFromAPI = {
    id: 0,
    name: "",
    location: "",
    description: "",
    customerPackageID: 0,
};

export interface IControlPointSlice {
    listControlPoint: IBEControlPointFromAPI[];
    listControlPointByCustomerPackageID: IBEControlPointFromAPI[];
    listControlPointUnassignedByCustomerPackageID: IBEControlPointFromAPI[];
    createControlPoint: IBEControlPointFromAPI;
    isLoading: boolean;
    isSearching: boolean;
    searchResults: IBEControlPointFromAPI[];
    searchQuery: string;
    message: string;
    error: Option<GenericErrors>;
}
const initialState: IControlPointSlice = {
    listControlPoint: [],
    listControlPointByCustomerPackageID: [],
    listControlPointUnassignedByCustomerPackageID: [],
    createControlPoint: InitControlPointFromAPI,
    isLoading: false,
    isSearching: false,
    searchResults: [],
    searchQuery: "",
    message: "",
    error: None,
};

const controlPoint = createSlice({
    name: "controlPoint",
    initialState,
    reducers: {
        initializeControlPoint: () => initialState,
        clearSearchResults: (state) => {
            state.searchResults = [];
            state.searchQuery = "";
            state.isSearching = false;
        },
        setSearchQuery: (state, action) => {
            state.searchQuery = action.payload;
        },
    },
    extraReducers: (builder) => {
        builder.addCase(createControlPointThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(createControlPointThunk.fulfilled, (state, action) => {
            state.isLoading = false;
            action.payload.match({
                ok: (data) => {
                    state.createControlPoint = data.data;
                },
                err: (error) => {
                    state.createControlPoint = InitControlPointFromAPI;
                    state.error = Some(error);
                },
            });
        });
        builder.addCase(createControlPointThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(fetchAllControlPointThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(
            fetchAllControlPointThunk.fulfilled,
            (state, action) => {
                state.isLoading = false;
                action.payload.match({
                    ok: (list) => {
                        state.listControlPoint = list.data
                            .content as IBEControlPointFromAPI[];
                    },
                    err: (error) => {
                        state.error = Some(error);
                    },
                });
            }
        );
        builder.addCase(fetchAllControlPointThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(
            fetchAllControlPointByCustomerPackageThunk.pending,
            (state) => {
                state.isLoading = true;
                state.error = None;
            }
        );
        builder.addCase(
            fetchAllControlPointByCustomerPackageThunk.fulfilled,
            (state, action) => {
                state.isLoading = false;
                action.payload.match({
                    ok: (list) => {
                        state.listControlPointByCustomerPackageID =
                            list.data?.content || [];
                    },
                    err: (error) => {
                        state.error = Some(error);
                    },
                });
            }
        );
        builder.addCase(
            fetchAllControlPointByCustomerPackageThunk.rejected,
            (state) => {
                state.isLoading = false;
                state.error = Some({ general: ["Error call Api slice"] });
            }
        );
        builder.addCase(
            handleGetAllControlPointServiceUnassignedByCustomerPackageIdThunk.pending,
            (state) => {
                state.isLoading = true;
                state.error = None;
            }
        );
        builder.addCase(
            handleGetAllControlPointServiceUnassignedByCustomerPackageIdThunk.fulfilled,
            (state, action) => {
                state.isLoading = false;
                action.payload.match({
                    ok: (list) => {
                        state.listControlPointUnassignedByCustomerPackageID =
                            list.data || [];
                    },
                    err: (error) => {
                        state.error = Some(error);
                    },
                });
            }
        );
        builder.addCase(
            handleGetAllControlPointServiceUnassignedByCustomerPackageIdThunk.rejected,
            (state) => {
                state.isLoading = false;
                state.error = Some({ general: ["Error call Api slice"] });
            }
        );
        builder.addCase(deleteControlPointThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(deleteControlPointThunk.fulfilled, (state, action) => {
            state.isLoading = false;
            action.payload.match({
                ok: (data) => {
                    state.message =
                        data.data.message ||
                        "Control point deleted successfully";
                },
                err: (error) => {
                    state.error = Some(error);
                },
            });
        });
        builder.addCase(deleteControlPointThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });

        // Search Control Points
        builder.addCase(searchControlPointsByNameThunk.pending, (state) => {
            state.isSearching = true;
            state.error = None;
        });
        builder.addCase(
            searchControlPointsByNameThunk.fulfilled,
            (state, action) => {
                state.isSearching = false;
                action.payload.match({
                    ok: (data) => {
                        state.searchResults = (data.data?.content ||
                            []) as IBEControlPointFromAPI[];
                        state.listControlPointByCustomerPackageID = (data.data
                            ?.content || []) as IBEControlPointFromAPI[];
                    },
                    err: (error) => {
                        state.searchResults = [];
                        state.error = Some(error);
                    },
                });
            }
        );
        builder.addCase(searchControlPointsByNameThunk.rejected, (state) => {
            state.isSearching = false;
            state.searchResults = [];
            state.error = Some({ general: ["Error searching control points"] });
        });
        builder.addCase(handleDeleteControlPointRuleThunk.pending, (state) => {
            state.error = None;
            state.isLoading = true;
        });
        builder.addCase(
            handleDeleteControlPointRuleThunk.fulfilled,
            (state, action) => {
                state.isSearching = false;
                action.payload.match({
                    ok: (data) => {
                        console.log(data);
                        state.isLoading = false;
                    },
                    err: (error) => {
                        state.error = Some(error);
                        state.isLoading = false;
                    },
                });
            }
        );
        builder.addCase(handleDeleteControlPointRuleThunk.rejected, (state) => {
            state.error = Some({ general: ["Error searching control points"] });
            state.isLoading = false;
        });
    },
});
export const selectIsLoading = (state: RootState) =>
    state.controlPoint.isLoading;
export const selectListControlPoint = (state: RootState) =>
    state.controlPoint.listControlPoint;

export const selectListControlPointByCustomerPackageID = (state: RootState) =>
    state.controlPoint.listControlPointByCustomerPackageID;
export const selectListControlPointUnassignedByCustomerPackageID = (
    state: RootState
) => state.controlPoint.listControlPointUnassignedByCustomerPackageID;
export const selectIsSearching = (state: RootState) =>
    state.controlPoint.isSearching;
export const selectSearchResults = (state: RootState) =>
    state.controlPoint.searchResults;
export const selectSearchQuery = (state: RootState) =>
    state.controlPoint.searchQuery;

export const { initializeControlPoint, clearSearchResults, setSearchQuery } =
    controlPoint.actions;
export default controlPoint.reducer;
