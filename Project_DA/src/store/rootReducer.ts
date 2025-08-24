import adminManagement from "@/pages/AdminPage/Admin.slice";
import dashboardAdmin from "@/pages/AdminPage/Dashboard/DashboardAdmin.slice";
import discountManagement from "@/pages/AdminPage/DiscountManagement/DiscountManagement.slice";
import authManagement from "@/pages/Auth/Auth.slice";
import registerManagement from "@/pages/Auth/Register/Register.slice";
import controlPoint from "@/pages/CustomerPage/ControlPoint/ControlPoint.slice";
import dashboard from "@/pages/CustomerPage/Dashboard/Dashboard.slice";
import employeeDetail from "@/pages/CustomerPage/EmployeeDetail/EmployeeDetail.slice";
import accessLog from "@/pages/CustomerPage/LogManagement/LogManagement.slice";
import employeeManagement from "@/pages/CustomerPage/ManagerEmployee/EmployeeManagement.slice";
import packageDetailManager from "@/pages/CustomerPage/PackageManager/PackageManager.slice";
import servicePlans from "@/pages/CustomerPage/ProductService/ServicePlans.slice";
import securityGuardLogs from "@/pages/CustomerPage/SecurityGuardLogs/SecurityGuardLogs.slice";
import salePackageManagement from "@/pages/SalePage/PackageManagement/PackageManagement.slice";
import notification from "@/store/notification.slice";
import { combineReducers } from "@reduxjs/toolkit";
import { persistReducer } from "redux-persist";
import storage from "redux-persist/lib/storage";
import deviceManagement from "@/pages/CustomerPage/DeviceManagement/DeviceManagement.slice";
const persistConfig = {
    key: "root",
    storage,
    whitelist: ["authManagement", "employeeManagement"],
};

const rootReducer = combineReducers({
    authManagement,
    registerManagement,
    employeeManagement,
    employeeDetail,
    servicePlans,
    adminManagement,
    discountManagement,
    controlPoint,
    salePackageManagement,
    notification,
    accessLog,
    securityGuardLogs,
    packageDetailManager,
    dashboard,
    dashboardAdmin,
    deviceManagement,
});

export default persistReducer(persistConfig, rootReducer);
