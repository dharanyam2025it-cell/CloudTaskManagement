package com.cloudtask.model;

public enum TaskPriority {
    LOW("Low", "secondary"),
    MEDIUM("Medium", "info"),
    HIGH("High", "danger");

    private final String displayName;
    private final String badgeClass;

    TaskPriority(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}
