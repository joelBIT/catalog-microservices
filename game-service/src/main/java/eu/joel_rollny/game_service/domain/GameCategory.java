package eu.joel_rollny.game_service.domain;

public enum GameCategory {
    ACTION("Action"),
    ADULT("Adult"),
    ADVENTURE("Adventure"),
    EDUCATIONAL("Educational"),
    FIGHTING("Fighting"),
    PUZZLE("Puzzle"),
    RACING("Racing"),
    ROLE_PLAYING("Role-Playing"),
    SHOOTER("Shooter"),
    SIMULATION("Simulation"),
    SPORTS("Sports"),
    STRATEGY("Strategy"),
    TRADITIONAL("Traditional"),
    VARIOUS("Various");

    public final String label;

    GameCategory(String label) {
        this.label = label;
    }

    /** Finds a category by its stored label (Role-Playing) or its enum name (ROLE_PLAYING), ignoring case. */
    public static java.util.Optional<GameCategory> fromStored(String value) {
        for (GameCategory c : values()) {
            if (c.label.equalsIgnoreCase(value) || c.name().equalsIgnoreCase(value)) {
                return java.util.Optional.of(c);
            }
        }
        return java.util.Optional.empty();
    }

    @Override
    public String toString() {
        return label;
    }
}