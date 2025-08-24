import { createAsyncThunk } from "@reduxjs/toolkit";
import { discountService } from "@/service/Admin/discount.service";
import type {
  DiscountCodeCreateDTO,
  DiscountCodeUpdateDTO,
} from "@/types/discount.type";

export const handleGetDiscountCodesThunk = createAsyncThunk(
  "discountManagement/getDiscountCodes",
  async ({ page, size }: { page: number; size: number }) => {
    try {
      const response = await discountService.getAllDiscountCodes(page, size);
      return response;
    } catch (error: unknown) {
      const errorMessage =
        error instanceof Error
          ? error.message
          : "Failed to fetch discount codes";
      throw new Error(errorMessage);
    }
  }
);

export const handleCreateDiscountCodeThunk = createAsyncThunk(
  "discountManagement/createDiscountCode",
  async (discountData: DiscountCodeCreateDTO) => {
    try {
      const response = await discountService.createDiscountCode(discountData);
      return response;
    } catch (error: unknown) {
      const errorMessage =
        error instanceof Error
          ? error.message
          : "Failed to create discount code";
      throw new Error(errorMessage);
    }
  }
);

export const handleUpdateDiscountCodeThunk = createAsyncThunk(
  "discountManagement/updateDiscountCode",
  async ({
    id,
    discountData,
  }: {
    id: number;
    discountData: DiscountCodeUpdateDTO;
  }) => {
    try {
      const response = await discountService.updateDiscountCode(
        id,
        discountData
      );
      return response;
    } catch (error: unknown) {
      const errorMessage =
        error instanceof Error
          ? error.message
          : "Failed to update discount code";
      throw new Error(errorMessage);
    }
  }
);

export const handleDeleteDiscountCodeThunk = createAsyncThunk(
  "discountManagement/deleteDiscountCode",
  async (id: number) => {
    try {
      await discountService.deleteDiscountCode(id);
      return id;
    } catch (error: unknown) {
      const errorMessage =
        error instanceof Error
          ? error.message
          : "Failed to delete discount code";
      throw new Error(errorMessage);
    }
  }
);

export const handleUpdateDiscountCodeStatusThunk = createAsyncThunk(
  "discountManagement/updateDiscountCodeStatus",
  async ({ id, active }: { id: number; active: boolean }) => {
    try {
      const response = await discountService.updateDiscountCodeStatus(
        id,
        active
      );
      return response;
    } catch (error: unknown) {
      const errorMessage =
        error instanceof Error
          ? error.message
          : "Failed to update discount code status";
      throw new Error(errorMessage);
    }
  }
);
