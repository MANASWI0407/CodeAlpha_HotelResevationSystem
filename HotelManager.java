package hotel;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

public class HotelManager {
    private static final String DATA_DIR = "data";
    private static final String ROOMS_FILE = DATA_DIR + "/rooms.csv";
    private static final String BOOKINGS_FILE = DATA_DIR + "/bookings.csv";

    private final List<Room> rooms = new ArrayList<>();
    private final List<Reservation> reservations = new ArrayList<>();

    public HotelManager() {
        ensureDataDirectory();
        loadRooms();
        loadReservations();
    }

    private void ensureDataDirectory() {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
        } catch (IOException e) {
            System.err.println("Could not create data directory: " + e.getMessage());
        }
    }

    private void loadRooms() {
        rooms.clear();
        File file = new File(ROOMS_FILE);
        if (!file.exists()) {
            seedDefaultRooms();
            saveRooms();
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            boolean header = true;
            while ((line = br.readLine()) != null) {
                if (header) { header = false; continue; }
                if (line.trim().isEmpty()) continue;
                Room r = Room.fromCsvRow(line);
                if (r != null) rooms.add(r);
            }
        } catch (IOException e) {
            System.err.println("Error loading rooms: " + e.getMessage());
        }
    }

    private void seedDefaultRooms() {
        // Standard Rooms (Floor 1)
        rooms.add(new Room("101", "Standard", 2500.0, true));
        rooms.add(new Room("102", "Standard", 2500.0, true));
        rooms.add(new Room("103", "Standard", 2800.0, true));
        rooms.add(new Room("104", "Standard", 2800.0, true));
        // Deluxe Rooms (Floor 2)
        rooms.add(new Room("201", "Deluxe", 4500.0, true));
        rooms.add(new Room("202", "Deluxe", 4500.0, true));
        rooms.add(new Room("203", "Deluxe", 5000.0, true));
        // Suites (Floor 3)
        rooms.add(new Room("301", "Suite", 8500.0, true));
        rooms.add(new Room("302", "Suite", 9500.0, true));
    }

    public void saveRooms() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ROOMS_FILE))) {
            pw.println("roomNumber,category,pricePerNight,available");
            for (Room r : rooms) {
                pw.println(r.toCsvRow());
            }
        } catch (IOException e) {
            System.err.println("Error saving rooms: " + e.getMessage());
        }
    }

    private void loadReservations() {
        reservations.clear();
        File file = new File(BOOKINGS_FILE);
        if (!file.exists()) {
            saveReservations();
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            boolean header = true;
            while ((line = br.readLine()) != null) {
                if (header) { header = false; continue; }
                if (line.trim().isEmpty()) continue;
                Reservation res = Reservation.fromCsvRow(line);
                if (res != null) reservations.add(res);
            }
        } catch (IOException e) {
            System.err.println("Error loading reservations: " + e.getMessage());
        }
    }

    public void saveReservations() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(BOOKINGS_FILE))) {
            pw.println("bookingId,guestName,guestContact,roomNumber,category,nights,totalAmount,paymentMethod,paymentStatus,bookingDate");
            for (Reservation res : reservations) {
                pw.println(res.toCsvRow());
            }
        } catch (IOException e) {
            System.err.println("Error saving reservations: " + e.getMessage());
        }
    }

    public List<Room> getAllRooms() {
        return new ArrayList<>(rooms);
    }

    public List<Room> searchRooms(String categoryFilter, boolean onlyAvailable) {
        List<Room> result = new ArrayList<>();
        for (Room r : rooms) {
            boolean matchesCategory = categoryFilter.equalsIgnoreCase("All")
                    || r.getCategory().equalsIgnoreCase(categoryFilter);
            boolean matchesAvailability = !onlyAvailable || r.isAvailable();
            if (matchesCategory && matchesAvailability) {
                result.add(r);
            }
        }
        return result;
    }

    public Room findRoomByNumber(String roomNumber) {
        for (Room r : rooms) {
            if (r.getRoomNumber().equalsIgnoreCase(roomNumber)) {
                return r;
            }
        }
        return null;
    }

    public Reservation bookRoom(String guestName, String guestContact, String roomNumber,
                                int nights, String paymentMethod) {
        Room room = findRoomByNumber(roomNumber);
        if (room == null || !room.isAvailable() || nights <= 0) {
            return null;
        }

        String bookingId = "BK-" + (1000 + reservations.size() + new Random().nextInt(900));
        double totalAmount = room.getPricePerNight() * nights;
        String today = LocalDate.now().toString();

        Reservation reservation = new Reservation(
                bookingId,
                guestName.trim(),
                guestContact.trim(),
                room.getRoomNumber(),
                room.getCategory(),
                nights,
                totalAmount,
                paymentMethod,
                "PAID (Simulated)",
                today
        );

        room.setAvailable(false);
        reservations.add(reservation);
        saveRooms();
        saveReservations();
        return reservation;
    }

    public boolean cancelReservation(String bookingId) {
        Reservation target = null;
        for (Reservation res : reservations) {
            if (res.getBookingId().equalsIgnoreCase(bookingId)) {
                target = res;
                break;
            }
        }
        if (target == null) return false;

        Room room = findRoomByNumber(target.getRoomNumber());
        if (room != null) {
            room.setAvailable(true);
        }
        reservations.remove(target);
        saveRooms();
        saveReservations();
        return true;
    }

    public List<Reservation> getAllReservations() {
        return new ArrayList<>(reservations);
    }

    public int getTotalRoomsCount() {
        return rooms.size();
    }

    public int getAvailableRoomsCount() {
        int count = 0;
        for (Room r : rooms) {
            if (r.isAvailable()) count++;
        }
        return count;
    }

    public double getTotalRevenue() {
        double total = 0;
        for (Reservation res : reservations) {
            total += res.getTotalAmount();
        }
        return total;
    }
}