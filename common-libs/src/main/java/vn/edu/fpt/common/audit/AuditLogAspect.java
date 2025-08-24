package vn.edu.fpt.common.audit;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.UUID;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.clients.AuditLogServiceClient;

/**
 * Aspect for processing @AuditLog annotations
 * Automatically logs audit events when annotated methods are executed
 */
@Aspect
@Component
@Slf4j
public class AuditLogAspect {

  @Autowired
  private AuditLogServiceClient auditLogServiceClient;

  private final ExpressionParser parser = new SpelExpressionParser();

  /**
   * Around advice for methods annotated with @AuditLog
   */
  @Around("@annotation(auditLog)")
  public Object logAuditEntry(ProceedingJoinPoint joinPoint, AuditLog auditLog) throws Throwable {
    long startTime = System.currentTimeMillis();
    Object result = null;

    try {
      // Execute the method
      result = joinPoint.proceed();

      // Log successful execution
      if (auditLog.logOnSuccess()) {
        logAuditEvent(joinPoint, auditLog, result, null, true, startTime);
      }

      return result;

    } catch (Throwable ex) {
      // Log failed execution
      if (auditLog.logOnFailure()) {
        logAuditEvent(joinPoint, auditLog, null, ex, false, startTime);
      }

      throw ex;
    }
  }

  /**
   * After throwing advice for additional error logging
   */
  @AfterThrowing(pointcut = "@annotation(auditLog)", throwing = "ex")
  public void logAuditError(JoinPoint joinPoint, AuditLog auditLog, Throwable ex) {
    // This is handled in the @Around advice, but kept for completeness
    log.debug("Exception in audited method {}.{}: {}",
        joinPoint.getTarget().getClass().getSimpleName(),
        joinPoint.getSignature().getName(),
        ex.getMessage());
  }

  /**
   * Main method to log audit events
   */
  private void logAuditEvent(ProceedingJoinPoint joinPoint, AuditLog auditLog,
      Object result, Throwable exception, boolean isSuccess, long startTime) {
    try {
      // Get method details
      MethodSignature signature = (MethodSignature) joinPoint.getSignature();
      Object[] args = joinPoint.getArgs();
      String[] parameterNames = signature.getParameterNames();

      // Create evaluation context for SpEL
      EvaluationContext context = createEvaluationContext(args, parameterNames, result, exception);

      // Extract user ID
      UUID userId = extractUserId(auditLog, context, args, parameterNames);

      // Extract audit details
      String description = evaluateExpression(auditLog.description(), context, String.class);
      String resourceType = StringUtils.hasText(auditLog.resourceType()) ? auditLog.resourceType() : null;
      String resourceId = extractResourceId(auditLog, context, args, parameterNames);
      String oldValue = extractValue(auditLog.oldValueParam(), context, args, parameterNames);
      String newValue = extractValue(auditLog.newValueParam(), context, args, parameterNames);

      // Build detailed description - handle null description
      StringBuilder detailsBuilder = new StringBuilder(description != null ? description : "");

      if (auditLog.includeParameters() && args.length > 0) {
        detailsBuilder.append(" | Parameters: ").append(Arrays.toString(args));
      }

      if (auditLog.includeReturnValue() && result != null) {
        detailsBuilder.append(" | Result: ").append(result.toString());
      }

      if (!isSuccess && exception != null) {
        detailsBuilder.append(" | Error: ").append(exception.getMessage());
      }

      long executionTime = System.currentTimeMillis() - startTime;
      detailsBuilder.append(" | Execution time: ").append(executionTime).append("ms");

      String finalDetails = detailsBuilder.toString();

      // Get request details
      HttpServletRequest request = getCurrentRequest();
      String ipAddress = request != null ? getClientIpAddress(request) : null;
      String userAgent = request != null ? request.getHeader("User-Agent") : null;

      // Log audit event
      if (auditLog.systemAction() || userId != null) {
        if (auditLog.systemAction() && userId == null) {
          // System action without specific user
          auditLogServiceClient.logSystemAction(auditLog.action(), finalDetails, isSuccess);
          log.debug("Logged system audit action: {} - {}", auditLog.action(), description);
        } else {
          // User action
          auditLogServiceClient.logUserAction(
              userId,
              auditLog.action(),
              finalDetails,
              ipAddress,
              userAgent,
              resourceType,
              resourceId,
              oldValue,
              newValue,
              isSuccess,
              exception != null ? exception.getMessage() : null);
          log.debug("Logged user audit action: {} for user: {} - {}", auditLog.action(), userId, description);
        }
      } else {
        log.warn("Cannot log audit - no user ID found for method: {}.{}",
            joinPoint.getTarget().getClass().getSimpleName(),
            joinPoint.getSignature().getName());
      }

    } catch (Exception e) {
      log.error("Error logging audit event for method {}.{}: {}",
          joinPoint.getTarget().getClass().getSimpleName(),
          joinPoint.getSignature().getName(),
          e.getMessage());
      // Don't let audit logging failures affect the main operation
      log.debug("Audit logging failure details:", e);
    }
  }

