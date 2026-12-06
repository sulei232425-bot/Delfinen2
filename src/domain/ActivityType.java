package domain;

public enum ActivityType {
    NONE("Passiv"),
    EXERCISER("Motionist"),
    COMPETITIVE("Konkurrencesvømmer");

    private final String displayName;

    ActivityType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
