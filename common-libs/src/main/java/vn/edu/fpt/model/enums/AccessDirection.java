package vn.edu.fpt.model.enums;

public enum AccessDirection {
    CHECK_IN("CHECK_IN"),
    CHECK_OUT("CHECK_OUT");

    private final String value;

    AccessDirection(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
