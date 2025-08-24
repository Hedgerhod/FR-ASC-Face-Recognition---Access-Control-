import React, { useEffect, useState } from "react";

interface PackageOption {
  durationMonths: number;
  fee: number;
}

interface CreatePackageForm {
  packageName: string;
  maxUsers: number;
  maxFacesScansPerMonth: number;
  options: PackageOption[];
}

interface CreateEditPackageModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSubmit: (data: {
    packageName: string;
    maxUsers: number;
    maxFacesScansPerMonth: number;
    durationMonths: number[];
    fees: number[];
  }) => void;
  loading: boolean;
  initialData?: Partial<CreatePackageForm>;
  isEdit?: boolean;
}

const CreateEditPackageModal: React.FC<CreateEditPackageModalProps> = ({
  isOpen,
  onClose,
  onSubmit,
  loading,
  initialData = {},
  isEdit = false,
}) => {
  const [form, setForm] = useState<CreatePackageForm>({
    packageName: initialData.packageName || "",
    maxUsers: initialData.maxUsers || 100,
    maxFacesScansPerMonth: initialData.maxFacesScansPerMonth || 100,
    options: initialData.options || [{ durationMonths: 1, fee: 100000 }],
  });

  useEffect(() => {
    setForm({
      packageName: initialData.packageName || "",
      maxUsers: initialData.maxUsers || 100,
      maxFacesScansPerMonth: initialData.maxFacesScansPerMonth || 100,
      options: initialData.options || [{ durationMonths: 1, fee: 100000 }],
    });
  }, [initialData, isOpen]);

  if (!isOpen) return null;

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setForm((prev) => ({
      ...prev,
      [name]: name === "maxUsers" || name === "maxFacesScansPerMonth" ? parseInt(value) || 0 : value,
    }));
  };

  const handleOptionChange = (
    index: number,
    field: "durationMonths" | "fee",
    value: string
  ) => {
    const newOptions = [...form.options];
    newOptions[index] = {
      ...newOptions[index],
      [field]:
        field === "durationMonths"
          ? parseInt(value) || 0
          : parseInt(value) || 0,
    };
    setForm((prev) => ({ ...prev, options: newOptions }));
  };

  const addOption = () => {
    setForm((prev) => ({
      ...prev,
      options: [...prev.options, { durationMonths: 1, fee: 100000 }],
    }));
  };

  const removeOption = (index: number) => {
    if (form.options.length > 1) {
      setForm((prev) => ({
        ...prev,
        options: prev.options.filter((_, i) => i !== index),
      }));
    }
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (form.packageName && form.maxUsers && form.maxFacesScansPerMonth && form.options.length > 0) {
      const durationMonths = form.options.map((opt) => opt.durationMonths);
      const fees = form.options.map((opt) => opt.fee);
      onSubmit({
        packageName: form.packageName,
        maxUsers: form.maxUsers,
        maxFacesScansPerMonth: form.maxFacesScansPerMonth,
        durationMonths,
        fees,
      });
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center backdrop-blur-sm">
      <div className="bg-white rounded-xl shadow-2xl p-8 w-full max-w-2xl relative mx-4 max-h-[90vh] overflow-y-auto">
        <button
          className="absolute top-4 right-4 text-gray-400 hover:text-gray-600 text-2xl font-bold"
          onClick={onClose}
          disabled={loading}
        >
          &times;
        </button>
        <h2 className="text-2xl font-bold mb-6 text-gray-800">
          {isEdit ? "Edit Package" : "Create New Package"}
        </h2>
        <form onSubmit={handleSubmit} className="space-y-6">
          <div>
            <label className="block text-gray-700 font-medium mb-2">
              Package Name
            </label>
            <input
              type="text"
              name="packageName"
              value={form.packageName}
              onChange={handleChange}
              placeholder="Enter package name..."
              className="w-full border border-gray-300 rounded-lg px-4 py-3 focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-colors"
              required
            />
          </div>
          <div>
            <label className="block text-gray-700 font-medium mb-2">
              Max Users
            </label>
            <input
              type="number"
              name="maxUsers"
              value={form.maxUsers}
              onChange={handleChange}
              placeholder="Enter max users..."
              className="w-full border border-gray-300 rounded-lg px-4 py-3 focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-colors"
              required
              min="1"
            />
          </div>
          <div>
            <label className="block text-gray-700 font-medium mb-2">
              Max Face Scans/Month
            </label>
            <input
                type="number"
                name="maxFacesScansPerMonth"
                value={form.maxFacesScansPerMonth}
                onChange={handleChange}
                placeholder="Enter max face scans per month..."
                className="w-full border border-gray-300 rounded-lg px-4 py-3 focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-colors"
                required
                min="1"
            />
          </div>

          <div>
            <div className="flex items-center justify-between mb-4">
              <label className="block text-gray-700 font-medium">
                Package Options
              </label>
              <button
                type="button"
                onClick={addOption}
                className="px-4 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 transition-colors text-sm font-medium"
              >
                + Add Option
              </button>
            </div>

            <div className="space-y-3">
              {form.options.map((option, index) => (
                <div
                  key={index}
                  className="flex items-center gap-3 p-4 bg-gray-50 rounded-lg border border-gray-200"
                >
                  <div className="flex-1">
                    <label className="block text-gray-600 text-sm mb-1">
                      Duration (months)
                    </label>
                    <input
                      type="number"
                      value={option.durationMonths}
                      onChange={(e) =>
                        handleOptionChange(
                          index,
                          "durationMonths",
                          e.target.value
                        )
                      }
                      className="w-full border border-gray-300 rounded px-3 py-2 focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                      min="1"
                      required
                    />
                  </div>
                  <div className="flex-1">
                    <label className="block text-gray-600 text-sm mb-1">
                      Fee (VND)
                    </label>
                    <input
                      type="number"
                      value={option.fee}
                      onChange={(e) =>
                        handleOptionChange(index, "fee", e.target.value)
                      }
                      className="w-full border border-gray-300 rounded px-3 py-2 focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                      min="0"
                      required
                    />
                  </div>
                  <button
                    type="button"
                    onClick={() => removeOption(index)}
                    disabled={form.options.length === 1}
                    className="px-3 py-2 bg-red-600 text-white rounded hover:bg-red-700 transition-colors text-sm font-medium disabled:opacity-50 disabled:cursor-not-allowed"
                  >
                    Remove
                  </button>
                </div>
              ))}
            </div>
          </div>

          <div className="flex justify-end gap-3 pt-4">
            <button
              type="button"
              className="px-6 py-3 bg-gray-100 text-gray-700 rounded-lg hover:bg-gray-200 transition-colors font-medium"
              onClick={onClose}
              disabled={loading}
            >
              Cancel
            </button>
            <button
              type="submit"
              className="px-6 py-3 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors font-medium disabled:opacity-50"
              disabled={
                loading ||
                !form.packageName ||
                !form.maxUsers ||
                !form.maxFacesScansPerMonth ||
                form.options.length === 0
              }
            >
              {loading ? (
                <span className="flex items-center">
                  <svg
                    className="animate-spin -ml-1 mr-3 h-5 w-5 text-white"
                    xmlns="http://www.w3.org/2000/svg"
                    fill="none"
                    viewBox="0 0 24 24"
                  >
                    <circle
                      className="opacity-25"
                      cx="12"
                      cy="12"
                      r="10"
                      stroke="currentColor"
                      strokeWidth="4"
                    ></circle>
                    <path
                      className="opacity-75"
                      fill="currentColor"
                      d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"
                    ></path>
                  </svg>
                  Creating...
                </span>
              ) : isEdit ? (
                "Save Changes"
              ) : (
                "Create Package"
              )}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default CreateEditPackageModal;
