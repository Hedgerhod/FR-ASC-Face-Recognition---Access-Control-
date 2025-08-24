export interface DiscountCodeCreateDTO {
  code: string;
  description?: string;
  discountType: "PERCENTAGE" | "FIXED";
  discountValue: number;
  maxUsage?: number;
  expiryDate?: string;
}

export interface DiscountCodeUpdateDTO {
  code?: string;
  description?: string;
  discountType?: "PERCENTAGE" | "FIXED";
  discountValue?: number;
  maxUsage?: number;
  expiryDate?: string;
}

export interface DiscountCodeResponseDTO {
  id: number;
  code: string;
  description?: string;
  discountType: "PERCENTAGE" | "FIXED";
  discountValue: number;
  maxUsage?: number;
  usedCount: number;
  expiryDate?: string;
  isActive: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface DiscountCodePagination {
  content: DiscountCodeResponseDTO[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
  first: boolean;
  last: boolean;
  numberOfElements: number;
}

export interface DiscountCodeState {
  discountCodes: DiscountCodeResponseDTO[];
  pagination: DiscountCodePagination | null;
  loading: boolean;
  error: string | null;
  message: string | null;
}