  /**
   * Extract user ID from various sources
   */
  private UUID extractUserId(AuditLog auditLog, EvaluationContext context, Object[] args, String[] parameterNames) {
    UUID userId = null;

    // 1. Try custom SpEL expression first
    if (StringUtils.hasText(auditLog.userIdExpression())) {
      try {
        Object userIdObj = evaluateExpression(auditLog.userIdExpression(), context, Object.class);
        userId = convertToUUID(userIdObj);
        if (userId != null)
          return userId;
      } catch (Exception e) {
        log.debug("Failed to evaluate userIdExpression: {}", e.getMessage());
      }
    }

    // 2. Try parameter name
    if (StringUtils.hasText(auditLog.userIdParam())) {
      userId = extractUUIDFromParameter(auditLog.userIdParam(), args, parameterNames);
      if (userId != null)
        return userId;
    }

    // 3. Try SecurityContext
    userId = getUserIdFromSecurityContext();
    if (userId != null)
      return userId;

    // 4. Try X-User-Id header
    userId = getUserIdFromHeader();
    if (userId != null)
      return userId;

    // 5. Try common parameter names
    String[] commonUserIdParams = { "userId", "user", "currentUserId", "requestUserId" };
    for (String paramName : commonUserIdParams) {
      userId = extractUUIDFromParameter(paramName, args, parameterNames);
      if (userId != null)
        return userId;
    }

    return null;
  }

  /**
   * Extract resource ID
   */
  private String extractResourceId(AuditLog auditLog, EvaluationContext context, Object[] args,
      String[] parameterNames) {
    // Try custom SpEL expression first
    if (StringUtils.hasText(auditLog.resourceIdExpression())) {
      try {
        Object resourceIdObj = evaluateExpression(auditLog.resourceIdExpression(), context, Object.class);
        return resourceIdObj != null ? resourceIdObj.toString() : null;
      } catch (Exception e) {
        log.debug("Failed to evaluate resourceIdExpression: {}", e.getMessage());
      }
    }

    // Try parameter name
    if (StringUtils.hasText(auditLog.resourceIdParam())) {
      return extractStringFromParameter(auditLog.resourceIdParam(), args, parameterNames);
    }

    return null;
  }

  /**
   * Extract value from parameter
   */
  private String extractValue(String paramName, EvaluationContext context, Object[] args, String[] parameterNames) {
    if (!StringUtils.hasText(paramName)) {
      return null;
    }

    // Try as SpEL expression first
    try {
      Object value = evaluateExpression(paramName, context, Object.class);
      return value != null ? value.toString() : null;
    } catch (Exception e) {
      log.debug("Failed to evaluate as SpEL expression: {}", e.getMessage());
    }

    // Try as parameter name
    return extractStringFromParameter(paramName, args, parameterNames);
  }

  /**
   * Create SpEL evaluation context
   */
  private EvaluationContext createEvaluationContext(Object[] args, String[] parameterNames, Object result,
      Throwable exception) {
    StandardEvaluationContext context = new StandardEvaluationContext();

    // Add method parameters
    if (parameterNames != null && args != null) {
      for (int i = 0; i < parameterNames.length && i < args.length; i++) {
        context.setVariable(parameterNames[i], args[i]);
      }
    }

    // Add result and exception
    context.setVariable("result", result);
    context.setVariable("exception", exception);

    return context;
  }

  /**
   * Evaluate expression or return as literal string
   * Fixed to handle both SpEL expressions and literal strings properly
   */
  private <T> T evaluateExpression(String expression, EvaluationContext context, Class<T> returnType) {
    if (!StringUtils.hasText(expression)) {
      return null;
    }

    // Check if it's a SpEL expression (contains #{} or starts with typical SpEL
    // syntax)
    if (expression.contains("#{") && expression.contains("}") ||
        expression.startsWith("#") ||
        expression.contains("${")) {
      try {
        Expression expr = parser.parseExpression(expression);
        return expr.getValue(context, returnType);
      } catch (Exception e) {
        log.debug("Failed to evaluate SpEL expression '{}': {}", expression, e.getMessage());
        return null;
      }
    } else {
      // Treat as literal string
      try {
        return returnType.cast(expression);
      } catch (ClassCastException e) {
        log.debug("Failed to cast literal expression '{}' to type {}: {}", expression, returnType.getSimpleName(),
            e.getMessage());
        return null;
      }
    }
  }

