import type { IEmployeeToChangeStatus } from "@/components/customer/EmployeeTable";
import { handleGetAllRuleByControlPointIdService } from "@/service/customer/controlPoint.service";
import {
    getAllEmployeeManagement,
    handleChangeInformationEmployee,
    handleChangeStatusRegisterPerson,
    handleCreateRegisteredPerson,
    handleDownloadTemplateEmployeeService,
    handleFilterEmployee,
    handleGetRulesByPerson,
    handleImportListEmployeeService,
} from "@/service/customer/employee.service";
import type {
    IBEData,
    IBEDataV3,
    IFilterEmployee,
    IGetDataBe,
} from "@/types/common.type";
import type { IRuleByControlPoint } from "@/types/controlPoint.type";
import type {
    IDataResponseAddNewEmployee,
    IEmployeeDetail,
    IEmployeeListBE,
    IEmployeeUpdate,
    IGetRuleByPerson,
    IImportEmployee,
    IModelValidateDetailEmployee,
    IPramFetchAll,
} from "@/types/employee.type";
import type { GenericErrors } from "@/types/error.type";
import type { Result } from "@hqoss/monads";
import { createAsyncThunk } from "@reduxjs/toolkit";

export const fetchAllEmployees = createAsyncThunk<
    Result<IGetDataBe<IEmployeeListBE>, GenericErrors>,
    IPramFetchAll
>(
    "listEmployee",
    async ({ page = 0, size = 5, customerPackageId }: IPramFetchAll) => {
        return await getAllEmployeeManagement(page, size, customerPackageId);
    }
);

export const createRegisteredPerson = createAsyncThunk<
    Result<IGetDataBe<IDataResponseAddNewEmployee>, GenericErrors>,
    IModelValidateDetailEmployee
>("createPersonByCustomer", async (person: IModelValidateDetailEmployee) => {
    return await handleCreateRegisteredPerson(person);
});
export const changeStatusRegisteredPerson = createAsyncThunk<
    Result<IGetDataBe<null>, GenericErrors>,
    IEmployeeToChangeStatus
>("changeStatus", async ({ id, isActive }: IEmployeeToChangeStatus) => {
    return await handleChangeStatusRegisterPerson(id, isActive);
});

export const handleUpdateInformationEmployee = createAsyncThunk<
    Result<IGetDataBe<IEmployeeDetail>, GenericErrors>,
    IEmployeeUpdate
>("updateInformationEmployee", async ({ person }: IEmployeeUpdate) => {
    return await handleChangeInformationEmployee(person);
});

export const handleFilterEmployeeByFullName = createAsyncThunk<
    Result<IGetDataBe<IEmployeeListBE>, GenericErrors>,
    IFilterEmployee
>(
    "filterEmployeeByFullName",
    async ({ fullName, page, size, customerPackageId }) => {
        return await handleFilterEmployee({
            fullName,
            page,
            size,
            customerPackageId,
        });
    }
);

export const handleGetAllRuleByControlPointIdThunk = createAsyncThunk<
    Result<IBEData<IRuleByControlPoint[]>, GenericErrors>,
    number
>("getAllRuleByControlPointId", async (controlPointId: number) => {
    return await handleGetAllRuleByControlPointIdService(controlPointId);
});
export const handleDownloadTemplateEmployeeThunk = createAsyncThunk(
    "downloadTemplate",
    async (customerPackageId: string) => {
        return await handleDownloadTemplateEmployeeService(customerPackageId);
    }
);

export const handleImportListEmployeeThunk = createAsyncThunk<
    Result<IBEData<string>, GenericErrors>,
    IImportEmployee
>("importEmployee", async (dataZip: IImportEmployee) => {
    return await handleImportListEmployeeService(dataZip);
});

export const handleGetRulesByPersonThunk = createAsyncThunk<
    Result<IBEDataV3<IGetRuleByPerson[]>, GenericErrors>,
    number
>("getRules", async (personId: number) => {
    return await handleGetRulesByPerson(personId);
});
