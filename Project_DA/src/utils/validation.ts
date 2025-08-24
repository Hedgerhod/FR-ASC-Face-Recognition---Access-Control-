/**
 * Frontend validation utilities that match backend validation constraints
 * These validators align with the backend @Valid annotations
 */

export interface ValidationResult {
  isValid: boolean;
  errors: string[];
}

/**
 * Validates email format and length constraints
 * Matches backend: @Email + @Size(max = 255)
 */
export const validateEmail = (email: string, required: boolean = false): string | null => {
  if (!email.trim()) {
    return required ? "Email is required" : null;
  }
  
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  if (!emailRegex.test(email)) {
    return "Invalid email format";
  }
  
  if (email.length > 255) {
    return "Email must not exceed 255 characters";
  }
  
  return null;
};

/**
 * Validates phone number format (10-15 digits)
 * Matches backend: @Pattern(regexp = "^[0-9]{10,15}$")
 */
export const validatePhone = (phone: string, required: boolean = false): string | null => {
  if (!phone.trim()) {
    return required ? "Phone number is required" : null;
  }
  
  const phoneRegex = /^[0-9]{10,15}$/;
  if (!phoneRegex.test(phone)) {
    return "Phone number must be 10 to 15 digits";
  }
  
  return null;
};

/**
 * Validates string length constraints
 * Matches backend: @Size(max = X)
 */
export const validateLength = (
  value: string, 
  maxLength: number, 
  fieldName: string, 
  required: boolean = false
): string | null => {
  if (!value.trim()) {
    return required ? `${fieldName} is required` : null;
  }
  
  if (value.length > maxLength) {
    return `${fieldName} must not exceed ${maxLength} characters`;
  }
  
  return null;
};

/**
 * Validates full name
 * Matches backend: @Size(max = 255)
 */
export const validateFullName = (fullName: string, required: boolean = false): string | null => {
  return validateLength(fullName, 255, "Full name", required);
};

/**
 * Validates company name
 * Matches backend: @Size(max = 255)
 */
export const validateCompanyName = (companyName: string, required: boolean = false): string | null => {
  return validateLength(companyName, 255, "Company name", required);
};

/**
 * Validates representative name
 * Matches backend: @Size(max = 255)
 */
export const validateRepresentativeName = (representativeName: string, required: boolean = false): string | null => {
  return validateLength(representativeName, 255, "Representative name", required);
};

/**
 * Validates address
 * Matches backend: @Size(max = 500)
 */
export const validateAddress = (address: string, required: boolean = false): string | null => {
  return validateLength(address, 500, "Address", required);
};

/**
 * Validates all profile fields at once
 * Returns an object with field names as keys and error messages as values
 */
export const validateProfileForm = (formData: {
  fullName?: string;
  email?: string;
  companyName?: string;
  representativeName?: string;
  customerEmail?: string;
  phone?: string;
  address?: string;
}): Record<string, string> => {
  const errors: Record<string, string> = {};

  // Validate full name
  const fullNameError = validateFullName(formData.fullName || "");
  if (fullNameError) errors.fullName = fullNameError;

  // Validate email
  const emailError = validateEmail(formData.email || "");
  if (emailError) errors.email = emailError;

  // Validate company name
  const companyNameError = validateCompanyName(formData.companyName || "");
  if (companyNameError) errors.companyName = companyNameError;

  // Validate representative name
  const representativeNameError = validateRepresentativeName(formData.representativeName || "");
  if (representativeNameError) errors.representativeName = representativeNameError;

  // Validate customer email
  const customerEmailError = validateEmail(formData.customerEmail || "");
  if (customerEmailError) errors.customerEmail = customerEmailError;

  // Validate phone
  const phoneError = validatePhone(formData.phone || "");
  if (phoneError) errors.phone = phoneError;

  // Validate address
  const addressError = validateAddress(formData.address || "");
  if (addressError) errors.address = addressError;

  return errors;
};

/**
 * Check if form has any validation errors
 */
export const hasValidationErrors = (errors: Record<string, string>): boolean => {
  return Object.keys(errors).length > 0;
};

/**
 * Advanced email validation for disposable email detection
 * (Optional - can be used for enhanced security)
 */
export const validateEmailAdvanced = (email: string): ValidationResult => {
  const errors: string[] = [];
  
  // Basic email validation
  const basicError = validateEmail(email, true);
  if (basicError) {
    errors.push(basicError);
    return { isValid: false, errors };
  }
  
  // Check for disposable email domains (common ones)
  const disposableDomains = [
    '10minutemail.com', 'guerrillamail.com', 'mailinator.com',
    'yopmail.com', 'tempmail.org', 'throwaway.email'
  ];
  
  const domain = email.split('@')[1]?.toLowerCase();
  if (domain && disposableDomains.includes(domain)) {
    errors.push('Disposable email addresses are not allowed');
  }
  
  return { isValid: errors.length === 0, errors };
};
