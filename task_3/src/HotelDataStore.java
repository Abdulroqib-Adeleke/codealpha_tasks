package task_3.src;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

/**
 * HotelDataStore
 * --------------
 * The persistence layer. Rooms and reservations are stored as CSV files
 * on disk (rooms.csv, reservations.csv), which act as a lightweight
 * flat-file "database". This class is responsible for ALL file I/O —
 * nothing else in the system reads or writes these files directly.
 *
 * Swapping this out for a real JDBC-backed implementation later would
 * only require changing this one class, since src.HotelService only talks
 * to the load/save methods below.
 */
public class HotelDataStore {

    private final String roomsFile;
    private final String reservationsFile;
    private static final String CSV_DELIM = ",";

    public HotelDataStore(String roomsFile, String reservationsFile) {
        this.roomsFile = roomsFile;
        this.reservationsFile = reservationsFile;
    }

    // ---------------- Rooms ----------------

    public List<Room> loadRooms() {
        ensureRoomsFileExists();
        List<Room> rooms = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(roomsFile))) {
            String line;
            boolean first = true;
            while ((line = reader.readLine()) != null) {
                if (first) { first = false; continue; } // skip header
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(CSV_DELIM);
                RoomCategory category = RoomCategory.valueOf(p[1]);
                rooms.add(new Room(p[0], category, Double.parseDouble(p[2]), Boolean.parseBoolean(p[3])));
            }
        } catch (IOException e) {
            System.err.println("Warning: could not read " + roomsFile + " (" + e.getMessage() + ")");
        }
        return rooms;
    }

    public void saveRooms(List<Room> rooms) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(roomsFile))) {
            writer.write("roomNumber,category,pricePerNight,inService");
            writer.newLine();
            for (Room r : rooms) {
                writer.write(String.join(CSV_DELIM,
                        r.getRoomNumber(),
                        r.getCategory().name(),
                        String.valueOf(r.getPricePerNight()),
                        String.valueOf(r.isInService())));
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Warning: could not save " + roomsFile + " (" + e.getMessage() + ")");
        }
    }

    private void ensureRoomsFileExists() {
        if (Files.exists(Paths.get(roomsFile))) return;
        List<Room> defaults = new ArrayList<>();
        for (int i = 1; i <= 6; i++) defaults.add(new Room("10" + i, RoomCategory.STANDARD, RoomCategory.STANDARD.getBasePrice(), true));
        for (int i = 1; i <= 5; i++) defaults.add(new Room("20" + i, RoomCategory.DELUXE, RoomCategory.DELUXE.getBasePrice(), true));
        for (int i = 1; i <= 4; i++) defaults.add(new Room("30" + i, RoomCategory.SUITE, RoomCategory.SUITE.getBasePrice(), true));
        saveRooms(defaults);
    }

    // ---------------- Reservations ----------------

    public List<Reservation> loadReservations(Map<String, Room> roomsByNumber) {
        List<Reservation> reservations = new ArrayList<>();
        if (!Files.exists(Paths.get(reservationsFile))) return reservations;

        try (BufferedReader reader = new BufferedReader(new FileReader(reservationsFile))) {
            String line;
            boolean first = true;
            while ((line = reader.readLine()) != null) {
                if (first) { first = false; continue; } // skip header
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(CSV_DELIM, -1);

                String reservationId = p[0];
                Guest guest = new Guest(p[1], p[2], p[3]);
                Room room = roomsByNumber.get(p[4]);
                LocalDate checkIn = LocalDate.parse(p[5]);
                LocalDate checkOut = LocalDate.parse(p[6]);
                double totalAmount = Double.parseDouble(p[7]);
                Reservation.Status status = Reservation.Status.valueOf(p[8]);
                Reservation.PaymentStatus paymentStatus = Reservation.PaymentStatus.valueOf(p[9]);
                String transactionId = p[10].isEmpty() ? null : p[10];

                if (room == null) continue; // skip orphaned rows (room deleted)
                reservations.add(new Reservation(reservationId, guest, room, checkIn, checkOut,
                        totalAmount, status, paymentStatus, transactionId));
            }
        } catch (IOException e) {
            System.err.println("Warning: could not read " + reservationsFile + " (" + e.getMessage() + ")");
        }
        return reservations;
    }

    public void saveReservations(List<Reservation> reservations) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(reservationsFile))) {
            writer.write("reservationId,guestName,guestEmail,guestPhone,roomNumber,checkIn,checkOut,totalAmount,status,paymentStatus,transactionId");
            writer.newLine();
            for (Reservation r : reservations) {
                writer.write(String.join(CSV_DELIM,
                        r.getReservationId(),
                        r.getGuest().getName(),
                        r.getGuest().getEmail(),
                        r.getGuest().getPhone(),
                        r.getRoom().getRoomNumber(),
                        r.getCheckIn().toString(),
                        r.getCheckOut().toString(),
                        String.valueOf(r.getTotalAmount()),
                        r.getStatus().name(),
                        r.getPaymentStatus().name(),
                        r.getTransactionId() == null ? "" : r.getTransactionId()));
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Warning: could not save " + reservationsFile + " (" + e.getMessage() + ")");
        }
    }
}
