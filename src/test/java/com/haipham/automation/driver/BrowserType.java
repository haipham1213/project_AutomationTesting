package com.haipham.automation.driver;

public enum BrowserType {
    CHROME, EDGE, FIREFOX;

    public static BrowserType from(String value) {
        try {
            return BrowserType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unsupported browser: '" + value + "'. Use chrome, edge or firefox.");
        }
    }
}
