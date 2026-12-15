package shipnet.console;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

import shipnet.enums.ServiceLevel;
import shipnet.enums.ShipmentStatus;
import shipnet.model.Address;
import shipnet.model.Courier;
import shipnet.model.Customer;
import shipnet.model.Shipment;
import shipnet.service.PostOffice;

/**
 * The only class that reads input and prints. It asks for values, converts
 * the text (always read with nextLine()) and hands the values to PostOffice.
 * All rules live in the model; when a rule fails the model throws, and this
 * class prints the message and shows the menu again.
 */
public class ShipNetConsole {

    private final PostOffice office;
    private final Scanner input = new Scanner(System.in);

    public ShipNetConsole(PostOffice office) {
        if (office == null) {
            throw new IllegalArgumentException("Post office is required.");
        }
        this.office = office;
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose: ", 0, 10);
            try {
                switch (choice) {
                    case 1: listShipments(); break;
                    case 2: registerLetter(); break;
                    case 3: registerParcel(); break;
                    case 4: trackShipment(); break;
                    case 5: assignCourier(); break;
                    case 6: updateStatus(); break;
                    case 7: priceReport(); break;
                    case 8: listCustomers(); break;
                    case 9: registerCustomer(); break;
                    case 10: listCouriers(); break;
                    case 0:
                        running = false;
                        System.out.println("Goodbye!");
                        break;
                    default:
                        System.out.println("Unknown option.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("=== SHIPNET - " + office.getName() + " ===");
        System.out.println(" 1. List shipments");
        System.out.println(" 2. Register letter");
        System.out.println(" 3. Register parcel");
        System.out.println(" 4. Track shipment");
        System.out.println(" 5. Assign courier");
        System.out.println(" 6. Update shipment status");
        System.out.println(" 7. Price report");
        System.out.println(" 8. List customers");
        System.out.println(" 9. Register customer");
        System.out.println("10. List couriers");
        System.out.println(" 0. Exit");
    }

    // ----- menu actions -----

    private void listShipments() {
        List<Shipment> shipments = office.getShipments();
        if (shipments.isEmpty()) {
            System.out.println("No shipments yet.");
            return;
        }
        for (Shipment s : shipments) {
            System.out.println(s);
        }
        System.out.printf(Locale.US, "Total: %.2f EUR%n", office.calculateTotal());
    }

    private void registerLetter() {
        Customer sender = chooseCustomer("Sender ID: ");
        Customer receiver = chooseCustomer("Receiver ID: ");
        ServiceLevel level = chooseLevel();
        int weight = readInt("Weight in grams: ", 1, Integer.MAX_VALUE);
        boolean certified = readYesNo("Certified? (yes/no): ");

        Shipment s = office.registerLetter(sender, receiver, level, weight, certified);
        System.out.printf(Locale.US, "Registered %s. Price: %.2f EUR%n",
                s.getTrackingNumber(), s.calculatePrice());
    }

    private void registerParcel() {
        Customer sender = chooseCustomer("Sender ID: ");
        Customer receiver = chooseCustomer("Receiver ID: ");
        ServiceLevel level = chooseLevel();
        double weight = readDouble("Weight in kg: ");
        int length = readInt("Length in cm: ", 1, Integer.MAX_VALUE);
        int width = readInt("Width in cm: ", 1, Integer.MAX_VALUE);
        int height = readInt("Height in cm: ", 1, Integer.MAX_VALUE);
        boolean fragile = readYesNo("Fragile? (yes/no): ");

        Shipment s = office.registerParcel(sender, receiver, level, weight,
                length, width, height, fragile);
        System.out.printf(Locale.US, "Registered %s. Price: %.2f EUR%n",
                s.getTrackingNumber(), s.calculatePrice());
    }

    private void trackShipment() {
        Shipment s = office.findShipment(readText("Tracking number: "));
        Courier courier = s.getCourier();
        System.out.println(s.getTrackingNumber() + " - " + s.getTypeName() + " (" + s.getDetails() + ")");
        System.out.println("  From:      " + s.getSender().getName() + ", " + s.getSender().getAddress());
        System.out.println("  To:        " + s.getReceiver().getName() + ", " + s.getReceiver().getAddress());
        System.out.println("  Service:   " + s.getServiceLevel());
        System.out.println("  Status:    " + s.getStatus());
        System.out.println("  Courier:   " + (courier == null ? "not assigned" : courier.getName()));
        System.out.println("  Registered " + s.getRegistrationDate()
                + ", estimated delivery " + s.getEstimatedDeliveryDate());
        System.out.printf(Locale.US, "  Price:     %.2f EUR%n", s.calculatePrice());
    }

    private void assignCourier() {
        String number = readText("Tracking number: ");
        listCouriers();
        String courierId = readText("Courier ID: ");
        office.assignCourier(number, courierId);
        System.out.println("Courier assigned to " + office.findShipment(number).getTrackingNumber() + ".");
    }

    /** Offers only the statuses the shipment is allowed to move to. */
    private void updateStatus() {
        Shipment s = office.findShipment(readText("Tracking number: "));
        List<ShipmentStatus> options = new ArrayList<>();
        for (ShipmentStatus status : ShipmentStatus.values()) {
            if (s.getStatus().canChangeTo(status)) {
                options.add(status);
            }
        }
        if (options.isEmpty()) {
            System.out.println(s.getTrackingNumber() + " is " + s.getStatus() + "; it cannot change any more.");
            return;
        }
        System.out.println("Current status: " + s.getStatus());
        for (int i = 0; i < options.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + options.get(i));
        }
        ShipmentStatus next = options.get(readInt("New status: ", 1, options.size()) - 1);
        office.updateStatus(s.getTrackingNumber(), next);
        System.out.println(s.getTrackingNumber() + " is now " + next + ".");
    }

    /** Each shipment's price, and what it would cost with every service level. */
    private void priceReport() {
        ServiceLevel[] levels = ServiceLevel.values();
        StringBuilder header = new StringBuilder(String.format("%-7s %-7s %-30s %7s", "Number", "Type", "Details", "Base"));
        for (ServiceLevel level : levels) {
            header.append(String.format(" %10s", level.getLabel()));
        }
        System.out.println(header);
        for (Shipment s : office.getShipments()) {
            StringBuilder row = new StringBuilder(String.format(Locale.US, "%-7s %-7s %-30s %7.2f",
                    s.getTrackingNumber(), s.getTypeName(), s.getDetails(), s.calculateBasePrice()));
            for (ServiceLevel level : levels) {
                String cell = String.format(Locale.US, "%.2f", s.calculatePriceFor(level));
                if (level == s.getServiceLevel()) {
                    cell = "*" + cell;
                }
                row.append(String.format(" %10s", cell));
            }
            System.out.println(row);
        }
        System.out.println("* = chosen service level");
        System.out.printf(Locale.US, "Total of chosen prices: %.2f EUR (delivered: %.2f EUR)%n",
                office.calculateTotal(), office.calculateTotal(ShipmentStatus.DELIVERED));
    }

    private void listCustomers() {
        for (Customer c : office.getCustomers()) {
            System.out.println(c + " | shipments: " + office.getShipmentsOf(c).size());
        }
    }

    private void registerCustomer() {
        int id = office.nextCustomerId();
        String name = readText("Full name: ");
        String phone = readText("Phone: ");
        String street = readText("Street: ");
        String city = readText("City: ");
        String postalCode = readText("Postal code: ");
        String country = readText("Country: ");
        Customer customer = new Customer(id, name, phone, new Address(street, city, postalCode, country));
        office.addCustomer(customer);
        System.out.println("Registered customer #" + id + ".");
    }

    private void listCouriers() {
        for (Courier c : office.getCouriers()) {
            System.out.println(c);
        }
    }

    // ----- choosing objects -----

    private Customer chooseCustomer(String prompt) {
        return office.findCustomer(readInt(prompt, 1, Integer.MAX_VALUE));
    }

    private ServiceLevel chooseLevel() {
        ServiceLevel[] levels = ServiceLevel.values();
        for (int i = 0; i < levels.length; i++) {
            ServiceLevel l = levels[i];
            System.out.printf(Locale.US, "  %d. %s (x%.1f, about %d day%s)%n",
                    i + 1, l.getLabel(), l.getPriceMultiplier(), l.getEstimatedDays(), l.getEstimatedDays() == 1 ? "" : "s");
        }
        return levels[readInt("Service level: ", 1, levels.length) - 1];
    }

    // ----- reading input: these never throw, they ask again -----

    private String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = input.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("Please type a value.");
        }
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            String line = readText(prompt);
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println(max == Integer.MAX_VALUE
                        ? "Please enter a number of at least " + min + "."
                        : "Please enter a number from " + min + " to " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("'" + line + "' is not a whole number.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            String line = readText(prompt).replace(',', '.');
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("'" + line + "' is not a number.");
            }
        }
    }

    private boolean readYesNo(String prompt) {
        while (true) {
            String line = readText(prompt).toLowerCase(Locale.ROOT);
            if (line.equals("yes") || line.equals("y")) {
                return true;
            }
            if (line.equals("no") || line.equals("n")) {
                return false;
            }
            System.out.println("Please answer yes or no.");
        }
    }
}
