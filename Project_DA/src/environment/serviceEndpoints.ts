import { environment } from "./env";

// Helper function để detect environment
const getApiBaseUrl = () => {
  // Production với domain fracs.tech - gọi qua subdomain api
  if (window.location.hostname === "fracs.tech" || window.location.hostname === "www.fracs.tech") {
    return "https://api.fracs.tech"; // Subdomain riêng cho API
  }

  // Production với IP (backup)
  if (window.location.hostname === "160.187.240.211") {
    return "http://160.187.240.211:8085";
  }

  // Local development
  return environment.VITE_API_CONNECT_BE_URL;
};

export const SERVICE_ENDPOINTS = {
  userService: `${getApiBaseUrl()}/user-service/api`,
  customer: `${getApiBaseUrl()}/access-management-service/api`,
  package: `${getApiBaseUrl()}/package-service/api`,
  payment: `${getApiBaseUrl()}/payment-service/api`,
  export: `${getApiBaseUrl()}/api`,
  controlPoint: `${getApiBaseUrl()}/controlpoint-service/api`,
  notificationService: `${getApiBaseUrl()}/notification-service/api`,
  accessLog: `${getApiBaseUrl()}/access-control-service/api`,
  accessManagement: `${getApiBaseUrl()}/access-management-service/api`,
};

// Helper functions
export const isProduction = () => {
  return (
      window.location.hostname === "fracs.tech" ||
      window.location.hostname === "www.fracs.tech" ||
      window.location.hostname === "160.187.240.211" ||
      (window.location.hostname === "localhost" && window.location.port === "80")
  );
};

export const getCurrentApiUrl = () => getApiBaseUrl();