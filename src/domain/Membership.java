package domain;

public enum Membership {
    ACTIVE("Aktiv"),
    PASSIVE("Passiv");

    private final String displayName;

    Membership(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
