package task_3.src;

/**
 * Room
 * ----
 * A physical room in the hotel. Availability for specific dates is
 * NOT stored here (that depends on active reservations) — this class
 * only tracks the room's fixed attributes and whether it's in service.
 */
public class Room {
    private final String roomNumber;
    private final RoomCategory category;
    private final double pricePerNight;
    private boolean inService; // false = under maintenance / closed, regardless of dates

    public Room(String roomNumber, RoomCategory category, double pricePerNight, boolean inService) {
        this.roomNumber = roomNumber;
        this.category = category;
        this.pricePerNight = pricePerNight;
        this.inService = inService;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public RoomCategory getCategory() {
        return category;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    public boolean isInService() {
        return inService;
    }

    public void setInService(boolean inService) {
        this.inService = inService;
    }

    @Override
    public String toString() {
        return String.format("src.Room %s [%s] - $%.2f/night%s",
                roomNumber, category.getDisplayName(), pricePerNight,
                inService ? "" : " (OUT OF SERVICE)");
    }
}
