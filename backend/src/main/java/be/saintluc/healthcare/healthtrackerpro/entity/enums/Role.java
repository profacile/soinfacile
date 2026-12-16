package be.saintluc.healthcare.healthtrackerpro.entity.enums;

public enum Role {
    ADMIN("Admin"),
    DOCTOR("Doctor"),
    NURSE("Nurse"),
    PATIENT("Patient");
    
    private final String displayName;
    
    Role(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    @Override
    public String toString() {
        return displayName;
    }
}