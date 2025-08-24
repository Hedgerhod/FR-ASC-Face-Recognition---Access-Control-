package com.fracs.access_control_service.utils;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

public class HttpRequestUtils {

  /**
   * Get client IP address from current HTTP request
   * 
   * @return client IP address or "unknown" if not available
   */
  public static String getClientIpAddress() {
    try {
      ServletRequestAttributes attr = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
      HttpServletRequest request = attr.getRequest();

      String xForwardedFor = request.getHeader("X-Forwarded-For");
      if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
        // Get the first IP in case of multiple IPs in X-Forwarded-For
        return xForwardedFor.split(",")[0].trim();
      }

      String xRealIp = request.getHeader("X-Real-IP");
      if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
        return xRealIp;
      }

      return request.getRemoteAddr();
    } catch (Exception e) {
      return "unknown";
    }
  }

  /**
   * Get User-Agent from current HTTP request
   * 
   * @return User-Agent string or "unknown" if not available
   */
  public static String getUserAgent() {
    try {
      ServletRequestAttributes attr = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
      HttpServletRequest request = attr.getRequest();

      String userAgent = request.getHeader("User-Agent");
      return userAgent != null ? userAgent : "unknown";
    } catch (Exception e) {
      return "unknown";
    }
  }

  /**
   * Get both IP address and User-Agent in a formatted string
   * 
   * @return formatted string with IP and User-Agent
   */
  public static String getClientInfo() {
    return String.format("IP: %s, User-Agent: %s", getClientIpAddress(), getUserAgent());
  }
}
