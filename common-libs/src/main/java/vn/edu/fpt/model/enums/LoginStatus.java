package vn.edu.fpt.model.enums;

public enum LoginStatus {
  SUCCESS("SUCCESS"),
  FAILED("FAILED"),
  BLOCKED("BLOCKED"),
  NO_SCHEDULE("NO_SCHEDULE"),
  UNAUTHORIZED("UNAUTHORIZED");

  private final String value;

  LoginStatus(String value) {
    this.value = value;
  }

  public String getValue() {
    return value;
  }

  @Override
  public String toString() {
    return value;
  }
}