  /**
   * Extract UUID from method parameter
   */
  private UUID extractUUIDFromParameter(String paramName, Object[] args, String[] parameterNames) {
    Object value = extractParameterValue(paramName, args, parameterNames);
    return convertToUUID(value);
  }

  /**
   * Extract string from method parameter
   */
  private String extractStringFromParameter(String paramName, Object[] args, String[] parameterNames) {
    Object value = extractParameterValue(paramName, args, parameterNames);
    return value != null ? value.toString() : null;
  }

  /**
   * Extract parameter value by name
   */
  private Object extractParameterValue(String paramName, Object[] args, String[] parameterNames) {
    if (parameterNames == null || args == null || !StringUtils.hasText(paramName)) {
      return null;
    }

    // Support nested properties (e.g., "request.userId")
    String[] parts = paramName.split("\\.");
    String rootParamName = parts[0];

    // Find parameter index
    for (int i = 0; i < parameterNames.length; i++) {
      if (rootParamName.equals(parameterNames[i])) {
        Object value = args[i];

        // Navigate nested properties
        for (int j = 1; j < parts.length && value != null; j++) {
          try {
            String propertyName = parts[j];
            String getterName = "get" + propertyName.substring(0, 1).toUpperCase() + propertyName.substring(1);
            Method getter = value.getClass().getMethod(getterName);
            value = getter.invoke(value);
          } catch (Exception e) {
            log.debug("Failed to access property '{}' on object: {}", parts[j], e.getMessage());
            return null;
          }
        }

        return value;
      }
    }

    return null;
  }

  /**
   * Convert object to UUID
   */
  private UUID convertToUUID(Object value) {
    if (value == null) {
      return null;
    }

    if (value instanceof UUID) {
      return (UUID) value;
    }

    if (value instanceof String) {
      try {
        return UUID.fromString((String) value);
      } catch (IllegalArgumentException e) {
        log.debug("Invalid UUID string: {}", value);
        return null;
      }
    }

    return null;
  }

  /**
   * Get user ID from SecurityContext
   * Note: Since common-libs doesn't have Spring Security dependency,
   * this method is not implemented. Services should use userIdParam or headers.
   */
  private UUID getUserIdFromSecurityContext() {
    // SecurityContext not available in common-libs
    // Services should provide userId via method parameters or headers
    return null;
  }

  /**
   * Get user ID from X-User-Id header
   */
  private UUID getUserIdFromHeader() {
    try {
      HttpServletRequest request = getCurrentRequest();
      if (request != null) {
        String userIdHeader = request.getHeader("X-User-Id");
        return convertToUUID(userIdHeader);
      }
    } catch (Exception e) {
      log.debug("Failed to get user ID from header: {}", e.getMessage());
    }

    return null;
  }

  /**
   * Get current HTTP request
   */
  private HttpServletRequest getCurrentRequest() {
    try {
      ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
      return attributes != null ? attributes.getRequest() : null;
    } catch (Exception e) {
      log.debug("Failed to get current request: {}", e.getMessage());
      return null;
    }
  }

  /**
   * Get client IP address from request
   */
  private String getClientIpAddress(HttpServletRequest request) {
    String[] headers = {
        "X-Forwarded-For",
        "X-Real-IP",
        "Proxy-Client-IP",
        "WL-Proxy-Client-IP",
        "HTTP_X_FORWARDED_FOR",
        "HTTP_X_FORWARDED",
        "HTTP_X_CLUSTER_CLIENT_IP",
        "HTTP_CLIENT_IP",
        "HTTP_FORWARDED_FOR",
        "HTTP_FORWARDED",
        "HTTP_VIA",
        "REMOTE_ADDR"
    };

    for (String header : headers) {
      String ip = request.getHeader(header);
      if (StringUtils.hasText(ip) && !"unknown".equalsIgnoreCase(ip)) {
        // Handle multiple IPs in X-Forwarded-For
        if (ip.contains(",")) {
          ip = ip.split(",")[0].trim();
        }
        return ip;
      }
    }

    return request.getRemoteAddr();
  }
}
