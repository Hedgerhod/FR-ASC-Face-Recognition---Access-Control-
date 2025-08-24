import { validateProfileForm } from '@/utils/validation';
import { useCallback, useState } from 'react';

export interface UseProfileValidationProps {
  formData: {
    fullName?: string;
    email?: string;
    companyName?: string;
    representativeName?: string;
    customerEmail?: string;
    phone?: string;
    address?: string;
  };
}

export interface UseProfileValidationReturn {
  errors: Record<string, string>;
  validateForm: () => boolean;
  clearErrors: () => void;
  clearFieldError: (field: string) => void;
  hasErrors: boolean;
}

/**
 * Custom hook for profile form validation
 * Provides validation functions and error state management
 */
export const useProfileValidation = ({ formData }: UseProfileValidationProps): UseProfileValidationReturn => {
  const [errors, setErrors] = useState<Record<string, string>>({});

  const validateForm = useCallback((): boolean => {
    const validationErrors = validateProfileForm(formData);
    setErrors(validationErrors);
    return Object.keys(validationErrors).length === 0;
  }, [formData]);

  const clearErrors = useCallback(() => {
    setErrors({});
  }, []);

  const clearFieldError = useCallback((field: string) => {
    setErrors(prev => {
      const newErrors = { ...prev };
      delete newErrors[field];
      return newErrors;
    });
  }, []);

  const hasErrors = Object.keys(errors).length > 0;

  return {
    errors,
    validateForm,
    clearErrors,
    clearFieldError,
    hasErrors,
  };
};
