package com.fracs.models.enums;

public enum TuyaRegionCode {
    CN("cn"),
    EU("eu"),
    IN("in"),
    SG("sg"),
    US("us");

    private final String code;
    TuyaRegionCode(String code) { this.code = code; }
    public String getCode() { return code; }
    public static boolean isValid(String code) {
        if (code == null) return false;
        String normalized = code.trim().toLowerCase();
        for (TuyaRegionCode r : values()) {
            if (r.code.equals(normalized)) return true;
        }
        return false;
    }
}
