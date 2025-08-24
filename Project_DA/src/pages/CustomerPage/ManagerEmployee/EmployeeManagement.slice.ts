import type { IEmployeeManagerSlice, IPagination } from "@/types/employee.type";
import { createSlice } from "@reduxjs/toolkit";
import { None, Some } from "@hqoss/monads";
import {
    changeStatusRegisteredPerson,
    createRegisteredPerson,
    fetchAllEmployees,
    handleDownloadTemplateEmployeeThunk,
    handleFilterEmployeeByFullName,
    handleGetAllRuleByControlPointIdThunk,
    handleGetRulesByPersonThunk,
    handleImportListEmployeeThunk,
    handleUpdateInformationEmployee,
} from "./EmployeeManagement.thunk";
import type { RootState } from "@/store/store";
import { initDataRuleByPerson } from "@/data/employee.data";

const initialState: IEmployeeManagerSlice = {
    employees: [],
    employeeCreated: None,
    employeeUpdate: None,
    dataRuleByPerson: initDataRuleByPerson,
    isLoading: false,
    message: "",
    error: None,
    searchKeyword: "",
    pagination: {
        page: 1,
        pageSize: 10,
        totalPages: 0,
        totalItems: 0,
    },
    importJobId: null,
};
const employeeManagement = createSlice({
    name: "employees",
    initialState: {
        ...initialState,
        importJobId: null as string | null,
    },
    reducers: {
        initializeEmployeeManagement: () => initialState,
        setImportJobId(state, action) {
            state.importJobId = action.payload;
        },
    },
    extraReducers: (builder) => {
        builder.addCase(fetchAllEmployees.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(fetchAllEmployees.fulfilled, (state, action) => {
            state.isLoading = false;
            action.payload.match({
                ok: (list) => {
                    state.employees = list.data!.content;
                    state.pagination.totalPages = list.data!.totalPages;
                    state.pagination.pageSize = list.data!.size;
                    state.pagination.totalItems = list.data!.totalElements;
                    state.error = None;
                },
                err: (error) => {
                    state.employees = [];
                    state.error = Some(error);
                },
            });
        });
        builder.addCase(fetchAllEmployees.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(createRegisteredPerson.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(createRegisteredPerson.fulfilled, (state, action) => {
            state.isLoading = false;
            action.payload.match({
                ok: (data) => {
                    state.employeeCreated = Some(data.data?.registeredPerson);
                    state.error = None;
                },
                err: (error) => {
                    state.employeeCreated = None;
                    state.error = Some(error);
                },
            });
        });
        builder.addCase(createRegisteredPerson.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api"] });
        });
        builder.addCase(changeStatusRegisteredPerson.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(
            changeStatusRegisteredPerson.fulfilled,
            (state, action) => {
                state.isLoading = false;
                action.payload.match({
                    ok: (data) => {
                        state.message = data.message;
                        state.error = None;
                    },
                    err: (error) => {
                        state.employees = [];
                        state.error = Some(error);
                    },
                });
            }
        );
        builder.addCase(changeStatusRegisteredPerson.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api"] });
        });
        builder.addCase(handleUpdateInformationEmployee.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(
            handleUpdateInformationEmployee.fulfilled,
            (state, action) => {
                state.isLoading = false;
                action.payload.match({
                    ok: (data) => {
                        state.message = data.message;
                        state.employeeUpdate = Some(data.data);
                        state.error = None;
                    },
                    err: (error) => {
                        state.employeeUpdate = None;
                        state.error = Some(error);
                    },
                });
            }
        );
        builder.addCase(handleUpdateInformationEmployee.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api"] });
        });
        builder.addCase(handleFilterEmployeeByFullName.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(
            handleFilterEmployeeByFullName.fulfilled,
            (state, action) => {
                state.isLoading = false;
                action.payload.match({
                    ok: (list) => {
                        state.employees = list.data!.content;
                        state.message = list.message;
                        state.error = None;
                    },
                    err: (error) => {
                        state.employees = [];
                        state.error = Some(error);
                    },
                });
            }
        );
        builder.addCase(handleFilterEmployeeByFullName.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api"] });
        });
        builder.addCase(
            handleGetAllRuleByControlPointIdThunk.pending,
            (state) => {
                state.isLoading = true;
                state.error = None;
            }
        );
        builder.addCase(
            handleGetAllRuleByControlPointIdThunk.fulfilled,
            (state, action) => {
                state.isLoading = false;
                action.payload.match({
                    ok: (list) => {
                        state.message = list.message;
                        state.error = None;
                    },
                    err: (error) => {
                        state.error = Some(error);
                    },
                });
            }
        );
        builder.addCase(
            handleGetAllRuleByControlPointIdThunk.rejected,
            (state) => {
                state.isLoading = false;
                state.error = Some({ general: ["Error call Api"] });
            }
        );
        builder.addCase(
            handleDownloadTemplateEmployeeThunk.pending,
            (state) => {
                state.isLoading = true;
                state.error = None;
            }
        );
        builder.addCase(
            handleDownloadTemplateEmployeeThunk.fulfilled,
            (state) => {
                state.isLoading = false;
            }
        );
        builder.addCase(
            handleDownloadTemplateEmployeeThunk.rejected,
            (state) => {
                state.isLoading = false;
                state.error = Some({ general: ["Error call Api slice"] });
            }
        );
        builder.addCase(handleImportListEmployeeThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(handleImportListEmployeeThunk.fulfilled, (state) => {
            state.isLoading = false;
        });
        builder.addCase(handleImportListEmployeeThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
        builder.addCase(handleGetRulesByPersonThunk.pending, (state) => {
            state.isLoading = true;
            state.error = None;
        });
        builder.addCase(
            handleGetRulesByPersonThunk.fulfilled,
            (state, action) => {
                action.payload.match({
                    ok: (val) => {
                        state.dataRuleByPerson = val.data;
                    },
                    err: (error) => {
                        state.error = Some(error);
                    },
                });
                state.isLoading = false;
            }
        );
        builder.addCase(handleGetRulesByPersonThunk.rejected, (state) => {
            state.isLoading = false;
            state.error = Some({ general: ["Error call Api slice"] });
        });
    },
});

export const selectEmployees = (state: RootState) =>
    state.employeeManagement.employees;
export const selectEmployeesCreate = (state: RootState) =>
    state.employeeManagement.employeeCreated;
export const selectLoading = (state: RootState) =>
    state.employeeManagement.isLoading;
export const selectMessage = (state: RootState) =>
    state.employeeManagement.message;
export const selectPagination = (state: RootState): IPagination => {
    return state.employeeManagement.pagination;
};
export const selectedDataRuleByPerson = (state: RootState) => {
    return state.employeeManagement.dataRuleByPerson;
};

export const selectError = (state: RootState) => state.employeeManagement.error;

export const { initializeEmployeeManagement, setImportJobId } =
    employeeManagement.actions;
export const selectImportJobId = (state: RootState) =>
    state.employeeManagement.importJobId;

export default employeeManagement.reducer;
