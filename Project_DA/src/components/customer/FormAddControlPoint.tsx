import InputField from "@/common/InputField";
import Loading from "@/common/Loading";
import {
  InitDataAddNewControlPoint,
  formFieldsAddControlPoint,
} from "@/data/employee.data";
import { selectIsLoading } from "@/pages/CustomerPage/ControlPoint/ControlPoint.slice";
import {
  createControlPointThunk,
  fetchAllControlPointByCustomerPackageThunk,
} from "@/pages/CustomerPage/ControlPoint/ControlPoint.thunk";
import type { AppDispatch } from "@/store/store";
import type { IErrors } from "@/types/common.type";
import type { IFormNewControlPoint } from "@/types/controlPoint.type";
import { useState, type ChangeEvent } from "react";
import { MdAddLocationAlt } from "react-icons/md";
import { useDispatch, useSelector } from "react-redux";
import { toast } from "react-toastify";
import * as yup from "yup";

export interface IFormAddControlPointProps {
  onCancel: () => void;
  packageCustomerId: string;
}

const FormAddControlPoint = ({
  onCancel,
  packageCustomerId,
}: IFormAddControlPointProps) => {
  const isLoading = useSelector(selectIsLoading);
  const [formNewControlPoint, setFormNewControlPoint] =
    useState<IFormNewControlPoint>(InitDataAddNewControlPoint);
  const [errors, setErrors] = useState<IErrors>({});
  const dispatch = useDispatch<AppDispatch>();

  const validateSchema = yup.object({
    name: yup.string().required("Control Point cannot be blank!"),
    location: yup.string().required("Location cannot be blank!"),
    description: yup.string().required("Description cannot be blank!"),
    customerPackageID: yup
      .number()
      .required("You need to choose your package!"),
  });
  const handleChangeFormData = async (e: ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;

    setFormNewControlPoint((prev) => ({
      ...prev,
      [name]: value,
    }));
    setErrors((prev) => ({
      ...prev,
      [name]: "",
    }));
  };

  const handleAddNewControlPPoint = async (
    e: React.MouseEvent<HTMLButtonElement>
  ) => {
    e.preventDefault();
    setErrors({});
    try {
      await validateSchema.validate(formNewControlPoint, {
        abortEarly: false,
      });
      const resultAction = await dispatch(
        createControlPointThunk({
          ...formNewControlPoint,
          customerPackageID: Number(packageCustomerId),
        })
      );
      if (createControlPointThunk.fulfilled.match(resultAction)) {
        resultAction.payload.match({
          ok: async (data) => {
            toast.success(data.message);
            dispatch(
              fetchAllControlPointByCustomerPackageThunk(+packageCustomerId!)
            );
          },
          err: async (err) => {
            toast.error(err.generic?.[0] ?? "Some Error");
          },
        });
      }
      handleCancelAddNewControlPoint();
    } catch (error: unknown) {
      const listErrors: Record<string, string> = {};
      if (error instanceof yup.ValidationError) {
        error.inner.forEach((err: yup.ValidationError) => {
          listErrors[err.path!] = err.message;
        });
        setErrors(listErrors);
      }
    }
  };
  const handleCancelAddNewControlPoint = (
    e?: React.MouseEvent<HTMLButtonElement>
  ) => {
    e?.preventDefault();
    setFormNewControlPoint(InitDataAddNewControlPoint);
    onCancel();
  };
  return (
    <div className="mt-6 rounded-xl border-l-4 border-indigo-500 bg-indigo-50/40 p-6 shadow-sm transition-all">
      {isLoading && <Loading></Loading>}
      <div className="flex items-center justify-between mb-6">
        <div className="flex items-center gap-2 text-indigo-700 text-base font-semibold">
          <MdAddLocationAlt className="text-indigo-600 text-xl" />
          <span>Add New Control Point</span>
        </div>

        <div className="flex gap-1">
          <button
            className="hover:cursor-pointer px-4 py-1.5 bg-gradient-to-r from-indigo-600 to-purple-600 text-white rounded-md shadow hover:opacity-90 transition-all text-sm font-medium"
            onClick={handleAddNewControlPPoint}
          >
            Add
          </button>
          <button
            className="hover:cursor-pointer hover:bg-amber-50 px-4 py-1.5  text-black rounded-md shadow hover:opacity-90 transition-all text-sm "
            onClick={handleCancelAddNewControlPoint}
          >
            Cancel
          </button>
        </div>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 gap-5">
        {formFieldsAddControlPoint.map((field) => (
          <InputField
            key={field.id}
            id={field.id}
            label={field.label}
            icon={field.icon}
            type={field.type}
            placeholder={field.placeholder}
            error={errors[field.id]}
            onChangeInput={handleChangeFormData}
            value={String(
              formNewControlPoint[field.id as keyof IFormNewControlPoint]
            )}
          />
        ))}
      </div>
    </div>
  );
};

export default FormAddControlPoint;
