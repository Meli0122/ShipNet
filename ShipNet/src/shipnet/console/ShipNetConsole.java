package shipnet.console;

import java.util.Scanner;
import shipnet.enums.ServiceLevel;
import shipnet.enums.ShipmentStatus;
import shipnet.model.*;
import shipnet.service.PostOffice;

public class ShipNetConsole {
    private final PostOffice office;
    private final Scanner input = new Scanner(System.in);

    public ShipNetConsole(PostOffice office) { this.office = office; }

    public void run() {
        String choice;
        do {
            System.out.println("\n=== SHIPNET ===");
            System.out.println("1. List shipments");
            System.out.println("2. Register letter");
            System.out.println("3. Register parcel");
            System.out.println("4. Track shipment");
            System.out.println("5. Assign courier");
            System.out.println("6. Update shipment status");
            System.out.println("7. List customers");
            System.out.println("8. List couriers");
            System.out.println("0. Exit");
            System.out.print("Choose: ");
            choice = input.nextLine();

            try {
                switch (choice) {
                    case "1": listShipments(); break;
                    case "2": registerLetter(); break;
                    case "3": registerParcel(); break;
                    case "4": trackShipment(); break;
                    case "5": assignCourier(); break;
                    case "6": updateStatus(); break;
                    case "7":
                        for (Customer c : office.getCustomers()) System.out.println(c);
                        break;
                    case "8":
                        for (Courier c : office.getCouriers()) System.out.println(c);
                        break;
                    case "0": System.out.println("Goodbye!"); break;
                    default: System.out.println("Please choose an option from 0 to 8.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        } while (!choice.equals("0"));
    }

    private void listShipments() {
        for (Shipment s : office.getShipments()) System.out.println(s);
        System.out.printf("Total: %.2f EUR%n", office.calculateTotal());
    }

    private void registerLetter() {
    Customer sender = chooseCustomer("Sender ID: ");
    Customer receiver = chooseCustomer("Receiver ID: ");
    ServiceLevel level = chooseLevel();

    System.out.print("Weight in grams: ");
    int weight = Integer.parseInt(input.nextLine());

    System.out.print("Certified? (yes/no): ");
    boolean certified = input.nextLine().equalsIgnoreCase("yes");

    Shipment s = office.registerLetter(
            sender, receiver, level, weight, certified);

    System.out.println("Registered. Tracking number: "
            + s.getTrackingNumber());
}

   private void registerParcel() {
    Customer sender = chooseCustomer("Sender ID: ");
    Customer receiver = chooseCustomer("Receiver ID: ");
    ServiceLevel level = chooseLevel();

    System.out.print("Weight in kg: ");
    double weight = Double.parseDouble(input.nextLine());

    System.out.print("Length in cm: ");
    int length = Integer.parseInt(input.nextLine());

    System.out.print("Width in cm: ");
    int width = Integer.parseInt(input.nextLine());

    System.out.print("Height in cm: ");
    int height = Integer.parseInt(input.nextLine());

    System.out.print("Fragile? (yes/no): ");
    boolean fragile = input.nextLine().equalsIgnoreCase("yes");

    Shipment s = office.registerParcel(
            sender, receiver, level, weight,
            length, width, height, fragile);

    System.out.println("Registered. Tracking number: "
            + s.getTrackingNumber());
}

    private void trackShipment() {
        System.out.print("Tracking number: ");
        System.out.println(office.findShipment(input.nextLine()));
    }

    private void assignCourier() {
        System.out.print("Tracking number: ");
        String number = input.nextLine();
        System.out.print("Courier ID: ");
        office.assignCourier(number, input.nextLine());
        System.out.println("Courier assigned.");
    }

    private void updateStatus() {
        System.out.print("Tracking number: ");
        String number = input.nextLine();
        System.out.println("1. Registered  2. In transit  3. Delivered");
        String option = input.nextLine();
        ShipmentStatus status;
        if (option.equals("1")) status = ShipmentStatus.REGISTERED;
        else if (option.equals("2")) status = ShipmentStatus.IN_TRANSIT;
        else if (option.equals("3")) status = ShipmentStatus.DELIVERED;
        else throw new IllegalArgumentException("Invalid status option.");
        office.updateStatus(number, status);
        System.out.println("Status updated.");
    }

    private Customer chooseCustomer(String message) {
        System.out.print(message);
        int id = Integer.parseInt(input.nextLine());
        for (Customer c : office.getCustomers())
            if (c.getId() == id) return c;
        throw new IllegalArgumentException("Customer not found.");
    }

    private ServiceLevel chooseLevel() {
        System.out.println("Service: 1. Standard  2. Express  3. Overnight");
        String option = input.nextLine();
        if (option.equals("1")) return ServiceLevel.STANDARD;
        if (option.equals("2")) return ServiceLevel.EXPRESS;
        if (option.equals("3")) return ServiceLevel.OVERNIGHT;
        throw new IllegalArgumentException("Invalid service level.");
    }
}
