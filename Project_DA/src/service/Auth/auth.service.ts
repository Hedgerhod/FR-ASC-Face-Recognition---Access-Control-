import {
  DataBEAuthentication,
  DataMessageRegisterDecoder,
  DataMessageForgotPasswordDecoder,
  type IBEAuthentication,
  type IFormLogin,
  type IFormRegister,
  type IFormForgotPassword,
  type IMessageRegisterBE,
  type IMessageForgotPasswordBE,
  DataProfileDecoder,
  type IDataProfile,
  type ILoginWithGoogle,
  LoginWithGoogleDecoder,
  type ICustomerContacts,
  type IModelContact,
  CustomerContactsDecoder,
} from "@/types/auth.type";
import {
  DecoderBEDataV4,
  STATUS_CODE,
  withApiResponseNewV2,
  type IBEData,
  type IBEDataV4,
} from "@/types/common.type";
import type { GenericErrors } from "@/types/error.type";
import { createServiceAxios } from "@/utils/axiosInstance";
import { Err, Ok, type Result } from "@hqoss/monads";
import axios from "axios";
import { nullable, string } from "decoders";
const authApi = createServiceAxios("userService");

export const handleLogin = async (
  formLogin: IFormLogin
): Promise<Result<IBEAuthentication, GenericErrors>> => {
  try {
    const { data } = await authApi.post(`auth/login`, formLogin, {
      withCredentials: true,
      headers: {
        "Content-Type": "application/json",
      },
    });
    if (data && data.statusCode !== STATUS_CODE.OK) {
      return Err({
        general: [data.message],
      });
    }
    const decoders = DataBEAuthentication.verify(data);

    if (decoders.statusCode != STATUS_CODE.OK) {
      return Err({ general: [decoders.message] });
    }
    return Ok(data);
  } catch (error: unknown) {
    if (axios.isAxiosError(error) && error.response) {
      return Err({
        general: [`${error.response.data.description}`],
      });
    }
    return Err({
      general: ["Err not support Service"],
    });
  }
};

export const handleLogout = async (): Promise<Result<null, GenericErrors>> => {
  try {
    const { data } = await authApi.post(
      `auth/logout`,
      {},
      {
        withCredentials: true,
      }
    );

    if (data.statusCode !== STATUS_CODE.OK) {
      return Err({
        general: [data.message],
      });
    }
    const decoders = withApiResponseNewV2(nullable(string)).verify(data);

    if (decoders.statusCode != STATUS_CODE.OK) {
      return Err({ general: [decoders.message] });
    }
    return Ok(data);
  } catch (error: unknown) {
    if (axios.isAxiosError(error) && error.response) {
      return Err({
        general: [`${error.response.data.description}`],
      });
    }
    return Err({
      general: ["Err not support Service"],
    });
  }
};

export const handleForgotPassword = async (
  formForgotPassword: IFormForgotPassword
): Promise<Result<IMessageForgotPasswordBE, GenericErrors>> => {
  try {
    const { data } = await authApi.post(
      `auth/forgot-password`,
      formForgotPassword,
      {
        withCredentials: true,
        headers: {
          "Content-Type": "application/json",
        },
      }
    );
    if (data && data.statusCode !== STATUS_CODE.OK) {
      return Err({
        general: [data.message],
      });
    }
    const decoders = DataMessageForgotPasswordDecoder.verify(data);
    if (!decoders) {
      return Err({ general: ["Data service not found"] });
    }
    return Ok(decoders);
  } catch (error: unknown) {
    if (axios.isAxiosError(error) && error.response) {
      return Err({
        general: [`${error.response.data.description}`],
      });
    }
    return Err({
      general: ["Err not support Service"],
    });
  }
};

export const handleRegister = async (
  formRegister: IFormRegister
): Promise<Result<IBEDataV4, GenericErrors>> => {
  try {
    const { data } = await authApi.post(`auth/register`, formRegister, {
      withCredentials: true,
      headers: {
        "Content-Type": "application/json",
      },
    });

    const decoders = DecoderBEDataV4.verify(data);
    if (decoders.statusCode != STATUS_CODE.CREATE) {
      return Err({ general: [decoders.message] });
    }
    return Ok(decoders);
  } catch {
    return Err({
      general: ["Err not support Service"],
    });
  }
};

