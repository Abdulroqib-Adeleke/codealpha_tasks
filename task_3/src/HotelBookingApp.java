package task_3.src;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * HotelBookingApp
 * ---------------
 * Console-based front end for the hotel room search / booking / cancellation
 * system. All business logic lives in src.HotelService; all persistence lives
 * in src.HotelDataStore. This class only handles user interaction.
 */
public class HotelBookingApp {

    private final Scanner scanner = new Scanner(System.in);
    private final HotelService hotelService;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ISO_LOCAL_DATE; // yyyy-MM-dd

    public HotelBookingApp(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    public static void main(String[] args) {
        HotelDataStore dataStore = new HotelDataStore("task_3/rooms.csv", "task_3/reservations.csv");
        HotelService hotelService = new HotelService(dataStore, new PaymentSimulator());
        new HotelBookingApp(hotelService).run();
    }

    private void run() {
        System.out.println("=================================================");
        System.out.println("      GRAND JAVA HOTEL - BOOKING MANAGEMENT");
        System.out.println("=================================================");

        boolean running = true;
        while (running) {
            printMenu();
            switch (readInt("Enter your choice: ")) {
                case 1: viewAllRooms(); break;
                case 2: searchAndBook(); break;
                case 3: viewBookingDetails(); break;
                case 4: cancelBooking(); break;
                case 5: viewAllBookings(); break;
                case 6: findBookingsByEmail(); break;
                case 0: running = false; System.out.println("Thank you for using Grand Java Hotel. Goodbye!"); break;
                default: System.out.println("Invalid option, please try again.\n");
            }
        }
        scanner.close();
    }

    private void printMenu() {
        System.out.println("\n----------------- MAIN MENU -----------------");
        System.out.println("1. View all rooms & categories");
        System.out.println("2. Search available rooms & book");
        System.out.println("3. View booking details by reservation ID");
        System.out.println("4. Cancel a reservation");
        System.out.println("5. View all bookings (admin view)");
        System.out.println("6. Find my bookings by email");
        System.out.println("0. Exit");
    }

    // ---------------- Menu actions ----------------

    private void viewAllRooms() {
        System.out.println("\n---- Room Categories ----");
        for (RoomCategory c : RoomCategory.values()) {
            System.out.printf("%-10s $%.2f/night - %s%n", c.getDisplayName(), c.getBasePrice(), c.getDescription());
        }
        System.out.println("\n---- All Rooms ----");
        System.out.printf("%-8s %-10s %-12s %s%n", "src.Room", "Category", "Price/Night", "Status");
        System.out.println("---------------------------------------------");
        for (Room room : hotelService.getAllRooms()) {
            System.out.printf("%-8s %-10s $%-11.2f %s%n",
                    room.getRoomNumber(), room.getCategory().getDisplayName(),
                    room.getPricePerNight(), room.isInService() ? "In Service" : "Out of Service");
        }
        System.out.println();
    }

    private void searchAndBook() {
        System.out.println("\n---- Search Available Rooms ----");
        RoomCategory category = readOptionalCategory();
        LocalDate checkIn = readDate("Check-in date (YYYY-MM-DD): ");
        LocalDate checkOut = readDate("Check-out date (YYYY-MM-DD): ");

        List<Room> available;
        try {
            available = hotelService.searchAvailableRooms(category, checkIn, checkOut);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage() + "\n");
            return;
        }

        if (available.isEmpty()) {
            System.out.println("No rooms available for those dates/category.\n");
            return;
        }

        long nights = java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
        System.out.println("\nAvailable rooms (" + nights + " night(s)):");
        System.out.printf("%-8s %-10s %-12s %-10s%n", "src.Room", "Category", "Price/Night", "Total");
        for (Room r : available) {
            System.out.printf("%-8s %-10s $%-11.2f $%-9.2f%n",
                    r.getRoomNumber(), r.getCategory().getDisplayName(),
                    r.getPricePerNight(), r.getPricePerNight() * nights);
        }

        System.out.print("\nEnter room number to book (or blank to cancel): ");
        String roomNumber = scanner.nextLine().trim();
        if (roomNumber.isEmpty()) {
            System.out.println("Booking cancelled.\n");
            return;
        }

        Room chosen = available.stream()
                .filter(r -> r.getRoomNumber().equalsIgnoreCase(roomNumber))
                .findFirst().orElse(null);
        if (chosen == null) {
            System.out.println("That room isn't in the available list.\n");
            return;
        }

        bookRoomFlow(chosen, checkIn, checkOut);
    }

