import java.util.*;

// Reservation Model
class Reservation {
    String reservationId;
    String guestName;
    String roomType;

    Reservation(String reservationId, String guestName, String roomType) {
        this.reservationId = reservationId;
        this.guestName = guestName;
        this.roomType = roomType;
    }

    void display() {
        System.out.println("Reservation ID: " + reservationId +
                " | Guest: " + guestName +
                " | Room: " + roomType);
    }
}

// Booking History (Stores data)
class BookingHistory {

    private List<Reservation> history;

    BookingHistory() {
        history = new ArrayList<>();
    }

    void addReservation(Reservation r) {
        history.add(r);
    }

    List<Reservation> getAllReservations() {
        return history;
    }
}

// Reporting Service (Read-only)
class BookingReportService {

    void showAllBookings(List<Reservation> history) {

        System.out.println("\n===== Booking History =====");

        if (history.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }

        for (Reservation r : history) {
            r.display();
        }
    }

    void generateSummary(List<Reservation> history) {

        System.out.println("\n===== Booking Summary Report =====");

        HashMap<String, Integer> summary = new HashMap<>();

        for (Reservation r : history) {
            summary.put(r.roomType,
                    summary.getOrDefault(r.roomType, 0) + 1);
        }

        for (String type : summary.keySet()) {
            System.out.println(type + " booked: " + summary.get(type));
        }
    }
}

// MAIN CLASS
public class UseCase8BookingHistory {

    public static void main(String[] args) {

        System.out.println("===== Book My Stay App v8.0 =====");

        BookingHistory history = new BookingHistory();
        BookingReportService reportService = new BookingReportService();

        // Simulating confirmed bookings
        Reservation r1 = new Reservation("RES101", "Alice", "Single Room");
        Reservation r2 = new Reservation("RES102", "Bob", "Double Room");
        Reservation r3 = new Reservation("RES103", "Charlie", "Single Room");

        // Add to history
        history.addReservation(r1);
        history.addReservation(r2);
        history.addReservation(r3);

        // Admin views booking history
        reportService.showAllBookings(history.getAllReservations());

        // Admin generates report
        reportService.generateSummary(history.getAllReservations());
    }
}