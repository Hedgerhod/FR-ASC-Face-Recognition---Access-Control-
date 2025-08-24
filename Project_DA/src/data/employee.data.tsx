import type { IInputFormField } from "@/common/InputField";
import type { IOption } from "@/common/SelectField";
import type { IFormDataGrantFull } from "@/pages/CustomerPage/EmployeeDetail/Calendar/GrantFullRightsModel";
import type { IScheduleGuard } from "@/types/calendar.type";
import type {
  IAssignedZones,
  IBECreateControlPoint,
  IFormNewControlPoint,
} from "@/types/controlPoint.type";
import type {
  IEmployeeDetail,
  IEmployeeProfileSections,
  IGetRuleByPerson,
  IModelValidateDetailEmployee,
} from "@/types/employee.type";
import type {
  IDataChildrenBERegisterPackage,
  IDataConfirmDeactivateService,
  IPayment,
} from "@/types/servicePacket";
import { FaPhone, FaReadme, FaUser } from "react-icons/fa";
import { FaLocationDot } from "react-icons/fa6";
import {
  FiCalendar,
  FiCheck,
  FiClock,
  FiCreditCard,
  FiShield,
  FiUsers,
} from "react-icons/fi";
import {
  MdOutlineMap,
  MdOutlineNotListedLocation,
  MdOutlineSecurity,
  MdOutlineStickyNote2,
} from "react-icons/md";

export const defaultEmployeeDetail: IEmployeeDetail = {
  id: 0,
  fullName: "",
  identifierCode: "",
  role: "",
  faceImageUrl: "",
  faceId: "",
  faceImageHash: "",
  registerDate: new Date(),
  isActive: false,
  phone: "",
  isRegistered: true,
  createdAt: new Date(),
  updatedAt: new Date(),
  controlPoints: [],
};
export const defaultSchedulesGuard: IScheduleGuard = {
  schedules: [
    {
      id: "",
      guardId: 0,
      guardName: "",
      controlPointId: 0,
      controlPointName: "",
      dayOfWeek: "",
      startTime: "",
      endTime: "",
      effectiveFrom: "",
      effectiveTo: "",
    },
  ],
  fullAccessPermissions: [],
  guardId: 0,
  guardName: "",
  hasAnyAccess: true,
};
export const defaultAssignedZones: IAssignedZones = {
  controlPoint: {
    id: 81,
    name: "Cửa vào sảnh chính",
    location: "Sảnh chính tầng 1",
    description: "Dành cho vip",
    customerPackageID: 125,
  },
  rules: [
    {
      id: 92,
      controlPointId: 81,
      ruleType: "24/7_ACCESS",
      ruleDetails: "Default 24/7 access rule for Cửa vào sảnh chính",
      startDate: null,
      endDate: null,
      startTime: null,
      endTime: null,
      daysOfWeek: null,
      isActive: true,
      createdAt: new Date(),
      updatedAt: new Date(),
    },
  ],
};

export const employeeProfileSections = (
  customerPackageId: string,
  employeeId: number,
  role: string
): IEmployeeProfileSections[] => {
  const sections: IEmployeeProfileSections[] = [
    {
      name: "Employee Info",
      url: `/customer/employees/${customerPackageId}/detail/${employeeId}`,
    },
    {
      name: "Access Logs",
      url: `/customer/employees/${customerPackageId}/detail/${employeeId}/logs`,
    },
    {
      name: "Assigned Control Point",
      url: `/customer/employees/${customerPackageId}/detail/${employeeId}/zones`,
    },
  ];

  if (role === "SECURITY_GUARD") {
    sections.push({
      name: "Calendar",
      url: `/customer/employees/${customerPackageId}/detail/${employeeId}/calendar`,
    });
  }

  return sections;
};

export const initDataDetailEmployee: IModelValidateDetailEmployee = {
  controlPointIds: [],
  fullName: "",
  identifierCode: "",
  role: "Admin",
  faceImageFile: null,
  isActive: false,
  phone: "",
  customerPackageID: -1,
};
export const formFields: IInputFormField[] = [
  {
    id: "fullName",
    label: "Full Name",
    type: "text",
    placeholder: "Enter full name",
    icon: <FaUser className="absolute left-3 top-3 text-gray-400" />,
    classNameProps: "sm:col-span-1",
  },
  {
    id: "phone",
    label: "Phone Number",
    type: "tel",
    placeholder: "Enter phone number",
    icon: <FaPhone className="absolute left-3 top-3 text-gray-400" />,
    classNameProps: "sm:col-span-1",
  },
  {
    id: "identifierCode",
    label: "Employee Code",
    type: "text",
    placeholder: "Enter employee code",
    icon: <MdOutlineSecurity className="absolute left-3 top-3 text-gray-400" />,
    classNameProps: "col-span-full",
  },
];
export const startDate: IInputFormField = {
  id: "startDate",
  label: "Start Date",
  type: "date",
  icon: <MdOutlineSecurity className="absolute left-3 top-3 text-gray-400" />,
  classNameProps: "col-span-1",
};
export const status: IOption[] = [
  { label: "Active", value: "Active" },
  { label: "InActive", value: "InActive" },
];

