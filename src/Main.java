import java.util.*;

// Custom Exception
class InvalidBookingException extends Exception {
    InvalidBookingException(String message) {
        super(message);
    }
}

// Inventory Service
class InventoryService {

    private HashMap<String, Integer> inventory;

    InventoryService() {
        inventory = new HashMap<>();
        inventory.put("Single Room", 2);
        inventory.put("Double Room", 1);
        inventory.put("Suite Room", 0);
    }

    boolean isValidRoomType(String roomType) {
        return inventory.containsKey(roomType);
    }

    int getAvailability(String roomType) {
        return inventory.getOrDefault(roomType, 0);
    }

    void bookRoom(String roomType) throws InvalidBookingException {

        if (!isValidRoomType(roomType)) {
            throw new InvalidBookingException("Invalid room type: " + roomType);
        }

        int available = inventory.get(roomType);

        if (available <= 0) {
            throw new InvalidBookingException("No rooms available for: " + roomType);
        }

        // Safe update
        inventory.put(roomType, available - 1);
    }

    void displayInventory() {
        System.out.println("\nCurrent Inventory:");
        for (String type : inventory.keySet()) {
            System.out.println(type + " : " + inventory.get(type));
        }
    }
}

// Booking Service with Validation
class BookingService {

    private InventoryService inventory;

    BookingService(InventoryService inventory) {
        this.inventory = inventory;
    }

    void createBooking(String guestName, String roomType) {

        try {
            // Fail-fast validation
            if (guestName == null || guestName.isEmpty()) {
                throw new InvalidBookingException("Guest name cannot be empty");
            }

            inventory.bookRoom(roomType);

            System.out.println("Booking successful for " + guestName +
                    " (" + roomType + ")");

        } catch (InvalidBookingException e) {
            System.out.println("Booking Failed: " + e.getMessage());
        }
    }
}

// MAIN CLASS
public class Main {

    public static void main(String[] args) {

        System.out.println("===== Book My Stay App v9.0 =====");

        InventoryService inventory = new InventoryService();
        BookingService bookingService = new BookingService(inventory);

        // Valid booking
        bookingService.createBooking("Alice", "Single Room");

        // Invalid room type
        bookingService.createBooking("Bob", "Luxury Room");

        // No availability
        bookingService.createBooking("Charlie", "Suite Room");

        // Empty guest name
        bookingService.createBooking("", "Double Room");

        inventory.displayInventory();
    }
}