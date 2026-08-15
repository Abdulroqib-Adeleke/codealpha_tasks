package task_3.src;

import java.time.LocalDate;

/**
 * Reservation
 * -----------
 * Represents one booking: which guest, which room, for which date range,
 * along with its current status and payment status.
 */
public class Reservation {

    public enum Status {
        CONFIRMED, CANCELLED
    }

    public enum PaymentStatus {
        PENDING, PAID, FAILED, REFUNDED
    }

    private final String reservationId;
    private final Guest guest;
    private final Room room;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final double totalAmount;
    private Status status;
    private PaymentStatus paymentStatus;
    private String transactionId;

    public Reservation(String reservationId, Guest guest, Room room,
                        LocalDate checkIn, LocalDate checkOut, double totalAmount,
                        Status status, PaymentStatus paymentStatus, String transactionId) {
        this.reservationId = reservationId;
        this.guest = guest;
        this.room = room;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.totalAmount = totalAmount;
        this.status = status;
        this.paymentStatus = paymentStatus;
        this.transactionId = transactionId;
    }

    public long getNights() {
        return java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    /** Whether this reservation's date range overlaps another [otherIn, otherOut) range. */
    public boolean overlaps(LocalDate otherIn, LocalDate otherOut) {
        return checkIn.isBefore(otherOut) && otherIn.isBefore(checkOut);
    }

    public String getReservationId() {
        return reservationId;
    }

    public Guest getGuest() {
        return guest;
    }

    public Room getRoom() {
        return room;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    /** Multi-line human-readable booking summary. */
    public String toDetailedString() {
        return String.join("\n",
                "src.Reservation ID : " + reservationId,
                "src.Guest          : " + guest,
                "src.Room           : " + room,
                "Check-in       : " + checkIn,
                "Check-out      : " + checkOut,
                "Nights         : " + getNights(),
                String.format("Total Amount   : $%.2f", totalAmount),
                "Status         : " + status,
                "Payment Status : " + paymentStatus,
                "Transaction ID : " + (transactionId == null ? "-" : transactionId)
        );
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | src.Room %s | %s -> %s | $%.2f | %s/%s",
                reservationId, guest.getName(), room.getRoomNumber(),
                checkIn, checkOut, totalAmount, status, paymentStatus);
    }
}
