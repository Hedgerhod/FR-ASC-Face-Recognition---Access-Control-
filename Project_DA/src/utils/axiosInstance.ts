import { SERVICE_ENDPOINTS } from "@/environment/serviceEndpoints";
import axios, { type AxiosInstance } from "axios";

export const createServiceAxios = (
  service: keyof typeof SERVICE_ENDPOINTS
): AxiosInstance => {
  const axiosInstance = axios.create({
    baseURL: SERVICE_ENDPOINTS[service],
    // timeout: 10000,
    headers: {
      "Content-Type": "application/x-www-form-urlencoded; charset=UTF-8",
    },
  });

  axiosInstance.interceptors.request.use(
    (config) => {
      const token: string | null = localStorage.getItem("accessToken");
      if (token) {
        config.headers.Authorization = `Bearer ${token}`;

        // Extract userId from JWT token
        try {
          const payload = JSON.parse(atob(token.split(".")[1]));
          const userId = payload.sub || payload.userId || payload.id;
          if (userId) {
            config.headers["X-User-Id"] = userId;
          }
        } catch (error) {
          console.warn("Error extracting userId from token:", error);
        }
      }

      // Add user roles for authorization
      try {
        const userStr = localStorage.getItem("user");
        if (userStr) {
          const user = JSON.parse(userStr);
          if (
            user?.roles &&
            Array.isArray(user.roles) &&
            user.roles.length > 0
          ) {
            // Join multiple roles with comma if needed
            config.headers["X-Roles"] = user.roles.join(",");
          }
        }
      } catch (error) {
        console.warn("Error parsing user from localStorage:", error);
      }

      return config;
    },
    (error) => Promise.reject(error)
  );

  axiosInstance.interceptors.response.use(
    (res) => res,
    (error) => {
      if (error.response) {
        const { status } = error.response;
        if (status === 401) {
          console.error("Unauthorized - Redirect to login");
        } else if (status >= 500) {
          console.error("Server error");
        }
      }
      return Promise.reject(error);
    }
  );
  return axiosInstance;
};
