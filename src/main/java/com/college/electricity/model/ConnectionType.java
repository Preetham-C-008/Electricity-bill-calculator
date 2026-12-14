package com.college.electricity.model;

/** The two kinds of electricity connection supported by the application. */
public enum ConnectionType {
    DOMESTIC("Domestic"),
    COMMERCIAL("Commercial");

    private final String displayName;

    ConnectionType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
