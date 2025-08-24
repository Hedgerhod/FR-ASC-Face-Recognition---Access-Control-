package vn.edu.fpt.authorization.aspects;

import java.lang.reflect.Parameter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.authorization.annotations.EnhancedAuthorize;
import vn.edu.fpt.authorization.models.AuthorizationResult;
import vn.edu.fpt.authorization.models.PermissionContext;
import vn.edu.fpt.authorization.models.UserContext;
import vn.edu.fpt.authorization.services.PermissionValidator;
import vn.edu.fpt.authorization.services.UserContextResolver;

/**
 * Enhanced Authorization Aspect
 * Handles the three layers of authorization: RBAC, ABAC, and Resource-based
 */
@Aspect
@Component
@Slf4j
public class EnhancedAuthorizationAspect {

  @Autowired
  private UserContextResolver userContextResolver;

  @Autowired
  private PermissionValidator permissionValidator;

  @Around("@annotation(vn.edu.fpt.authorization.annotations.EnhancedAuthorize)")
  public Object authorize(ProceedingJoinPoint joinPoint) throws Throwable {

    try {
      // Get method information
      MethodSignature signature = (MethodSignature) joinPoint.getSignature();
      EnhancedAuthorize annotation = signature.getMethod().getAnnotation(EnhancedAuthorize.class);

      // Resolve user context
      UserContext userContext = userContextResolver.resolveUserContext();
      if (userContext == null) {
        log.warn("Unable to resolve user context");
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required");
      }

      // Build permission context
      PermissionContext permissionContext = buildPermissionContext(joinPoint, userContext, annotation);

      // Validate all authorization layers
      AuthorizationResult result = permissionValidator.validateAllLayers(permissionContext);

      if (!result.isGranted()) {
        log.warn("Authorization failed: {}", result.getReason());

        // Use custom error message if provided
        String errorMessage = annotation.errorMessage();
        if (result.getErrorMessage() != null && !result.getErrorMessage().isEmpty()) {
          errorMessage = result.getErrorMessage();
        }

        throw new ResponseStatusException(HttpStatus.FORBIDDEN, errorMessage);
      }

      // Note: Verbose audit logging removed for performance optimization
      // Only essential authorization events are logged via debug level

      // Proceed with method execution
      return joinPoint.proceed();

    } catch (ResponseStatusException e) {
      // Re-throw authorization failures
      throw e;
    } catch (Exception e) {
      log.error("Error during authorization: ", e);
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
          "Authorization error: " + e.getMessage());
    }
  }

  /**
   * Build permission context from method information
   */
  private PermissionContext buildPermissionContext(ProceedingJoinPoint joinPoint,
      UserContext userContext,
      EnhancedAuthorize annotation) {

    MethodSignature signature = (MethodSignature) joinPoint.getSignature();

    // Extract method parameters
    Map<String, Object> parameters = extractParameters(joinPoint);

    // Get request information
    String requestUri = null;
    String httpMethod = null;
    String clientIp = null;

    try {
      ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
      if (attributes != null) {
        HttpServletRequest request = attributes.getRequest();
        requestUri = request.getRequestURI();
        httpMethod = request.getMethod();
        clientIp = request.getRemoteAddr();
      }
    } catch (Exception e) {
      // Silent fail for request info extraction
    }

    return PermissionContext.builder()
        .user(userContext)
        .methodName(signature.getMethod().getName())
        .className(signature.getDeclaringType().getSimpleName())
        .parameters(parameters)
        .requiredRoles(Arrays.asList(annotation.roles()))
        .attributeChecks(Arrays.asList(annotation.attributes()))
        .resourceChecks(Arrays.asList(annotation.resources()))
        .requestUri(requestUri)
        .httpMethod(httpMethod)
        .clientIp(clientIp)
        .build();
  }

  /**
   * Extract method parameters and their values
   */
  private Map<String, Object> extractParameters(ProceedingJoinPoint joinPoint) {
    Map<String, Object> parameters = new HashMap<>();

    MethodSignature signature = (MethodSignature) joinPoint.getSignature();
    Parameter[] methodParams = signature.getMethod().getParameters();
    Object[] args = joinPoint.getArgs();

    for (int i = 0; i < methodParams.length && i < args.length; i++) {
      String paramName = methodParams[i].getName();
      Object paramValue = args[i];
      parameters.put(paramName, paramValue);
    }

    return parameters;
  }

}
