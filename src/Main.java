import java.io.*;
import java.util.*;

// Reservation (Serializable)
class Reservation implements Serializable {
    String reservationId;
    String guestName;
    String roomType;

    Reservation(String reservationId, String guestName, String roomType) {
        this.reservationId = reservationId;
        this.guestName = guestName;
        this.roomType = roomType;
    }

    void display() {
        System.out.println(reservationId + " | " + guestName + " | " + roomType);
    }
}

// Inventory (Serializable)
class InventoryService implements Serializable {

    private HashMap<String, Integer> inventory;

    InventoryService() {
        inventory = new HashMap<>();
        inventory.put("Single Room", 2);
        inventory.put("Double Room", 2);
        inventory.put("Suite Room", 1);
    }

    HashMap<String, Integer> getInventory() {
        return inventory;
    }

    void setInventory(HashMap<String, Integer> inventory) {
        this.inventory = inventory;
    }

    void displayInventory() {
        System.out.println("\nInventory State:");
        for (String type : inventory.keySet()) {
            System.out.println(type + " : " + inventory.get(type));
        }
    }
}

// Booking History (Serializable)
class BookingHistory implements Serializable {

    private List<Reservation> history;

    BookingHistory() {
        history = new ArrayList<>();
    }

    void addReservation(Reservation r) {
        history.add(r);
    }

    List<Reservation> getHistory() {
        return history;
    }

    void display() {
        System.out.println("\nBooking History:");
        for (Reservation r : history) {
            r.display();
        }
    }
}

// Persistence Service
class PersistenceService {

    private static final String FILE_NAME = "booking_data.ser";

    // SAVE (Serialization)
    void save(InventoryService inventory, BookingHistory history) {

        try (ObjectOutputStream out =
                     new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {

            out.writeObject(inventory);
            out.writeObject(history);

            System.out.println("\nData saved successfully!");

        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    // LOAD (Deserialization)
    Object[] load() {

        try (ObjectInputStream in =
                     new ObjectInputStream(new FileInputStream(FILE_NAME))) {

            InventoryService inventory = (InventoryService) in.readObject();
            BookingHistory history = (BookingHistory) in.readObject();

            System.out.println("\nData loaded successfully!");

            return new Object[]{inventory, history};

        } catch (FileNotFoundException e) {
            System.out.println("\nNo previous data found. Starting fresh.");
        } catch (Exception e) {
            System.out.println("\nError loading data. Starting with safe defaults.");
        }

        return null;
    }
}

// MAIN CLASS
public class Main {

    public static void main(String[] args) {

        System.out.println("===== Book My Stay App v12.0 =====");

        PersistenceService persistence = new PersistenceService();

        InventoryService inventory;
        BookingHistory history;

        // LOAD EXISTING DATA
        Object[] data = persistence.load();

        if (data != null) {
            inventory = (InventoryService) data[0];
            history = (BookingHistory) data[1];
        } else {
            inventory = new InventoryService();
            history = new BookingHistory();
        }

        // Simulate new booking
        Reservation r1 = new Reservation("RES201", "Alice", "Single Room");
        history.addReservation(r1);

        // Display current state
        inventory.displayInventory();
        history.display();

        // SAVE before shutdown
        persistence.save(inventory, history);
    }
}