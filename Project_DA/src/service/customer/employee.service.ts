import {
  STATUS_CODE,
  withApiResponse,
  withApiResponseNewV3,
  type IBEData,
  type IBEDataV3,
  type IFilterEmployee,
  type IGetDataBe,
} from "@/types/common.type";
import {
  dataResponseAddNewEmployeeDecoder,
  employeeDetailDecoder,
  employeeListBEDecoder,
  getRuleByPersonDecoder,
  type IDataResponseAddNewEmployee,
  type IEmployeeDetail,
  type IEmployeeListBE,
  type IGetRuleByPerson,
  type IImportEmployee,
  type IModelValidateDetailEmployee,
  type IUserProfileDTO,
} from "@/types/employee.type";
import { type GenericErrors } from "@/types/error.type";
import { createServiceAxios } from "@/utils/axiosInstance";
import { Err, Ok, type Result } from "@hqoss/monads";
import axios from "axios";
import { array } from "decoders";

const employeeApi = createServiceAxios("customer");

export const getAllEmployeeManagement = async (
  page: number,
  size: number,
  customerPackageId: string
): Promise<Result<IGetDataBe<IEmployeeListBE>, GenericErrors>> => {
  try {
    const { data } = await employeeApi.get(
      `registered-persons?customerPackageId=${customerPackageId}&page=${
        page - 1
      }&size=${size}`,
      {
        withCredentials: true,
      }
    );
    const decoders = withApiResponse(employeeListBEDecoder).verify(data);

    if (!decoders.success) {
      return Err({ general: [decoders.message] });
    }

    return Ok(decoders);
  } catch(error) {
    console.error("Error fetching employee management:", error);
    return Err({
      general: ["Err not support"],
    });
  }
};

export const getEmployeeRegisteredPersonById = async (
  employeeId: number
): Promise<Result<IEmployeeDetail, GenericErrors>> => {
  try {
    const { data } = await employeeApi.get(`registered-persons/${employeeId}`, {
      withCredentials: true,
    });
    const decoders = withApiResponse(employeeDetailDecoder).verify(data);
    if (!decoders.success) {
      return Err({ general: [decoders.message] });
    }
    return Ok(decoders.data!);
  } catch {
    return Err({
      general: ["Err not support"],
    });
  }
};

export const handleCreateRegisteredPerson = async (
  dataPerson: IModelValidateDetailEmployee
): Promise<Result<IGetDataBe<IDataResponseAddNewEmployee>, GenericErrors>> => {
  try {
    const formData = new FormData();
    formData.append(
      "controlPointIds",
      JSON.stringify(dataPerson.controlPointIds)
    );
    formData.append("fullName", dataPerson.fullName);
    formData.append("identifierCode", dataPerson.identifierCode);
    formData.append("role", dataPerson.role);
    formData.append("phone", dataPerson.phone);
    formData.append("isActive", String(dataPerson.isActive));
    formData.append("customerPackageID", String(dataPerson.customerPackageID));

    // Add email if role is SECURITY_GUARD
    if (dataPerson.role === "SECURITY_GUARD" && dataPerson.email) {
      formData.append("email", dataPerson.email);
    }

    if (dataPerson.faceImageFile instanceof File) {
      formData.append("faceImageFiles", dataPerson.faceImageFile);
    } else {
      return Err({ general: ["faceImageFiles is not File"] });
    }

    const { data } = await employeeApi.post(`registered-persons`, formData, {
      headers: {
        "Content-Type": "multipart/form-data",
      },
      withCredentials: true,
    });

    if (!data.success) {
      return Err({
        general: [data.message || "Operation failed"],
        serverMessage: data.message,
      });
    }
    const decoders = withApiResponse(dataResponseAddNewEmployeeDecoder).verify(
      data
    );
    return Ok(decoders);
  } catch (e) {
    if (axios.isAxiosError(e) && e.response) {
      const serverData = e.response.data;
      const message =
        typeof serverData === "object" && serverData.message
          ? serverData.message
          : "Unknown server error";

      return Err({ general: [message], serverMessage: message });
    }
    return Err({
      general: ["Err not support"],
    });
  }
};

export const handleChangeStatusRegisterPerson = async (
  idPerson: number,
  status: boolean
): Promise<Result<IGetDataBe<null>, GenericErrors>> => {
  try {
    const { data } = !status
      ? await employeeApi.put(
          `registered-persons/${idPerson}/reactivate`,
          null,
          {
            withCredentials: true,
          }
        )
      : await employeeApi.put(
          `registered-persons/${idPerson}/deactivate`,
          null,
          {
            withCredentials: true,
          }
        );

    if (data.statusCode != STATUS_CODE.OK) {
      return Err({ generic: [data.message] });
    }

    return Ok(data);
  } catch {
    return Err({ generic: ["Unexpected error occurred"] });
  }
};

