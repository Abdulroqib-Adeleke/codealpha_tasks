package task_3.src;

/**
 * RoomCategory
 * ------------
 * The types of rooms the hotel offers, each with a base nightly rate.
 * Individual src.Room objects can still override the price if needed, but
 * this gives every category a sensible default.
 */
public enum RoomCategory {
    STANDARD("Standard", 79.99, "Cozy room with all the essentials."),
    DELUXE("Deluxe", 129.99, "Spacious room with premium amenities and a city view."),
    SUITE("Suite", 219.99, "Luxury suite with separate living area and top-tier service.");

    private final String displayName;
    private final double basePrice;
    private final String description;

    RoomCategory(String displayName, double basePrice, String description) {
        this.displayName = displayName;
        this.basePrice = basePrice;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public String getDescription() {
        return description;
    }

    /** Parse a category from its enum name or display name (case-insensitive). */
    public static RoomCategory fromString(String text) {
        if (text == null) return null;
        String normalized = text.trim().toUpperCase();
        for (RoomCategory c : values()) {
            if (c.name().equals(normalized) || c.displayName.equalsIgnoreCase(text.trim())) {
                return c;
            }
        }
        return null;
    }
}
