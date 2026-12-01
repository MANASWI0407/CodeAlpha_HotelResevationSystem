package hotel;

public class Reservation {
    private final String bookingId;
    private final String guestName;
    private final String guestContact;
    private final String roomNumber;
    private final String category;
    private final int nights;
    private final double totalAmount;
    private final String paymentMethod;
    private final String paymentStatus;
    private final String bookingDate;

    public Reservation(String bookingId, String guestName, String guestContact,
                       String roomNumber, String category, int nights,
                       double totalAmount, String paymentMethod,
                       String paymentStatus, String bookingDate) {
        this.bookingId = bookingId;
        this.guestName = guestName;
        this.guestContact = guestContact;
        this.roomNumber = roomNumber;
        this.category = category;
        this.nights = nights;
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.bookingDate = bookingDate;
    }

    public String getBookingId() { return bookingId; }
    public String getGuestName() { return guestName; }
    public String getGuestContact() { return guestContact; }
    public String getRoomNumber() { return roomNumber; }
    public String getCategory() { return category; }
    public int getNights() { return nights; }
    public double getTotalAmount() { return totalAmount; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getPaymentStatus() { return paymentStatus; }
    public String getBookingDate() { return bookingDate; }

    public String toCsvRow() {
        // Replace commas in user-entered fields to prevent CSV corruption
        String safeName = guestName.replace(",", " ");
        String safeContact = guestContact.replace(",", " ");
        return String.join(",",
                bookingId,
                safeName,
                safeContact,
                roomNumber,
                category,
                String.valueOf(nights),
                String.valueOf(totalAmount),
                paymentMethod,
                paymentStatus,
                bookingDate
        );
    }

    public static Reservation fromCsvRow(String line) {
        String[] parts = line.split(",");
        if (parts.length < 10) return null;
        return new Reservation(
                parts[0].trim(),
                parts[1].trim(),
                parts[2].trim(),
                parts[3].trim(),
                parts[4].trim(),
                Integer.parseInt(parts[5].trim()),
                Double.parseDouble(parts[6].trim()),
                parts[7].trim(),
                parts[8].trim(),
                parts[9].trim()
        );
    }
}
