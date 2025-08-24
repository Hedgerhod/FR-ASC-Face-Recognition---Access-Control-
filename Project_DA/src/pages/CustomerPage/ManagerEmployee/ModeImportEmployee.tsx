import type { AppDispatch } from "@/store/store";
import { useDispatch, useSelector } from "react-redux";
import {
  handleDownloadTemplateEmployeeThunk,
  handleImportListEmployeeThunk,
} from "./EmployeeManagement.thunk";
import { FaDownload, FaFileArchive, FaTimes, FaUpload } from "react-icons/fa";
import { selectLoading } from "./EmployeeManagement.slice";
import Loading from "@/common/Loading";
import { useState, type ChangeEvent } from "react";
import { toast } from "react-toastify";

export interface IModelImportEmployeeProps {
  isOpen: boolean;
  customerPackageId: string;
  onClose: () => void;
  onImportSuccess?: (jobId: string) => void;
}
const ModeImportEmployee = ({
  isOpen,
  customerPackageId,
  onClose,
  onImportSuccess,
}: IModelImportEmployeeProps) => {
  const dispatch = useDispatch<AppDispatch>();
  const isLoading = useSelector(selectLoading);
  const [fileNameEmployee, setFileNameEmployee] = useState<string>("");
  const [fileEmployee, setFileEmployee] = useState<File>();
  const handleDownload = () => {
    dispatch(handleDownloadTemplateEmployeeThunk(customerPackageId));
  };
  const handleChangeFileZip = (e: ChangeEvent<HTMLInputElement>) => {
    const fileName = e.target.files?.[0].name;
    if (fileName) {
      setFileNameEmployee(fileName);
    }
    setFileEmployee(e.target.files?.[0]);
  };
  const handleCancelImport = () => {
    setFileNameEmployee("");
    setFileEmployee(undefined);
    onClose();
  };
  const handleUploadZip = async () => {
    const resultAction = await dispatch(
      handleImportListEmployeeThunk({
        customerPackageId,
        file: fileEmployee!,
      })
    );
    if (handleImportListEmployeeThunk.fulfilled.match(resultAction)) {
      console.log("Import resultAction.payload:", resultAction.payload);
      resultAction.payload.match({
        ok: async (data) => {
          console.log("Import OK:", data);
          // data.data là jobId
          if (onImportSuccess && typeof data.data === "string") {
            onImportSuccess(data.data);
            handleCancelImport();
            // Không hiển thị toast nếu có tiến trình import
          } else {
            handleCancelImport();
            toast.success(data.message);
          }
        },
        err: async (error) => {
          console.error("Import ERR:", error);
          toast.error(error.serverMessage ?? "Some Error");
        },
      });
    }
  };
  if (!isOpen) return null;
  return (
    <div className="fixed inset-0 z-50 bg-black/40 flex justify-center items-center px-4 font-[roboto]">
      {isLoading && <Loading></Loading>}
      <div className="bg-white rounded-2xl shadow-2xl w-full max-w-2xl overflow-hidden ">
        <div className="flex justify-between items-center px-6 py-4 border-b">
          <h2 className="text-xl font-semibold text-gray-800 flex items-center gap-2">
            <FaUpload className="text-indigo-600" />
            Import Employees
          </h2>
          <button
            className=" text-gray-400 hover:text-gray-700 hover:cursor-pointer"
            onClick={handleCancelImport}
            title="Close"
            aria-label="Close modal"
          >
            <FaTimes className="text-lg" />
          </button>
        </div>

        <div className="px-6 py-8 space-y-6 text-gray-700">
          <div className="flex flex-col items-center">
            <div className="bg-indigo-100 p-4 rounded-full">
              <FaFileArchive className="w-12 h-12 text-indigo-500" />
            </div>
            <p className="mt-3 font-medium text-gray-800">Upload ZIP File</p>
            <p className="text-sm text-gray-500">
              File must be in .zip format (Excel + images)
            </p>
          </div>

          <div className="text-center">
            <button
              className="hover:cursor-pointer inline-flex items-center gap-2 px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 transition"
              onClick={handleDownload}
            >
              <FaDownload />
              Download Template
            </button>
          </div>

          <div>
            <label className="block w-full border-2 border-dashed border-gray-300 rounded-xl p-6 text-center hover:border-indigo-500 cursor-pointer transition">
              <input
                type="file"
                accept=".zip"
                className="hidden"
                onChange={handleChangeFileZip}
              />
              <p className="text-sm text-gray-500">
                Click to select or drag a <b>.zip</b> file here
              </p>
              {fileEmployee && (
                <p className="mt-2 text-sm font-medium text-indigo-600">
                  Selected file: " {fileNameEmployee} "
                </p>
              )}
            </label>
          </div>
        </div>

        <div className="flex justify-end gap-3 px-6 py-4 border-t bg-gray-50">
          <button
            type="button"
            className="hover:cursor-pointer px-4 py-2 rounded-lg border border-gray-300 text-sm text-gray-700 hover:bg-gray-100"
            onClick={handleCancelImport}
          >
            Cancel
          </button>
          <button
            disabled={!fileEmployee}
            className="hover:cursor-pointer px-5 py-2 rounded-lg bg-indigo-600 text-white text-sm font-medium transition hover:bg-indigo-700 disabled:bg-gray-300 disabled:cursor-not-allowed"
            onClick={handleUploadZip}
          >
            Upload ZIP
          </button>
        </div>
      </div>
    </div>
  );
};

export default ModeImportEmployee;
