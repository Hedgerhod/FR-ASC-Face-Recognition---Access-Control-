package vn.edu.fpt.model.enums;

public enum LoginAction {
  LOGIN("LOGIN"),
  LOGOUT("LOGOUT"),
  CONTROL_POINT_CHANGE("CONTROL_POINT_CHANGE"),
  SESSION_TIMEOUT("SESSION_TIMEOUT"),
  FORCE_LOGOUT("FORCE_LOGOUT");

  private final String value;

  LoginAction(String value) {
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
