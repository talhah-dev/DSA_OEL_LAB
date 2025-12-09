import java.util.*;

class Patient {
    private String id;            
    private String name;
    private int age;
    private String ailment;
    private long addedTimestamp;  

    public Patient(String id, String name, int age, String ailment) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.ailment = ailment;
        this.addedTimestamp = System.currentTimeMillis();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getAilment() { return ailment; }
    public long getAddedTimestamp() { return addedTimestamp; }

    public void setName(String name) { this.name = name; }
    public void setAge(int age) { this.age = age; }
    public void setAilment(String ailment) { this.ailment = ailment; }

    @Override
    public String toString() {
        Date d = new Date(addedTimestamp);
        return String.format("ID: %s | Name: %s | Age: %d | Ailment: %s | Added: %s",
                id, name, age, ailment, d.toString());
    }
}

class HospitalQueue {
    private Queue<Patient> normalQueue;
    private Stack<Patient> emergencyStack;

    private long totalServed = 0;
    private long totalWaitingMillis = 0;

    public HospitalQueue() {
        normalQueue = new LinkedList<>();
        emergencyStack = new Stack<>();
    }

    // Add a patient to emergency stack or normal queue
    public void addPatient(Patient p, boolean emergency) {
        if (emergency) {
            emergencyStack.push(p);
            System.out.println("Added to Emergency Stack.");
        } else {
            normalQueue.offer(p);
            System.out.println("Added to Normal Queue.");
        }
    }

    // Serve next patient: emergency first (LIFO), then normal (FIFO)
    public Patient serveNext() {
        Patient next = null;
        if (!emergencyStack.isEmpty()) {
            next = emergencyStack.pop();
        } else if (!normalQueue.isEmpty()) {
            next = normalQueue.poll();
        }

        // Update statistics if someone was served
        if (next != null) {
            long servedAt = System.currentTimeMillis();
            long wait = servedAt - next.getAddedTimestamp();
            totalServed++;
            totalWaitingMillis += wait;
        }
        return next;
    }

    // Print current queues
    public void viewQueues() {
        System.out.println("\n--- Emergency Stack (Top -> Bottom) ---");
        if (emergencyStack.isEmpty()) {
            System.out.println("No emergency patients.");
        } else {
            for (int i = emergencyStack.size() - 1; i >= 0; i--) {
                System.out.println(emergencyStack.get(i));
            }
        }

        System.out.println("\n--- Normal Queue (Front -> Rear) ---");
        if (normalQueue.isEmpty()) {
            System.out.println("No normal patients.");
        } else {
            for (Patient p : normalQueue) {
                System.out.println(p);
            }
        }
    }

    // Search by ID
    public Patient searchById(String id) {
        for (Patient p : emergencyStack) {
            if (p.getId().equalsIgnoreCase(id)) return p;
        }
        for (Patient p : normalQueue) {
            if (p.getId().equalsIgnoreCase(id)) return p;
        }
        return null;
    }

    // Update patient (if found)
    public boolean updatePatient(String id, String name, int age, String ailment) {
        Patient p = searchById(id);
        if (p != null) {
            p.setName(name);
            p.setAge(age);
            p.setAilment(ailment);
            return true;
        }
        return false;
    }

