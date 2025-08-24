import { useEffect, useState } from "react";
import { useDispatch, useSelector } from "react-redux";
import { fetchEmployeeById } from "./EmployeeDetail.thunk";
import type { AppDispatch } from "@/store/store";
import { selectEmployeeDetail, selectLoading } from "./EmployeeDetail.slice";
import { employeeProfileSections } from "@/data/employee.data";
import type { IEmployeeProfileSections } from "@/types/employee.type";
import { NavLink, Outlet, useNavigate, useParams } from "react-router";
import Loading from "@/common/Loading";
import { IoMdArrowRoundBack } from "react-icons/io";
import { MdDelete } from "react-icons/md";
import { VscKey } from "react-icons/vsc";
import { FaLock, FaUnlock } from "react-icons/fa";
import PackageInfoBanner from "@/components/customer/PackageInfoBanner";
import { usePackageInfo } from "@/hooks/usePackageInfo";
import DeleteConfirmationModal from "@/components/customer/DeleteConfirmationModal";
import ConfirmationModal from "@/components/common/ConfirmationModal";
import {
  handleDeleteRegisteredPersonService,
  handleResetGuardPassword,
  handleCheckSecurityGuardHasAccount,
  handleCreateGuardAccount,
  handleChangeStatusRegisterPerson,
} from "@/service/customer/employee.service";
import { toast } from "react-toastify";