export const handleChangeInformationEmployee = async (
  personInfo: IModelValidateDetailEmployee
): Promise<Result<IGetDataBe<IEmployeeDetail>, GenericErrors>> => {
  try {
    const formData = new FormData();
    formData.append(
      "controlPointIds",
      JSON.stringify(personInfo.controlPointIds)
    );
    formData.append("fullName", personInfo.fullName);
    formData.append("identifierCode", personInfo.identifierCode);
    formData.append("role", personInfo.role);
    formData.append("phone", personInfo.phone);
    formData.append("isActive", String(personInfo.isActive));
    formData.append("customerPackageID", String(personInfo.customerPackageID));

    // Add email if role is SECURITY_GUARD
    if (personInfo.role === "SECURITY_GUARD" && personInfo.email) {
      formData.append("email", personInfo.email);
    }

    if (personInfo.faceImageFile instanceof File) {
      formData.append("faceImageFiles", personInfo.faceImageFile);
    }
    console.log("co vao day");

    const { data } = await employeeApi.put(
      `registered-persons/${personInfo.idPerson}`,
      formData,
      {
        headers: {
          "Content-Type": "multipart/form-data",
        },
        withCredentials: true,
      }
    );
    console.log("data:", data);

    if (data.statusCode != STATUS_CODE.OK) {
      return Err({ generic: [data.message] });
    }
    return Ok(data);
  } catch (error) {
    return Err({ generic: [error.response.data.message] });
  }
};

export const handleFilterEmployee = async ({
  fullName,
  page = 0,
  size = 10,
  customerPackageId,
}: IFilterEmployee): Promise<
  Result<IGetDataBe<IDataResponseAddNewEmployee>, GenericErrors>
> => {
  try {
    const params = new URLSearchParams({
      page: page.toString(),
      size: size.toString(),
    });

    if (fullName && fullName.trim() !== "") {
      params.append("fullName", fullName);
    }

    if (customerPackageId) {
      params.append("customerPackageId", customerPackageId.toString());
    }

    const { data } = await employeeApi.get(
      `registered-persons/search?${params.toString()}`,
      {
        withCredentials: true,
      }
    );

    if (!data.success) {
      return Err({ generic: data.message });
    }
    return Ok(data);
  } catch {
    return Err({ generic: ["Unexpected error occurred"] });
  }
};

export const handleGetGuardInfo = async (
  guardId: number
): Promise<Result<IGetDataBe<IUserProfileDTO>, GenericErrors>> => {
  try {
    const userApi = createServiceAxios("userService");
    const { data } = await userApi.get(`users/${guardId}/info`, {
      withCredentials: true,
    });

    if (!data.success) {
      return Err({ generic: data.message });
    }
    return Ok(data);
  } catch {
    return Err({ generic: ["Unexpected error occurred"] });
  }
};

export const handleResetGuardPassword = async (
  guardId: number
): Promise<Result<IGetDataBe<{ message: string }>, GenericErrors>> => {
  try {
    const accessManagementApi = createServiceAxios("accessManagement");
    const { data } = await accessManagementApi.post(
      `guard-schedules/guard/${guardId}/reset-password`,
      {},
      {
        withCredentials: true,
      }
    );

    if (!data.success) {
      return Err({ generic: data.message });
    }
    return Ok(data);
  } catch {
    return Err({ generic: ["Unexpected error occurred"] });
  }
};

export const handleCheckSecurityGuardHasAccount = async (
  personId: number
): Promise<Result<IGetDataBe<boolean>, GenericErrors>> => {
  try {
    const accessManagementApi = createServiceAxios("accessManagement");
    const { data } = await accessManagementApi.get(
      `registered-persons/security-guards/hasAccount?personId=${personId}`,
      {
        withCredentials: true,
      }
    );

    if (!data.success) {
      return Err({ generic: data.message });
    }
    return Ok(data);
  } catch {
    return Err({ generic: ["Unexpected error occurred"] });
  }
};

export const handleCreateGuardAccount = async (
  personId: number,
  email: string,
  customerPackageId?: number
): Promise<Result<IGetDataBe<{ message: string }>, GenericErrors>> => {
  try {
    const accessManagementApi = createServiceAxios("accessManagement");
    const params = new URLSearchParams({
      email: email.trim(),
    });

    if (customerPackageId) {
      params.append("customerPackageId", customerPackageId.toString());
    }

    const { data } = await accessManagementApi.post(
      `registered-persons/${personId}/create-guard-account?${params.toString()}`,
      {},
      {
        withCredentials: true,
      }
    );

    if (!data.success) {
      return Err({ generic: data.message });
    }
    return Ok(data);
  } catch {
    return Err({ generic: ["Unexpected error occurred"] });
  }
};

