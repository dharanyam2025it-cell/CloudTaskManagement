package com.cloudtask.model;

public enum TaskStatus {
    PENDING("Pending", "warning"),
    IN_PROGRESS("In Progress", "primary"),
    COMPLETED("Completed", "success");

    private final String displayName;
    private final String badgeClass;

    TaskStatus(String displayName, String badgeClass) {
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
