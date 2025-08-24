import { secure } from "@/utils/secure";
import withSuspense from "@/utils/withSuspense";
import { lazy } from "react";
const CustomerLayout = lazy(
    () => import("@/layout/CustomerLayout/CustomerLayout")
);
const EmployeesManagement = lazy(
    () => import("@/pages/CustomerPage/ManagerEmployee/EmployeeManagement")
);

const EmployeesDetail = lazy(
    () => import("@/pages/CustomerPage/EmployeeDetail/EmployeeDetail")
);
const EmployeeInfo = lazy(
    () => import("@/pages/CustomerPage/EmployeeDetail/EmployeeInfo")
);
const AccessLogDetail = lazy(
    () => import("@/pages/CustomerPage/EmployeeDetail/AccessLogDetail")
);
const AssignedZones = lazy(
    () => import("@/pages/CustomerPage/EmployeeDetail/AssignedZones")
);

const Profile = lazy(() => import("@/common/Profile"));

const Service = lazy(
    () => import("@/pages/CustomerPage/ProductService/ServicePlansPage")
);
const Zones = lazy(
    () => import("@/pages/CustomerPage/ControlPoint/ControlPointPage")
);

const Logs = lazy(
    () => import("@/pages/CustomerPage/LogManagement/LogManagement")
);

const SecurityGuardLogs = lazy(
    () => import("@/pages/CustomerPage/SecurityGuardLogs/SecurityGuardLogs")
);

const CalendarSecurity = lazy(
    () => import("@/pages/CustomerPage/EmployeeDetail/CalendarSecurity")
);

const FaceDetection = lazy(() => import("@/components/Package/FaceDetection"));

const SupportPage = lazy(
    () => import("@/pages/CustomerPage/Support/SupportPage")
);

const CreateSupportRequest = lazy(
    () => import("@/pages/CustomerPage/Support/CreateSupportRequest")
);

const SupportRequestDetail = lazy(
    () => import("@/pages/CustomerPage/Support/SupportRequestDetail")
);
const SuccessPage = lazy(() => import("@/components/Package/SuccessPage"));

const ServicePackageDetail = lazy(
    () => import("@/pages/CustomerPage/PackageManager/ServicePackageDetail")
);

const DeviceManagement = lazy(
    () => import("@/pages/CustomerPage/DeviceManagement/DeviceManagement")
);

const ConfigDevice = lazy(
    () =>
        import(
            "@/pages/CustomerPage/DeviceManagement/ConfigDevice/ConfigDevice"
        )
);

const ControlPointDetailsPage = lazy(
    () => import("@/pages/CustomerPage/ControlPoint/ControlPointDetailsPage")
);

const UpdatePackageService = lazy(
    () => import("@/pages/CustomerPage/PackageManager/UpdatePackagePage")
);

const PaymentHistory = lazy(
    () => import("@/pages/CustomerPage/PaymentHistory/PaymentHistory")
);
const DashboardHome = lazy(
    () => import("@/pages/CustomerPage/Dashboard/DashboardHome")
);
export const customerRouter = [
    {
        path: "/customer",
        element: secure(CustomerLayout, ["ROLE_CUSTOMER", "CUSTOMER"]),
        children: [
            {
                path: "employees/:customerPackageId",
                element: withSuspense(EmployeesManagement),
            },
            {
                path: "employees/:customerPackageId/detail/:id",
                element: withSuspense(EmployeesDetail),
                children: [
                    {
                        index: true,
                        path: "",
                        element: withSuspense(EmployeeInfo),
                    },
                    {
                        path: "logs",
                        element: withSuspense(AccessLogDetail),
                    },
                    {
                        path: "zones",
                        element: withSuspense(AssignedZones),
                    },
                    {
                        path: "calendar",
                        element: withSuspense(CalendarSecurity),
                    },
                ],
            },
            {
                path: "profile",
                element: withSuspense(Profile),
            },
            {
                path: "service",
                element: withSuspense(Service),
            },
            {
                path: "deviceManagement/:customerPackageId",
                element: withSuspense(DeviceManagement),
            },
            {
                path: "service/serviceDetail/:customerPackageId",
                element: withSuspense(ServicePackageDetail),
            },
            {
                path: "service/updateService/:customerPackageId",
                element: withSuspense(UpdatePackageService),
            },
            {
                path: "controlPoint/:customerPackageId",
                element: withSuspense(Zones),
            },
            {
                path: "logs/:customerPackageId",
                element: withSuspense(Logs),
            },
            {
                path: "security-guard-logs/:customerPackageId",
                element: withSuspense(SecurityGuardLogs),
            },
            {
                path: "face-detection/:packageId",
                element: withSuspense(FaceDetection),
            },
            {
                path: "support",
                element: withSuspense(SupportPage),
            },
            {
                path: "deviceConfig",
                element: withSuspense(ConfigDevice),
            },
            {
                path: "dashboard/:customerPackageId",
                element: withSuspense(DashboardHome),
            },
            {
                path: "support/create",
                element: withSuspense(CreateSupportRequest),
            },
            {
                path: "support/:id",
                element: withSuspense(SupportRequestDetail),
            },
            {
                path: "registerControlPoint",
                element: withSuspense(SuccessPage),
            },
            {
                path: "control-point/:customerPackageId/:id",
                element: withSuspense(ControlPointDetailsPage),
            },
            {
                path: "payment-history",
                element: withSuspense(PaymentHistory),
            },
        ],
    },
];
