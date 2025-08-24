import {
    handleLogin,
    handleRegister,
    handleGetDataProfileService,
    handleUpdateProfileService,
    handleLoginWithGoogle,
    handleAddContact,
    handleDeleteContact,
    handleUpdateContact,
    handleLogout,
} from "@/service/Auth/auth.service";
import type {
    IBEAuthentication,
    ICustomerContacts,
    IDataProfile,
    IFormLogin,
    IFormRegister,
    ILoginWithGoogle,
    IMessageRegisterBE,
    IModelContact,
} from "@/types/auth.type";
import type { IBEData } from "@/types/common.type";
import type { GenericErrors } from "@/types/error.type";
import type { Result } from "@hqoss/monads";
import { createAsyncThunk } from "@reduxjs/toolkit";

export const handleLoginThunk = createAsyncThunk<
    Result<IBEAuthentication, GenericErrors>,
    IFormLogin
>("login", async (formLogin: IFormLogin) => {
    return await handleLogin(formLogin);
});

export const handleLogoutThunk = createAsyncThunk<Result<null, GenericErrors>>(
    "logout",
    async () => {
        return await handleLogout();
    }
);

export const handleRegisterThunk = createAsyncThunk<
    Result<IMessageRegisterBE, GenericErrors>,
    IFormRegister
>("register", async (formRegister: IFormRegister) => {
    return await handleRegister(formRegister);
});

export const handleGetDataProfileThunk = createAsyncThunk<
    Result<IBEData<IDataProfile>, GenericErrors>
>("profileUser", async () => {
    return await handleGetDataProfileService();
});

export const handleUpdateProfileThunk = createAsyncThunk<
    Result<IBEData<IDataProfile>, GenericErrors>,
    {
        fullName?: string;
        email?: string;
        companyName?: string;
        representativeName?: string;
        customerEmail?: string;
        phone?: string;
        address?: string;
    }
>("updateProfile", async (updateData) => {
    return await handleUpdateProfileService(updateData);
});

export const handleLoginWithGoogleThunk = createAsyncThunk<
    Result<IBEData<ILoginWithGoogle>, GenericErrors>
>("loginWithGoogle", async () => {
    return await handleLoginWithGoogle();
});

export const handleAddContactThunk = createAsyncThunk<
    Result<IBEData<ICustomerContacts>, GenericErrors>,
    IModelContact
>("addContacts", async (formData: IModelContact) => {
    return await handleAddContact(formData);
});

export const handleDeleteContactThunk = createAsyncThunk<
    Result<IBEData<string>, GenericErrors>,
    number
>("deleteContacts", async (idContact: number) => {
    return await handleDeleteContact(idContact);
});

export const handleUpdateContactThunk = createAsyncThunk<
    Result<IBEData<ICustomerContacts>, GenericErrors>,
    IModelContact
>("updateContacts", async (formData: IModelContact) => {
    return await handleUpdateContact(formData);
});