    // Remove patient by ID
    public boolean removePatient(String id) {
        // Remove from emergency stack
        for (int i = emergencyStack.size() - 1; i >= 0; i--) {
            if (emergencyStack.get(i).getId().equalsIgnoreCase(id)) {
                emergencyStack.remove(i);
                return true;
            }
        }
        // Remove from normal queue 
        Iterator<Patient> it = normalQueue.iterator();
        while (it.hasNext()) {
            if (it.next().getId().equalsIgnoreCase(id)) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    // Stats getters
    public long getTotalServed() { return totalServed; }
    public double getAverageWaitingSeconds() {
        if (totalServed == 0) return 0.0;
        return (totalWaitingMillis / (double) totalServed) / 1000.0;
    }
    public int getEmergencyCount() { return emergencyStack.size(); }
    public int getNormalCount() { return normalQueue.size(); }
}

public class HospitalQueueApp {
    private static final Scanner scanner = new Scanner(System.in);
    private static final HospitalQueue hq = new HospitalQueue();
    private static int idCounter = 1;

    // Read an integer with validation
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid integer. Please enter a valid number.");
            }
        }
    }

    // Read a non-empty string
    private static String readString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("Input cannot be empty.");
        }
    }

    // Generate simple incremental ID: P001, P002, ...
    private static String generateId() {
        return String.format("P%03d", idCounter++);
    }

    // Add patient flow
    private static void handleAddPatient() {
        try {
            String name = readString("Enter patient name: ");
            int age = readInt("Enter age: ");
            String ailment = readString("Enter ailment/description: ");
            System.out.print("Is this an emergency? (y/n): ");
            String em = scanner.nextLine().trim().toLowerCase();
            boolean emergency = em.equals("y") || em.equals("yes");
            String id = generateId();
            Patient p = new Patient(id, name, age, ailment);
            hq.addPatient(p, emergency);
            System.out.println("Patient added with ID: " + id);
        } catch (Exception e) {
            System.out.println("Error while adding patient: " + e.getMessage());
        }
    }

    // Serve next patient flow
    private static void handleServeNext() {
        try {
            Patient served = hq.serveNext();
            if (served == null) {
                System.out.println("No patients to serve.");
            } else {
                System.out.println("Serving patient:");
                System.out.println(served);
            }
        } catch (Exception e) {
            System.out.println("Error while serving patient: " + e.getMessage());
        }
    }

    // View queues
    private static void handleViewQueues() {
        try {
            hq.viewQueues();
        } catch (Exception e) {
            System.out.println("Error while viewing queues: " + e.getMessage());
        }
    }

    // Search
    private static void handleSearch() {
        try {
            String id = readString("Enter patient ID to search (e.g. P001): ");
            Patient p = hq.searchById(id);
            if (p == null) System.out.println("Patient not found.");
            else System.out.println("Found: " + p);
        } catch (Exception e) {
            System.out.println("Error while searching: " + e.getMessage());
        }
    }

    // Update
    private static void handleUpdate() {
        try {
            String id = readString("Enter patient ID to update: ");
            Patient p = hq.searchById(id);
            if (p == null) {
                System.out.println("Patient not found.");
                return;
            }
            System.out.println("Current: " + p);
            String name = readString("New name (type new value): ");
            int age = readInt("New age: ");
            String ailment = readString("New ailment: ");
            boolean ok = hq.updatePatient(id, name, age, ailment);
            System.out.println(ok ? "Updated successfully." : "Update failed.");
        } catch (Exception e) {
            System.out.println("Error while updating: " + e.getMessage());
        }
    }

    // Remove
    private static void handleRemove() {
        try {
            String id = readString("Enter patient ID to remove: ");
            boolean ok = hq.removePatient(id);
            System.out.println(ok ? "Removed successfully." : "Patient not found.");
        } catch (Exception e) {
            System.out.println("Error while removing: " + e.getMessage());
        }
    }

    // Statistics
    private static void handleStats() {
        try {
            System.out.println("Total served: " + hq.getTotalServed());
            System.out.printf("Average waiting time (seconds): %.2f\n", hq.getAverageWaitingSeconds());
            System.out.println("Current emergency count: " + hq.getEmergencyCount());
            System.out.println("Current normal queue count: " + hq.getNormalCount());
        } catch (Exception e) {
            System.out.println("Error while retrieving stats: " + e.getMessage());
        }
    }

    // Main menu loop
    public static void main(String[] args) {
        System.out.println("=== Hospital Queue Management (Stack + Queue) ===");
        boolean running = true;

        while (running) {
            try {
                System.out.println("\nMenu:");
                System.out.println("1. Add patient");
                System.out.println("2. Serve next patient");
                System.out.println("3. View queues");
                System.out.println("4. Search patient by ID");
                System.out.println("5. Update patient by ID");
                System.out.println("6. Remove patient by ID");
                System.out.println("7. Show statistics");
                System.out.println("0. Exit");
                int choice = readInt("Select option: ");

                switch (choice) {
                    case 1: handleAddPatient(); break;
                    case 2: handleServeNext(); break;
                    case 3: handleViewQueues(); break;
                    case 4: handleSearch(); break;
                    case 5: handleUpdate(); break;
                    case 6: handleRemove(); break;
                    case 7: handleStats(); break;
                    case 0:
                        System.out.println("Exiting... Goodbye!");
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid option. Please choose from the menu.");
                }
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }
        }
        scanner.close();
    }
}