    private void bookRoomFlow(Room room, LocalDate checkIn, LocalDate checkOut) {
        System.out.println("\n---- Guest Details ----");
        System.out.print("Full name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Phone: ");
        String phone = scanner.nextLine().trim();
        Guest guest = new Guest(name, email, phone);

        System.out.println("\n---- Simulated Payment ----");
        System.out.print("Card number (13-19 digits): ");
        String card = scanner.nextLine().trim();
        System.out.print("CVV: ");
        String cvv = scanner.nextLine().trim();

        HotelService.BookingResult result = hotelService.bookRoom(room, guest, checkIn, checkOut, card, cvv);

        System.out.println();
        if (result.success) {
            System.out.println("BOOKING CONFIRMED!");
            System.out.println("-------------------");
            System.out.println(result.reservation.toDetailedString());
        } else {
            System.out.println("BOOKING FAILED: " + result.message);
        }
        System.out.println();
    }

    private void viewBookingDetails() {
        System.out.print("\nEnter reservation ID: ");
        String id = scanner.nextLine().trim();
        Reservation reservation = hotelService.findReservation(id);
        if (reservation == null) {
            System.out.println("No reservation found with ID " + id + "\n");
            return;
        }
        System.out.println("\n" + reservation.toDetailedString() + "\n");
    }

    private void cancelBooking() {
        System.out.print("\nEnter reservation ID to cancel: ");
        String id = scanner.nextLine().trim();
        HotelService.BookingResult result = hotelService.cancelReservation(id);
        System.out.println((result.success ? "" : "Error: ") + result.message + "\n");
        if (result.success && result.reservation != null) {
            System.out.println(result.reservation.toDetailedString() + "\n");
        }
    }

    private void viewAllBookings() {
        List<Reservation> all = hotelService.getAllReservations();
        if (all.isEmpty()) {
            System.out.println("\nNo bookings yet.\n");
            return;
        }
        System.out.println("\n---- All Bookings ----");
        for (Reservation r : all) {
            System.out.println(r);
        }
        System.out.println();
    }

    private void findBookingsByEmail() {
        System.out.print("\nEnter guest email: ");
        String email = scanner.nextLine().trim();
        List<Reservation> matches = hotelService.findReservationsByEmail(email);
        if (matches.isEmpty()) {
            System.out.println("No bookings found for " + email + "\n");
            return;
        }
        System.out.println("\n---- Bookings for " + email + " ----");
        for (Reservation r : matches) {
            System.out.println(r);
        }
        System.out.println();
    }

    // ---------------- Input helpers ----------------

    private int readInt(String prompt) {
        System.out.print(prompt);
        while (true) {
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid whole number: ");
            }
        }
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return LocalDate.parse(line, DATE_FMT);
            } catch (DateTimeParseException e) {
                System.out.println("Please use format YYYY-MM-DD.");
            }
        }
    }

    private RoomCategory readOptionalCategory() {
        System.out.print("Category (Standard/Deluxe/Suite, blank for any): ");
        String line = scanner.nextLine().trim();
        if (line.isEmpty()) return null;
        RoomCategory category = RoomCategory.fromString(line);
        if (category == null) {
            System.out.println("Unrecognized category, showing all categories instead.");
        }
        return category;
    }
}
