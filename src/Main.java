import java.util.*;

class Reservation {
    String guestName;
    String roomType;

    Reservation(String guestName, String roomType) {
        this.guestName = guestName;
        this.roomType = roomType;
    }
}

class BookingRequestQueue {

    private Queue<Reservation> requestQueue;

    BookingRequestQueue() {
        requestQueue = new LinkedList<>();
    }

    void addRequest(Reservation r) {
        requestQueue.add(r);
    }

    Reservation getNextRequest() {
        return requestQueue.poll();
    }

    boolean hasRequests() {
        return !requestQueue.isEmpty();
    }
}

class InventoryService {

    private HashMap<String, Integer> inventory;

    InventoryService() {
        inventory = new HashMap<>();
        inventory.put("Single Room", 2);
        inventory.put("Double Room", 2);
        inventory.put("Suite Room", 1);
    }

    int getAvailability(String roomType) {
        return inventory.getOrDefault(roomType, 0);
    }

    void decrementRoom(String roomType) {
        inventory.put(roomType, inventory.get(roomType) - 1);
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
    private Set<String> allocatedRoomIds;
    private HashMap<String, Set<String>> roomAllocations;

    BookingService(InventoryService inventory) {
        this.inventory = inventory;
        allocatedRoomIds = new HashSet<>();
        roomAllocations = new HashMap<>();
    }

    void processReservation(Reservation r) {

        int available = inventory.getAvailability(r.roomType);

        if (available <= 0) {
            System.out.println("No rooms available for " + r.roomType + " (Guest: " + r.guestName + ")");
            return;
        }

        String roomId;
        do {
            roomId = r.roomType.replace(" ", "") + "-" + (int)(Math.random() * 1000);
        } while (allocatedRoomIds.contains(roomId));

        allocatedRoomIds.add(roomId);

        roomAllocations.putIfAbsent(r.roomType, new HashSet<>());
        roomAllocations.get(r.roomType).add(roomId);

        inventory.decrementRoom(r.roomType);

        System.out.println("Reservation confirmed for " + r.guestName);
        System.out.println("Room Type: " + r.roomType + " | Assigned Room ID: " + roomId);
    }
}

public class Main {

    public static void main(String[] args) {

        System.out.println("===== Book My Stay App v6.0 =====");

        BookingRequestQueue queue = new BookingRequestQueue();

        queue.addRequest(new Reservation("Alice", "Single Room"));
        queue.addRequest(new Reservation("Bob", "Double Room"));
        queue.addRequest(new Reservation("Charlie", "Suite Room"));
        queue.addRequest(new Reservation("David", "Single Room"));

        InventoryService inventory = new InventoryService();
        BookingService bookingService = new BookingService(inventory);

        while (queue.hasRequests()) {
            Reservation r = queue.getNextRequest();
            bookingService.processReservation(r);
        }

        inventory.displayInventory();
    }
}