export const roleOptions: IOption[] = [
  { label: "EMPLOYEE", value: "EMPLOYEE" },
  { label: "SECURITY_GUARD", value: "SECURITY_GUARD" },
];

export const zones: IOption[] = [
  { label: "Zone 1", value: "zone1" },
  { label: "Zone 2", value: "zone2" },
];

export const controlPointInputData: IInputFormField[] = [
  {
    id: "locationName",
    label: "Location Name",
    placeholder: "e.g. Main Office, Floor 3",
    classNameProps: "flex flex-col min-h-[78px]",
    icon: (
      <MdOutlineNotListedLocation className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
    ),
    type: "text",
  },
  {
    id: "area",
    label: "Area",
    placeholder: "e.g. Dining room",
    classNameProps: "flex flex-col min-h-[78px]",
    icon: (
      <FaReadme className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
    ),
    type: "text",
  },
];

export const formFieldsAddControlPoint: IInputFormField[] = [
  {
    id: "name",
    label: "Name Control Point",
    type: "text",
    placeholder: "eg. ",
    icon: <MdOutlineMap className="absolute left-3 top-3 text-gray-400" />,
    classNameProps: "sm:col-span-1",
  },
  {
    id: "location",
    label: "Location",
    type: "text",
    placeholder: "eg. ",
    icon: <FaLocationDot className="absolute left-3 top-3 text-gray-400" />,
    classNameProps: "sm:col-span-1",
  },
  {
    id: "description",
    label: "Description",
    type: "text",
    placeholder: "eg. ",
    icon: (
      <MdOutlineStickyNote2 className="absolute left-3 top-3 text-gray-400" />
    ),
    classNameProps: "col-span-1",
  },
];

export const InitDataAddNewControlPoint: IFormNewControlPoint = {
  name: "",
  location: "",
  description: "",
  customerPackageID: -1,
};

export const InitBEDataCreateNewControlPoint: IBECreateControlPoint = {
  name: "",
  location: "",
  description: "",
  customerPackageID: 0,
  id: 0,
};
export const InitDataChildrenBERegisterPackage: IDataChildrenBERegisterPackage =
  {
    id: 63,
    customerId: 10,
    customerName: "byn",
    packageId: 4,
    packageName: "Premium",
    locationName: "My Office",
    startDate: "2025-07-10",
    endDate: "2025-08-10",
    maxUsers: 100,
    area: "1st Floor",
    fee: 200000.0,
    status: "PENDING",
    createdAt: new Date(),
    updatedAt: new Date(),
    discountCodeId: null,
    discountCodeName: null,
  };
export const initDataSuccessDeactivate: IDataConfirmDeactivateService = {
  customerPackageId: 61,
  packageName: "Premium",
  status: "CANCELED",
  cancellationDate: "2025-07-17",
  refundAmount: 1412437.150144,
  refundMethod: "Bank Transfer",
  refundProcessingTime: "3-5 business days",
  cancellationReason: "User requested cancellation",
  cancellationId: "c6b4a993-4e19-4cdc-b49a-df195797ad19",
  message:
    "Package canceled successfully using Redis-optimized fast processing!",
};
export const InitDataPayment: IPayment = {
  success: true,
  paymentId: "PAYID-NBX4AXQ63R41887H7464303D",
  approvalUrl:
    "https://www.sandbox.paypal.com/cgi-bin/webscr?cmd=_express-checkout&token=EC-09031540W8765744M",
  status: "created",
  transactionId: null,
  amount: 200000.0,
  currency: "VND",
  errorMessage: null,
  method: null,
  intent: null,
  metadata: {
    totalAmount: null,
    feeAmount: null,
    createTime: new Date(),
    payerId: null,
    description: "Payment for package service Premium",
    paymentMethod: null,
    updateTime: null,
    state: null,
    receiptId: null,
  },
};

export const features = [
  {
    name: "Facial recognition",
    icon: <FiUsers className="text-blue-500" />,
  },
  {
    name: "API integration",
    icon: <FiCreditCard className="text-blue-500" />,
  },
  {
    name: "Priority support",
    icon: <FiClock className="text-blue-500" />,
  },
  {
    name: "Real-time reporting",
    icon: <FiCalendar className="text-blue-500" />,
  },
  {
    name: "Advanced analytics",
    icon: <FiCheck className="text-blue-500" />,
  },
  {
    name: "Custom integrations",
    icon: <FiShield className="text-blue-500" />,
  },
];

export const InitDataFormGrantFull: IFormDataGrantFull = {
  guardId: 0,
  customerPackageId: 0,
  effectiveFrom: "",
  effectiveTo: "",
  grantedBy: "",
  reason: "",
};
export const initDataRuleByPerson: IGetRuleByPerson[] = [
  {
    id: 0,
    controlPointId: 0,
    ruleType: "24/7_ACCESS",
    ruleDetails: "Default 24/7 access rule for Cửa vào sảnh chính",
    startDate: null,
    endDate: null,
    startTime: null,
    endTime: null,
    daysOfWeek: null,
    isActive: true,
    createdAt: "2025-08-02T15:31:58.987221Z",
    updatedAt: "2025-08-02T15:31:58.987221Z",
  },
];
