package be.saintluc.healthcare.healthtrackerpro.entity.enums;

public enum RecordType {
    CONSULTATION("Consultation"),
    EMERGENCY("Urgence"),
    SURGERY("Chirurgie"),
    CHECKUP("Contrôle"),
    VACCINATION("Vaccination"),
    DIAGNOSIS("Diagnostic"),
    TREATMENT("Traitement");

    private final String displayName;

    RecordType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
