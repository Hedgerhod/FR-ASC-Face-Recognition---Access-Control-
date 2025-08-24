package com.fracs.payment_service.utils;

import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

/**
 * Utility class for HTTP request operations in payment service
 */
@Slf4j
public class HttpRequestUtils {

  /**
   * Get client IP address from current HTTP request
   */
  public static String getClientIpAddress() {
    try {
      ServletRequestAttributes attr = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
      HttpServletRequest request = attr.getRequest();

      // Check X-Forwarded-For header first (for proxy/load balancer)
      String xForwardedFor = request.getHeader("X-Forwarded-For");
      if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
        // X-Forwarded-For can contain multiple IPs, get the first one
        return xForwardedFor.split(",")[0].trim();
      }

      // Check X-Real-IP header
      String xRealIp = request.getHeader("X-Real-IP");
      if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
        return xRealIp;
      }

      // Check X-Forwarded-Server header
      String xForwardedServer = request.getHeader("X-Forwarded-Server");
      if (xForwardedServer != null && !xForwardedServer.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedServer)) {
        return xForwardedServer;
      }

      // Fall back to remote address
      return request.getRemoteAddr();

    } catch (Exception e) {
      return "Unknown";
    }
  }

  /**
   * Get User-Agent from current HTTP request
   */
  public static String getUserAgent() {
    try {
      ServletRequestAttributes attr = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
      HttpServletRequest request = attr.getRequest();

      String userAgent = request.getHeader("User-Agent");
      return userAgent != null ? userAgent : "Unknown";

    } catch (Exception e) {
      return "Unknown";
    }
  }

  /**
   * Get current HTTP request if available
   */
  public static HttpServletRequest getCurrentRequest() {
    try {
      ServletRequestAttributes attr = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
      return attr.getRequest();
    } catch (Exception e) {
      return null;
    }
  }
}
