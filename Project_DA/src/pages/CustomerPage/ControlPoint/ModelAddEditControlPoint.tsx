import InputField from "@/common/InputField";
import {
  InitDataAddNewControlPoint,
  formFieldsAddControlPoint,
} from "@/data/employee.data";
import type { AppDispatch } from "@/store/store";
import { FaTimes } from "react-icons/fa";
import { useDispatch, useSelector } from "react-redux";
import Loading from "@/common/Loading";
import { selectIsLoading } from "./ControlPoint.slice";
import { useState, type ChangeEvent, useEffect } from "react";
import type { IFormNewControlPoint } from "@/types/controlPoint.type";
import type { IErrors } from "@/types/common.type";
import * as yup from "yup";
import {
  createControlPointThunk,
  fetchAllControlPointByCustomerPackageThunk,
  updateControlPointThunk,
} from "./ControlPoint.thunk";
import { toast } from "react-toastify";
import type { IBEControlPointFromAPI } from "@/types/controlPoint.type";

interface IModelAddEditEmployeeProps {
  controlPoint?: IBEControlPointFromAPI;
  isUpdateControlPoint?: boolean;
  onClose: () => void;
  idCustomerPackage: string;
}

const ModelAddEditControlPoint = ({
  onClose,
  idCustomerPackage,
  isUpdateControlPoint = false,
  controlPoint,
}: IModelAddEditEmployeeProps) => {
  const [formNewControlPoint, setFormNewControlPoint] =
    useState<IFormNewControlPoint>(InitDataAddNewControlPoint);
  const [errors, setErrors] = useState<IErrors>({});
  const dispatch = useDispatch<AppDispatch>();
  const loading = useSelector(selectIsLoading);

  // Populate form data when editing
  useEffect(() => {
    if (isUpdateControlPoint && controlPoint) {
      setFormNewControlPoint({
        name: controlPoint.name,
        location: controlPoint.location,
        description: controlPoint.description,
        customerPackageID: +idCustomerPackage,
      });
    }
  }, [isUpdateControlPoint, controlPoint, idCustomerPackage]);

  const validateSchema = yup.object({
    name: yup.string().required("Control Point cannot be blank!"),
    location: yup.string().required("Location cannot be blank!"),
    description: yup.string().required("Description cannot be blank!"),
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

  const handleAddNewControlPoint = async () => {
    setErrors({});
    try {
      await validateSchema.validate(formNewControlPoint, {
        abortEarly: false,
      });

      if (isUpdateControlPoint && controlPoint) {
        // Update existing control point
        const resultAction = await dispatch(
          updateControlPointThunk({
            id: controlPoint.id,
            data: formNewControlPoint,
          })
        );
        if (updateControlPointThunk.fulfilled.match(resultAction)) {
          resultAction.payload.match({
            ok: async (data) => {
              toast.success(data.message);
              dispatch(
                fetchAllControlPointByCustomerPackageThunk(+idCustomerPackage!)
              );
            },
            err: async (err) => {
              toast.error(err.general?.[0] ?? "Some Error");
            },
          });
        }
      } else {
        // Create new control point
        const resultAction = await dispatch(
          createControlPointThunk({
            ...formNewControlPoint,
            customerPackageID: +idCustomerPackage,
          })
        );
        if (createControlPointThunk.fulfilled.match(resultAction)) {
          resultAction.payload.match({
            ok: async (data) => {
              toast.success(data.message);
              dispatch(
                fetchAllControlPointByCustomerPackageThunk(+idCustomerPackage!)
              );
            },
            err: async (err) => {
              toast.error(err.general?.[0] ?? "Some Error");
            },
          });
        }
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
    onClose();
  };

  return (
    <div className="fixed inset-0 z-[999] bg-black/40 flex justify-center items-center px-8 font-[roboto]">
      {loading && <Loading backdropBlur={true}></Loading>}
      <div className="bg-white rounded-2xl w-full max-w-md relative shadow-2xl ring-2 ring-fuchsia-200 overflow-hidden">
        <div className="max-h-[94vh] overflow-y-auto px-6 pt-1 sm:px-8 sm:py-4">
          <button
            className="absolute top-4 right-4 text-gray-400 hover:text-gray-700 hover:cursor-pointer"
            onClick={handleCancelAddNewControlPoint}
            title="Close"
            aria-label="Close modal"
          >
            <FaTimes className="text-lg" />
          </button>

          <h2 className="text-2xl font-bold text-center text-gray-800 mb-6 max-[1600px]:mb-4">
            {isUpdateControlPoint
              ? "Edit Control Point"
              : "Add New Control Point"}
          </h2>

          <form className="space-y-6">
            <div className="grid grid-cols-1 gap-7">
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
            <div className="flex justify-end gap-3 pt-4">
              <button
                type="submit"
                onClick={(e) => {
                  e.preventDefault();
                  handleAddNewControlPoint();
                }}
                className="hover:cursor-pointer px-5 py-2 rounded-lg bg-indigo-600 text-white text-sm font-medium transition hover:bg-indigo-700 disabled:bg-gray-300 disabled:cursor-not-allowed"
              >
                {isUpdateControlPoint ? "Update" : "Add"}{" "}
              </button>
              <button
                type="button"
                className="hover:cursor-pointer px-4 py-2 rounded-lg border border-gray-300 text-sm text-gray-700 hover:bg-gray-100"
                onClick={handleCancelAddNewControlPoint}
              >
                Cancel
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
};

export default ModelAddEditControlPoint;
