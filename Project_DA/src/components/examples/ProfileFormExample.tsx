import { useProfileValidation } from '@/hooks/useProfileValidation';
import React, { useState } from 'react';
import { toast } from 'react-toastify';

/**
 * Example component demonstrating how to use the profile validation system
 * This can be used as a reference for implementing validation in other forms
 */
const ProfileFormExample: React.FC = () => {
  const [formData, setFormData] = useState({
    fullName: '',
    email: '',
    companyName: '',
    representativeName: '',
    customerEmail: '',
    phone: '',
    address: '',
  });

  const { errors, validateForm, clearFieldError, clearErrors } = useProfileValidation({ formData });

  const handleInputChange = (field: string, value: string) => {
    setFormData((prev) => ({
      ...prev,
      [field]: value,
    }));

    // Clear error for this field when user starts typing
    if (errors[field]) {
      clearFieldError(field);
    }
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    
    // Validate form before submission
    if (!validateForm()) {
      toast.error('Please fix the validation errors before submitting');
      return;
    }

    // If validation passes, proceed with submission
    console.log('Form data:', formData);
    toast.success('Form submitted successfully!');
    
    // Clear form and errors after successful submission
    setFormData({
      fullName: '',
      email: '',
      companyName: '',
      representativeName: '',
      customerEmail: '',
      phone: '',
      address: '',
    });
    clearErrors();
  };

  const renderInput = (
    field: keyof typeof formData,
    label: string,
    type: string = 'text',
    placeholder?: string
  ) => (
    <div className="mb-4">
      <label htmlFor={field} className="block text-sm font-medium text-gray-700 mb-1">
        {label}
      </label>
      <input
        type={type}
        id={field}
        value={formData[field]}
        onChange={(e) => handleInputChange(field, e.target.value)}
        className={`w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 ${
          errors[field] ? 'border-red-500 focus:ring-red-500' : 'border-gray-300'
        }`}
        placeholder={placeholder}
      />
      {errors[field] && (
        <div className="flex items-center gap-1 mt-1">
          <span className="text-red-500 text-sm">⚠</span>
          <span className="text-red-500 text-sm">{errors[field]}</span>
        </div>
      )}
    </div>
  );

  return (
    <div className="max-w-md mx-auto bg-white p-6 rounded-lg shadow-md">
      <h2 className="text-2xl font-bold mb-6 text-gray-800">Profile Form Example</h2>
      
      <form onSubmit={handleSubmit}>
        {renderInput('fullName', 'Full Name', 'text', 'Enter your full name')}
        {renderInput('email', 'Email', 'email', 'Enter your email')}
        {renderInput('companyName', 'Company Name', 'text', 'Enter company name')}
        {renderInput('representativeName', 'Representative Name', 'text', 'Enter representative name')}
        {renderInput('customerEmail', 'Customer Email', 'email', 'Enter customer email')}
        {renderInput('phone', 'Phone Number', 'tel', 'Enter phone number (10-15 digits)')}
        {renderInput('address', 'Address', 'text', 'Enter your address')}

        <div className="flex gap-3">
          <button
            type="submit"
            className="flex-1 bg-blue-600 hover:bg-blue-700 text-white py-2 px-4 rounded-md transition-colors font-medium"
          >
            Submit Form
          </button>
          
          <button
            type="button"
            onClick={() => {
              setFormData({
                fullName: '',
                email: '',
                companyName: '',
                representativeName: '',
                customerEmail: '',
                phone: '',
                address: '',
              });
              clearErrors();
            }}
            className="px-4 py-2 border border-gray-300 text-gray-700 rounded-md hover:bg-gray-50 transition-colors"
          >
            Clear
          </button>
        </div>
      </form>

      {/* Display validation summary */}
      {Object.keys(errors).length > 0 && (
        <div className="mt-4 p-3 bg-red-50 border border-red-200 rounded-md">
          <h4 className="text-red-800 font-medium mb-2">Validation Errors:</h4>
          <ul className="text-red-700 text-sm">
            {Object.entries(errors).map(([field, error]) => (
              <li key={field} className="mb-1">
                <strong>{field}:</strong> {error}
              </li>
            ))}
          </ul>
        </div>
      )}
    </div>
  );
};

export default ProfileFormExample;
