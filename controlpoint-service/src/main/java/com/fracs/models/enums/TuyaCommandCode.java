package com.fracs.models.enums;

public enum TuyaCommandCode {
    UNLOCK("switch_1", "{\"commands\":[{\"code\":\"switch_1\",\"value\":true}]}"),
    LOCK("switch_1", "{\"commands\":[{\"code\":\"switch_1\",\"value\":false}]}");

    private final String code;
    private final String defaultCommandJson;

    TuyaCommandCode(String code, String defaultCommandJson) {
        this.code = code;
        this.defaultCommandJson = defaultCommandJson;
    }

    TuyaCommandCode(String code) {
        this(code, null);
    }

    public String getCode() {
        return code;
    }

    public String getDefaultCommandJson() {
        return defaultCommandJson;
    }
}
