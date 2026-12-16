package be.saintluc.healthcare.healthtrackerpro.entity.enums;

public enum Priority {
    LOW("Faible"),
    NORMAL("Normal"),
    HIGH("Élevé"),
    URGENT("Urgent");

    private final String displayName;

    Priority(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
