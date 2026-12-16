package be.saintluc.healthcare.healthtrackerpro.entity.enums;

public enum AppointmentType {
    CONSULTATION(30, "Consultation"),
    CHECKUP(20, "Contrôle"),
    EMERGENCY(60, "Urgence"),
    SURGERY(120, "Chirurgie"),
    FOLLOW_UP(15, "Suivi"),
    VACCINATION(10, "Vaccination");

    private final int defaultDuration; // en minutes
    private final String displayName;

    AppointmentType(int defaultDuration, String displayName) {
        this.defaultDuration = defaultDuration;
        this.displayName = displayName;
    }

    public int getDefaultDuration() {
        return defaultDuration;
    }

    public String getDisplayName() {
        return displayName;
    }
}