export const handleRemoveControlPointFromEmployee = async (
  personId: number,
  controlPointId: number
): Promise<Result<IGetDataBe<{ message: string }>, GenericErrors>> => {
  try {
    const employeeApi = createServiceAxios("customer");

    // Use the new API endpoint to remove control point from employee directly
    const { data } = await employeeApi.delete(
      `register-person-access/control-point/${controlPointId}/from-person/${personId}`,
      {
        withCredentials: true,
      }
    );

    if (!data.success) {
      return Err({
        generic: [
          data.message || "Failed to remove control point from employee",
        ],
      });
    }

    return Ok({
      success: true,
      statusCode: 200,
      timestamp: new Date(),
      message: "Control point removed from employee successfully",
      description: "Control point access has been removed",
      data: { message: "Control point removed from employee successfully" },
    });
  } catch (error) {
    console.error("Error removing control point from employee:", error);
    return Err({ generic: ["Failed to remove control point from employee"] });
  }
};

export const handleRemoveRuleFromEmployee = async (
  personId: number,
  ruleId: number
): Promise<Result<IGetDataBe<{ message: string }>, GenericErrors>> => {
  try {
    const employeeApi = createServiceAxios("customer");

    // Use the new API endpoint to remove specific rule from employee
    const { data } = await employeeApi.delete(
      `register-person-access/rule/${ruleId}/from-person/${personId}`,
      {
        withCredentials: true,
      }
    );

    if (!data.success) {
      return Err({
        generic: [data.message || "Failed to remove rule from employee"],
      });
    }

    return Ok({
      success: true,
      statusCode: 200,
      timestamp: new Date(),
      message: "Rule removed from employee successfully",
      description: "Rule access has been removed",
      data: { message: "Rule removed from employee successfully" },
    });
  } catch (error) {
    console.error("Error removing rule from employee:", error);
    return Err({ generic: ["Failed to remove rule from employee"] });
  }
};

export const handleDownloadTemplateEmployeeService = async (
  customerPackageId: string
) => {
  try {
    const { data } = await employeeApi.get(
      `registered-persons/import/template?customerPackageId=${customerPackageId}`,
      { withCredentials: true, responseType: "blob" }
    );
    const url = window.URL.createObjectURL(new Blob([data]));
    const link = document.createElement("a");
    link.href = url;
    link.setAttribute("download", "employee_import_template.zip");
    document.body.appendChild(link);
    link.click();
    link.remove();
  } catch {
    // Error handling
  }
};

export const handleImportListEmployeeService = async (
  dataZip: IImportEmployee
): Promise<Result<IBEData<string>, GenericErrors>> => {
  try {
    const formData = new FormData();
    formData.append("customerPackageId", dataZip.customerPackageId);
    if (dataZip.file instanceof File) {
      formData.append("file", dataZip.file);
    }
    const { data } = await employeeApi.post(
      `registered-persons/import/upload-zip`,
      formData,
      {
        headers: {
          "Content-Type": "multipart/form-data",
        },
        withCredentials: true,
      }
    );

    if (data && data.success === false) {
      return Err({
        general: [data.description || data.message || "Import failed"],
        serverMessage: data.message,
      });
    }
    if (data && String(data.statusCode).startsWith("2")) {
      return Ok(data);
    }
    // Nếu không đúng, trả về lỗi chung
    return Err({
      general: [data && data.message ? data.message : "Import failed"],
    });
  } catch {
    return Err({
      general: ["Unknown server error"],
    });
  }
};

export const handleDeleteRegisteredPersonService = async (
  registeredPersonId: number
): Promise<Result<IBEData<null>, GenericErrors>> => {
  try {
    const { data } = await employeeApi.delete(
      `registered-persons/${registeredPersonId}/delete-all`,
      {
        withCredentials: true,
      }
    );

    if (!data.success) {
      return Err({
        general: [data.message || "Delete failed"],
        serverMessage: data.message,
      });
    }

    return Ok(data);
  } catch (e) {
    if (axios.isAxiosError(e) && e.response) {
      const serverData = e.response.data;
      const message =
        typeof serverData === "object" && serverData.message
          ? serverData.message
          : "Unknown server error";

      return Err({ general: [message], serverMessage: message });
    }
    return Err({
      general: ["Unexpected error occurred"],
    });
  }
};

export const handleGetRulesByPerson = async (
  personId: number
): Promise<Result<IBEDataV3<IGetRuleByPerson[]>, GenericErrors>> => {
  try {
    const { data } = await employeeApi.get(
      `register-person-access/rules/by-person/${personId}`,
      {
        withCredentials: true,
      }
    );
    const decoder = withApiResponseNewV3(array(getRuleByPersonDecoder)).verify(
      data
    );

    return Ok(decoder);
  } catch (error: unknown) {
    console.error(error);
    return Err({ generic: ["Error Service"] });
  }
};
