import java.util.*;

class InventoryService {

    private HashMap<String, Integer> inventory;

    InventoryService() {
        inventory = new HashMap<>();
        inventory.put("Single Room", 1);
        inventory.put("Double Room", 1);
        inventory.put("Suite Room", 1);
    }

    int getAvailability(String roomType) {
        return inventory.getOrDefault(roomType, 0);
    }

    void decrement(String roomType) {
        inventory.put(roomType, inventory.get(roomType) - 1);
    }

    void increment(String roomType) {
        inventory.put(roomType, inventory.get(roomType) + 1);
    }

    void displayInventory() {
        System.out.println("\nCurrent Inventory:");
        for (String type : inventory.keySet()) {
            System.out.println(type + " : " + inventory.get(type));
        }
    }
}

class BookingService {

    private InventoryService inventory;
    private Map<String, String> reservations; // reservationId -> roomType
    private Map<String, String> allocatedRooms; // reservationId -> roomId
    private Set<String> usedRoomIds;
    private Stack<String> rollbackStack;

    BookingService(InventoryService inventory) {
        this.inventory = inventory;
        reservations = new HashMap<>();
        allocatedRooms = new HashMap<>();
        usedRoomIds = new HashSet<>();
        rollbackStack = new Stack<>();
    }

    String bookRoom(String guestName, String roomType) {

        if (inventory.getAvailability(roomType) <= 0) {
            System.out.println("No rooms available for " + roomType);
            return null;
        }

        String reservationId = "RES" + (int)(Math.random() * 1000);

        String roomId;
        do {
            roomId = roomType.replace(" ", "") + "-" + (int)(Math.random() * 1000);
        } while (usedRoomIds.contains(roomId));

        usedRoomIds.add(roomId);

        reservations.put(reservationId, roomType);
        allocatedRooms.put(reservationId, roomId);

        inventory.decrement(roomType);

        System.out.println("Booking Confirmed: " + reservationId +
                " | Room: " + roomId + " | Guest: " + guestName);

        return reservationId;
    }

    void cancelBooking(String reservationId) {

        if (!reservations.containsKey(reservationId)) {
            System.out.println("Invalid or already cancelled reservation: " + reservationId);
            return;
        }

        String roomType = reservations.get(reservationId);
        String roomId = allocatedRooms.get(reservationId);

        rollbackStack.push(roomId);

        inventory.increment(roomType);

        reservations.remove(reservationId);
        allocatedRooms.remove(reservationId);
        usedRoomIds.remove(roomId);

        System.out.println("Booking Cancelled: " + reservationId +
                " | Released Room ID: " + roomId);
    }

    void displayRollbackStack() {
        System.out.println("\nRollback Stack (Recently Cancelled Rooms): " + rollbackStack);
    }
}

public class Main {

    public static void main(String[] args) {

        System.out.println("===== Book My Stay App v10.0 =====");

        InventoryService inventory = new InventoryService();
        BookingService bookingService = new BookingService(inventory);

        String r1 = bookingService.bookRoom("Alice", "Single Room");
        String r2 = bookingService.bookRoom("Bob", "Double Room");

        inventory.displayInventory();

        bookingService.cancelBooking(r1);

        inventory.displayInventory();

        bookingService.displayRollbackStack();

        bookingService.cancelBooking(r1); // invalid case
    }
}