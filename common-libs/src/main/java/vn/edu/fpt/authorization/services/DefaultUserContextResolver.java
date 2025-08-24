package vn.edu.fpt.authorization.services;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import vn.edu.fpt.authorization.models.UserContext;

/**
 * Default implementation of UserContextResolver
 * Extracts user context from HTTP headers (compatible with existing
 * HeaderAuthorize system)
 */
@Service
public class DefaultUserContextResolver implements UserContextResolver {

  @Override
  public UserContext resolveUserContext() {
    try {
      ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
      if (attributes == null) {
        return null;
      }

      HttpServletRequest request = attributes.getRequest();

      // Extract roles from header (compatible with existing system)
      String rolesHeader = request.getHeader("X-Roles");
      if (rolesHeader == null || rolesHeader.isEmpty()) {
        return null;
      }

      List<String> roles = Arrays.asList(rolesHeader.split(","));

      // Extract other headers
      String userIdHeader = request.getHeader("X-User-ID");
      String usernameHeader = request.getHeader("X-Username");
      String emailHeader = request.getHeader("X-Email");
      String customerIdHeader = request.getHeader("X-Customer-ID");
      String guardIdHeader = request.getHeader("X-Guard-ID");
      String locationIdHeader = request.getHeader("X-Location-ID");

      // Build additional attributes map
      Map<String, Object> attributes_map = new HashMap<>();
      addHeaderToAttributes(attributes_map, request, "X-Full-Name", "fullName");
      addHeaderToAttributes(attributes_map, request, "X-Department", "department");
      addHeaderToAttributes(attributes_map, request, "X-Position", "position");

      // Build user context
      UserContext.UserContextBuilder builder = UserContext.builder()
          .roles(roles)
          .attributes(attributes_map);

      // Parse and set user ID
      if (userIdHeader != null && !userIdHeader.isEmpty()) {
        try {
          builder.userId(UUID.fromString(userIdHeader));
        } catch (IllegalArgumentException ignored) {
        }
      }

      // Set basic user info
      if (usernameHeader != null && !usernameHeader.isEmpty()) {
        builder.username(usernameHeader);
      }
      if (emailHeader != null && !emailHeader.isEmpty()) {
        builder.email(emailHeader);
      }

      // Parse and set customer ID
      if (customerIdHeader != null && !customerIdHeader.isEmpty()) {
        try {
          builder.customerId(Integer.valueOf(customerIdHeader));
        } catch (NumberFormatException ignored) {
        }
      }

      return builder.build();

    } catch (Exception e) {
      return null;
    }
  }

  @Override
  public UserContext resolveUserContext(Object... additionalParams) {
    // For now, just delegate to the basic method
    // This can be extended to handle additional parameters if needed
    return resolveUserContext();
  }

  @Override
  public boolean canResolveContext() {
    try {
      ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
      if (attributes == null) {
        return false;
      }

      HttpServletRequest request = attributes.getRequest();
      String rolesHeader = request.getHeader("X-Roles");

      return rolesHeader != null && !rolesHeader.isEmpty();
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * Helper method to add header value to attributes map
   */
  private void addHeaderToAttributes(Map<String, Object> attributes, HttpServletRequest request,
      String headerName, String attributeName) {
    String headerValue = request.getHeader(headerName);
    if (headerValue != null && !headerValue.isEmpty()) {
      attributes.put(attributeName, headerValue);
    }
  }
}