export const handleGetDataProfileService = async (): Promise<
  Result<IBEData<IDataProfile>, GenericErrors>
> => {
  try {
    const { data } = await authApi.get("users/profile", {
      withCredentials: true,
    });
    if (data.statusCode != STATUS_CODE.OK) {
      return Err({ general: [data.message] });
    }
    const decoder = withApiResponseNewV2(DataProfileDecoder).verify(data);
    return Ok(decoder);
  } catch {
    return Err({ general: ["Service Error"] });
  }
};

export const handleUpdateProfileService = async (updateData: {
  fullName?: string;
  email?: string;
  companyName?: string;
  representativeName?: string;
  customerEmail?: string;
  phone?: string;
  address?: string;
}): Promise<Result<IBEData<IDataProfile>, GenericErrors>> => {
  try {
    const { data } = await authApi.put("users/profile", updateData, {
      withCredentials: true,
      headers: {
        "Content-Type": "application/json",
      },
    });
    if (data.statusCode != STATUS_CODE.OK) {
      return Err({ general: [data.message] });
    }
    const decoder = withApiResponseNewV2(DataProfileDecoder).verify(data);
    return Ok(decoder);
  } catch (error: unknown) {
    if (axios.isAxiosError(error) && error.response) {
      return Err({
        general: [
          `${error.response.data.description || "Update profile failed"}`,
        ],
      });
    }
    return Err({ general: ["Service Error"] });
  }
};

export const handleCheckProfileCompletenessService = async (): Promise<
  Result<boolean, GenericErrors>
> => {
  try {
    const { data } = await authApi.get("users/profile/check-completeness", {
      withCredentials: true,
    });
    if (data.statusCode != STATUS_CODE.OK) {
      return Err({ general: [data.message] });
    }
    return Ok(data.data);
  } catch (error: unknown) {
    if (axios.isAxiosError(error) && error.response) {
      return Err({
        general: [
          `${
            error.response.data.description ||
            "Check profile completeness failed"
          }`,
        ],
      });
    }
    return Err({ general: ["Service Error"] });
  }
};

export const handleLoginWithGoogle = async (): Promise<
  Result<IBEData<ILoginWithGoogle>, GenericErrors>
> => {
  try {
    const { data } = await authApi.get("auth/login/google/url", {
      withCredentials: true,
    });
    if (data.statusCode != STATUS_CODE.OK) {
      return Err({ general: [data.message] });
    }
    const decoder = withApiResponseNewV2(LoginWithGoogleDecoder).verify(data);
    return Ok(decoder);
  } catch {
    return Err({ general: ["Service Error"] });
  }
};
export const handleAddContact = async (
  formData: IModelContact
): Promise<Result<IBEData<ICustomerContacts>, GenericErrors>> => {
  try {
    const { data } = await authApi.post("users/profile/contacts", formData, {
      withCredentials: true,
      headers: {
        "Content-Type": "application/json",
      },
    });
    if (data.statusCode != STATUS_CODE.CREATE) {
      return Err({ general: [data.message] });
    }
    const decoder = withApiResponseNewV2(CustomerContactsDecoder).verify(data);
    return Ok(decoder);
  } catch {
    return Err({ general: ["Service Error"] });
  }
};

export const handleDeleteContact = async (
  idContact: number
): Promise<Result<IBEData<string>, GenericErrors>> => {
  try {
    const { data } = await authApi.delete(
      `users/profile/contacts/${idContact}`,
      {
        withCredentials: true,
      }
    );
    if (data.statusCode != STATUS_CODE.OK) {
      return Err({ general: [data.message] });
    }
    const decoder = withApiResponseNewV2(string).verify(data);
    return Ok(decoder);
  } catch {
    return Err({ general: ["Service Error"] });
  }
};

export const handleUpdateContact = async (
  formData: IModelContact
): Promise<Result<IBEData<ICustomerContacts>, GenericErrors>> => {
  try {
    const { data } = await authApi.put("users/profile/contacts", formData, {
      withCredentials: true,
      headers: {
        "Content-Type": "application/json",
      },
    });
    if (data.statusCode != STATUS_CODE.OK) {
      return Err({ general: [data.message] });
    }
    const decoder = withApiResponseNewV2(CustomerContactsDecoder).verify(data);
    return Ok(decoder);
  } catch {
    return Err({ general: ["Service Error"] });
  }
};
