package hotel;

public class Room {
    private final String roomNumber;
    private final String category; // Standard, Deluxe, Suite
    private final double pricePerNight;
    private boolean available;

    public Room(String roomNumber, String category, double pricePerNight, boolean available) {
        this.roomNumber = roomNumber;
        this.category = category;
        this.pricePerNight = pricePerNight;
        this.available = available;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public String getCategory() {
        return category;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public String toCsvRow() {
        return roomNumber + "," + category + "," + pricePerNight + "," + available;
    }

    public static Room fromCsvRow(String line) {
        String[] parts = line.split(",");
        if (parts.length < 4) return null;
        return new Room(
                parts[0].trim(),
                parts[1].trim(),
                Double.parseDouble(parts[2].trim()),
                Boolean.parseBoolean(parts[3].trim())
        );
    }
}