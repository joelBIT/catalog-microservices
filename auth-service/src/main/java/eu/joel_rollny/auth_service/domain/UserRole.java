package eu.joel_rollny.auth_service.domain;

public enum UserRole {
    ADMIN("ADMIN"),
    REGULAR("REGULAR");

    public final String label;

    UserRole(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}