const EmployeeDetail = () => {
  const param = useParams();
  const { customerPackageId, id: personId } = param;
  const dispatch = useDispatch<AppDispatch>();
  const employeeDetail = useSelector(selectEmployeeDetail);
  const isLoading = useSelector(selectLoading);
  const navigate = useNavigate();

  // State for delete modal
  const [isDeleteModalOpen, setIsDeleteModalOpen] = useState(false);
  const [isDeleting, setIsDeleting] = useState(false);

  // State for reset password
  const [isResetModalOpen, setIsResetModalOpen] = useState(false);
  const [isResettingPassword, setIsResettingPassword] = useState(false);

  // State for guard account management
  const [hasAccount, setHasAccount] = useState<boolean | null>(null);
  const [isCheckingAccount, setIsCheckingAccount] = useState(false);
  const [isCreateModalOpen, setIsCreateModalOpen] = useState(false);
  const [isCreatingAccount, setIsCreatingAccount] = useState(false);
  const [createAccountEmail, setCreateAccountEmail] = useState("");

  // Sử dụng hook để lấy thông tin package
  usePackageInfo();

  // Function to check if security guard has account
  const checkGuardHasAccount = async () => {
    if (employeeDetail.role !== "SECURITY_GUARD" || !personId) return;

    setIsCheckingAccount(true);
    try {
      const result = await handleCheckSecurityGuardHasAccount(+personId);
      result.match({
        ok: (data) => {
          if (data.success && typeof data.data === "boolean") {
            setHasAccount(data.data);
          }
        },
        err: (error) => {
          console.error("Failed to check guard account:", error);
          toast.error("Failed to check guard account status");
        },
      });
    } catch (error) {
      console.error("Error checking guard account:", error);
    } finally {
      setIsCheckingAccount(false);
    }
  };

  useEffect(() => {
    dispatch(fetchEmployeeById(+personId!));
  }, [dispatch, personId]);

  useEffect(() => {
    if (employeeDetail.role === "SECURITY_GUARD") {
      checkGuardHasAccount();
    }
  }, [employeeDetail.role, personId]);

  const handleDeleteClick = () => {
    setIsDeleteModalOpen(true);
  };

  const handleDeleteConfirm = async () => {
    if (!personId) return;

    setIsDeleting(true);
    try {
      const result = await handleDeleteRegisteredPersonService(+personId);

      if (result.isOk()) {
        toast.success("Registered person deleted successfully");
        navigate(`/customer/employees/${customerPackageId}`);
      } else {
        const errors = result.unwrapErr();
        toast.error(
          errors.general?.[0] || "Failed to delete registered person"
        );
      }
    } catch {
      toast.error("An unexpected error occurred");
    } finally {
      setIsDeleting(false);
      setIsDeleteModalOpen(false);
    }
  };

  const handleDeleteCancel = () => {
    setIsDeleteModalOpen(false);
  };

  const handleResetPasswordClick = async () => {
    setIsResetModalOpen(true);
  };

  const handleCreateAccountClick = () => {
    setIsCreateModalOpen(true);
  };

  const handleCreateAccountConfirm = async () => {
    if (!personId || !createAccountEmail.trim()) return;

    setIsCreatingAccount(true);
    try {
      const result = await handleCreateGuardAccount(
        +personId,
        createAccountEmail,
        +customerPackageId!
      );

      if (result.isOk()) {
        toast.success(
          "Guard account created successfully. Login credentials have been sent to their email."
        );
        setHasAccount(true); // Update the state to show Reset Account button
        setCreateAccountEmail(""); // Clear the email input
      } else {
        const errors = result.unwrapErr();
        toast.error(errors.general?.[0] || "Failed to create guard account");
      }
    } catch {
      toast.error("An unexpected error occurred");
    } finally {
      setIsCreatingAccount(false);
      setIsCreateModalOpen(false);
    }
  };

  const handleCreateAccountCancel = () => {
    setIsCreateModalOpen(false);
    setCreateAccountEmail("");
  };

  const handleResetPasswordConfirm = async () => {
    if (!personId) return;

    setIsResettingPassword(true);
    try {
      const result = await handleResetGuardPassword(+personId);

      if (result.isOk()) {
        toast.success(
          "Guard password reset successfully. New password has been sent to their email."
        );
      } else {
        const errors = result.unwrapErr();
        toast.error(errors.general?.[0] || "Failed to reset guard password");
      }
    } catch {
      toast.error("An unexpected error occurred");
    } finally {
      setIsResettingPassword(false);
      setIsResetModalOpen(false);
    }
  };

  const handleResetPasswordCancel = () => {
    setIsResetModalOpen(false);
  };

  const handleLockAccount = async () => {
    if (!personId) return;

    try {
      const result = await handleChangeStatusRegisterPerson(
        +personId,
        employeeDetail.isActive // Pass current status to toggle it
      );

      if (result.isOk()) {
        toast.success(
          `Account ${
            employeeDetail.isActive ? "locked" : "unlocked"
          } successfully.`
        );
        dispatch(fetchEmployeeById(+personId!)); // Refresh employee data
      } else {
        const errors = result.unwrapErr();
        toast.error(errors.generic[0] || "Failed to change account status");
      }
    } catch {
      toast.error("An unexpected error occurred");
    }
  };

  return (
    <div className="flex-1 overflow-auto ml-5 max-[1600px]:p-3 font-[roboto] min-[1600px]:px-28">
      {isLoading && <Loading></Loading>}
      <div className="container">
        <button
          onClick={() => navigate(-1)}
          className="hover:cursor-pointer mt-3 flex items-center gap-2 text-sm font-medium text-gray-600 hover:text-indigo-600 transition mb-6 group"
        >
          <IoMdArrowRoundBack className="w-5 h-5 transition-transform group-hover:-translate-x-1" />
          <span>Back</span>
        </button>
        <PackageInfoBanner />
        <div className="bg-white rounded-xl shadow p-4 md:p-6">
          <div className="flex flex-col md:flex-row items-center justify-between gap-4">
            <div className="flex items-center gap-5 ml-5">
              {employeeDetail.faceImageUrl &&
              employeeDetail.faceImageUrl.trim() !== "" ? (
                <img
                  src={employeeDetail.faceImageUrl}
                  alt="Avatar"
                  className="w-24 h-24 rounded-full object-cover ring-4 ring-indigo-300"
                />
              ) : (
                <div className="w-24 h-24 rounded-full bg-gray-300 flex items-center justify-center ring-4 ring-indigo-300">
                  <span className="text-gray-600 text-2xl font-bold">
                    {employeeDetail.fullName
                      ? employeeDetail.fullName.charAt(0).toUpperCase()
                      : "?"}
                  </span>
                </div>
              )}
              <div>
                <h2 className="text-2xl font-bold text-gray-800">
                  {employeeDetail.fullName}
                </h2>
                <span className="text-green-600 text-sm font-medium">
                  {employeeDetail.role}
                </span>
              </div>
            </div>
            <div className="flex items-center gap-3">
              {employeeDetail.role === "SECURITY_GUARD" &&
                employeeDetail.isActive && (
                  <>
                    {isCheckingAccount ? (
                      <button
                        disabled
                        className="bg-gray-400 cursor-not-allowed text-white px-5 py-2 rounded-lg shadow text-sm flex items-center gap-2"
                      >
                        <VscKey className="w-4 h-4" />
                        Checking...
                      </button>
                    ) : hasAccount === false ? (
                      <button
                        onClick={handleCreateAccountClick}
                        disabled={isCreatingAccount}
                        className="bg-green-600 hover:bg-green-700 disabled:bg-green-400 disabled:cursor-not-allowed text-white px-5 py-2 rounded-lg shadow text-sm hover:cursor-pointer flex items-center gap-2 transition"
                      >
                        <VscKey className="w-4 h-4" />
                        {isCreatingAccount ? "Creating..." : "Create Account"}
                      </button>
                    ) : hasAccount === true ? (
                      <button
                        onClick={handleResetPasswordClick}
                        disabled={isResettingPassword}
                        className="bg-blue-600 hover:bg-blue-700 disabled:bg-blue-400 disabled:cursor-not-allowed text-white px-5 py-2 rounded-lg shadow text-sm hover:cursor-pointer flex items-center gap-2 transition"
                      >
                        <VscKey className="w-4 h-4" />
                        {isResettingPassword ? "Resetting..." : "Reset Account"}
                      </button>
                    ) : null}
                  </>
                )}
              <button
                onClick={handleLockAccount}
                className="bg-gray-600 hover:bg-gray-700 text-white px-5 py-2 rounded-lg shadow text-sm hover:cursor-pointer flex items-center gap-2 transition"
              >
                {employeeDetail.isActive ? (
                  <FaLock className="w-4 h-4" />
                ) : (
                  <FaUnlock className="w-4 h-4" />
                )}
                {employeeDetail.isActive ? "Lock Account" : "Unlock Account"}
              </button>
              <button
                onClick={handleDeleteClick}
                className="bg-red-600 hover:bg-red-700 text-white px-5 py-2 rounded-lg shadow text-sm hover:cursor-pointer flex items-center gap-2 transition"
              >
                <MdDelete className="w-4 h-4" />
                Delete
              </button>
            </div>
          </div>

          <div className="mt-4 border-b border-gray-200">
            <div className="flex gap-6 text-sm text-gray-600">
              {employeeProfileSections(
                customerPackageId!,
                +personId!,
                employeeDetail.role
              ).map((section: IEmployeeProfileSections, idx: number) => (
                <NavLink
                  key={idx}
                  className={({ isActive }) =>
                    `font-medium pb-2 ${
                      isActive
                        ? "border-b-2 border-orange-500 text-orange-500 "
                        : ""
                    }`
                  }
                  to={section.url}
                  end
                >
                  {section.name}
                </NavLink>
              ))}
            </div>
          </div>

          <Outlet />
        </div>

        <DeleteConfirmationModal
          isOpen={isDeleteModalOpen}
          onClose={handleDeleteCancel}
          onConfirm={handleDeleteConfirm}
          personName={employeeDetail.fullName || "this person"}
          isLoading={isDeleting}
        />

        <ConfirmationModal
          isOpen={isResetModalOpen}
          onClose={handleResetPasswordCancel}
          onConfirm={handleResetPasswordConfirm}
          title="Reset Guard Password"
          message={`Are you sure you want to reset the password for ${employeeDetail.fullName}? A new password will be sent to their email address.`}
          confirmText="Reset Password"
          type="info"
        />

        {/* Create Account Modal */}
        {isCreateModalOpen && (
          <div className="fixed inset-0 backdrop-blur-sm flex items-center justify-center z-50 outline-none">
            {/* Backdrop */}
            <div
              className="absolute inset-0"
              onClick={handleCreateAccountCancel}
            />

            {/* Modal */}
            <div className="relative bg-white rounded-xl shadow-2xl border border-gray-200 max-w-md w-full mx-4 transform transition-all">
              {/* Header */}
              <div className="px-6 py-4 border-b border-blue-200">
                <div className="flex items-center gap-3">
                  <div className="p-2 rounded-full bg-gray-100 text-blue-500">
                    <VscKey className="w-6 h-6" />
                  </div>
                  <h3 className="text-lg font-semibold text-gray-900">
                    Create Guard Account
                  </h3>
                </div>
              </div>

              {/* Content */}
              <div className="px-6 py-4 space-y-4">
                <p className="text-gray-600 leading-relaxed">
                  Create a new guard account for {employeeDetail.fullName}?
                  Login credentials will be sent to their email address.
                </p>
                <div>
                  <label
                    htmlFor="guardEmail"
                    className="block text-sm font-medium text-gray-700 mb-2"
                  >
                    Email Address *
                  </label>
                  <input
                    id="guardEmail"
                    type="email"
                    value={createAccountEmail}
                    onChange={(e) => setCreateAccountEmail(e.target.value)}
                    placeholder="Enter guard's email address"
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                    required
                  />
                </div>
              </div>

              {/* Actions */}
              <div className="px-6 py-4 bg-gray-50 rounded-b-xl flex gap-3 justify-end">
                <button
                  onClick={handleCreateAccountCancel}
                  className="px-4 py-2 text-gray-700 bg-white border border-gray-300 rounded-lg hover:bg-gray-50 transition-colors duration-200 font-medium"
                >
                  Cancel
                </button>
                <button
                  onClick={handleCreateAccountConfirm}
                  disabled={!createAccountEmail.trim() || isCreatingAccount}
                  className="px-4 py-2 rounded-lg transition-colors duration-200 font-medium bg-blue-600 hover:bg-blue-700 text-white disabled:bg-gray-400 disabled:cursor-not-allowed"
                >
                  {isCreatingAccount ? "Creating..." : "Create Account"}
                </button>
              </div>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

export default EmployeeDetail;
