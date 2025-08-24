package vn.edu.fpt.model.enums;

/**
 * Enum defining risk levels for audit actions
 */
public enum AuditRiskLevel {
  LOW("LOW", "Low"),
  MEDIUM("MEDIUM", "Medium"),
  HIGH("HIGH", "High"),
  CRITICAL("CRITICAL", "Critical");

  private final String code;
  private final String description;

  AuditRiskLevel(String code, String description) {
    this.code = code;
    this.description = description;
  }

  public String getCode() {
    return code;
  }

  public String getDescription() {
    return description;
  }
}
