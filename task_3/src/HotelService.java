package task_3.src;

import java.time.LocalDate;
import java.util.*;

/**
 * HotelService
 * ------------
 * The business-logic layer that sits between the console UI and the
 * src.HotelDataStore. Handles:
 *   - Searching rooms by category and date-range availability
 *   - Booking a room (with simulated payment)
 *   - Cancelling a reservation (with simulated refund)
 *   - Looking up reservation / booking details
 *
 * Every mutation is immediately persisted through src.HotelDataStore, so the
 * in-memory state and the on-disk "database" never drift apart.
 */
public class HotelService {

    private final HotelDataStore dataStore;
    private final PaymentSimulator paymentSimulator;

    private final List<Room> rooms;
    private final List<Reservation> reservations;

    public HotelService(HotelDataStore dataStore, PaymentSimulator paymentSimulator) {
        this.dataStore = dataStore;
        this.paymentSimulator = paymentSimulator;

        this.rooms = dataStore.loadRooms();
        Map<String, Room> roomsByNumber = new HashMap<>();
        for (Room r : rooms) roomsByNumber.put(r.getRoomNumber(), r);
        this.reservations = dataStore.loadReservations(roomsByNumber);
    }

    // ---------------- Search ----------------

    /** List all rooms, optionally filtered by category, that are free for the given date range. */
    public List<Room> searchAvailableRooms(RoomCategory categoryFilter, LocalDate checkIn, LocalDate checkOut) {
        validateDateRange(checkIn, checkOut);
        List<Room> results = new ArrayList<>();
        for (Room room : rooms) {
            if (!room.isInService()) continue;
            if (categoryFilter != null && room.getCategory() != categoryFilter) continue;
            if (isRoomAvailable(room, checkIn, checkOut, null)) {
                results.add(room);
            }
        }
        results.sort(Comparator.comparing(Room::getRoomNumber));
        return results;
    }

    public List<Room> getAllRooms() {
        return Collections.unmodifiableList(rooms);
    }

    private boolean isRoomAvailable(Room room, LocalDate checkIn, LocalDate checkOut, String ignoreReservationId) {
        for (Reservation r : reservations) {
            if (r.getStatus() != Reservation.Status.CONFIRMED) continue;
            if (!r.getRoom().getRoomNumber().equals(room.getRoomNumber())) continue;
            if (ignoreReservationId != null && r.getReservationId().equals(ignoreReservationId)) continue;
            if (r.overlaps(checkIn, checkOut)) return false;
        }
        return true;
    }

    // ---------------- Booking ----------------

    public static class BookingResult {
        public final boolean success;
        public final String message;
        public final Reservation reservation;

        BookingResult(boolean success, String message, Reservation reservation) {
            this.success = success;
            this.message = message;
            this.reservation = reservation;
        }
    }

    /** Attempt to book a room, charging the simulated card for the stay total. */
    public BookingResult bookRoom(Room room, Guest guest, LocalDate checkIn, LocalDate checkOut,
                                   String cardNumber, String cvv) {
        validateDateRange(checkIn, checkOut);

        if (!room.isInService()) {
            return new BookingResult(false, "That room is currently out of service.", null);
        }
        if (!isRoomAvailable(room, checkIn, checkOut, null)) {
            return new BookingResult(false, "src.Room " + room.getRoomNumber() + " is not available for those dates.", null);
        }

        long nights = java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
        double total = nights * room.getPricePerNight();

        PaymentSimulator.PaymentResult payment = paymentSimulator.charge(cardNumber, cvv, total);

        String reservationId = generateReservationId();
        Reservation.PaymentStatus paymentStatus = payment.success
                ? Reservation.PaymentStatus.PAID
                : Reservation.PaymentStatus.FAILED;
        Reservation.Status status = payment.success
                ? Reservation.Status.CONFIRMED
                : Reservation.Status.CANCELLED; // don't hold the room if payment failed

        Reservation reservation = new Reservation(reservationId, guest, room, checkIn, checkOut,
                total, status, paymentStatus, payment.transactionId);

        if (payment.success) {
            reservations.add(reservation);
            persistReservations();
            return new BookingResult(true, payment.message, reservation);
        } else {
            return new BookingResult(false, "Booking failed: " + payment.message, reservation);
        }
    }

    // ---------------- Cancellation ----------------

    public BookingResult cancelReservation(String reservationId) {
        Reservation reservation = findReservation(reservationId);
        if (reservation == null) {
            return new BookingResult(false, "No reservation found with ID " + reservationId, null);
        }
        if (reservation.getStatus() == Reservation.Status.CANCELLED) {
            return new BookingResult(false, "src.Reservation " + reservationId + " is already cancelled.", reservation);
        }

        reservation.setStatus(Reservation.Status.CANCELLED);

        if (reservation.getPaymentStatus() == Reservation.PaymentStatus.PAID) {
            PaymentSimulator.PaymentResult refund = paymentSimulator.refund(
                    reservation.getTransactionId(), reservation.getTotalAmount());
            if (refund.success) {
                reservation.setPaymentStatus(Reservation.PaymentStatus.REFUNDED);
            }
        }

        persistReservations();
        return new BookingResult(true, "src.Reservation " + reservationId + " has been cancelled.", reservation);
    }

    // ---------------- Lookups ----------------

    public Reservation findReservation(String reservationId) {
        for (Reservation r : reservations) {
            if (r.getReservationId().equalsIgnoreCase(reservationId)) return r;
        }
        return null;
    }

    public List<Reservation> findReservationsByEmail(String email) {
        List<Reservation> result = new ArrayList<>();
        for (Reservation r : reservations) {
            if (r.getGuest().getEmail().equalsIgnoreCase(email)) result.add(r);
        }
        return result;
    }

    public List<Reservation> getAllReservations() {
        List<Reservation> sorted = new ArrayList<>(reservations);
        sorted.sort(Comparator.comparing(Reservation::getCheckIn));
        return sorted;
    }

    // ---------------- Helpers ----------------

    private void persistReservations() {
        dataStore.saveReservations(reservations);
    }

    private void validateDateRange(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null) {
            throw new IllegalArgumentException("Check-in and check-out dates are required.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException("Check-out date must be after check-in date.");
        }
        if (checkIn.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Check-in date cannot be in the past.");
        }
    }

    private String generateReservationId() {
        int maxNum = 0;
        for (Reservation r : reservations) {
            String id = r.getReservationId();
            if (id.startsWith("R")) {
                try {
                    int num = Integer.parseInt(id.substring(1));
                    maxNum = Math.max(maxNum, num);
                } catch (NumberFormatException ignored) {
                    // non-numeric legacy id, skip
                }
            }
        }
        return String.format("R%04d", maxNum + 1);
    }
}
