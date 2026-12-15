package shipnet.service;

import java.util.ArrayList;
import java.util.List;
import shipnet.enums.ServiceLevel;
import shipnet.enums.ShipmentStatus;
import shipnet.model.*;

public class PostOffice {
    private final String name;
    private final List<Customer> customers = new ArrayList<>();
    private final List<Courier> couriers = new ArrayList<>();
    private final List<Shipment> shipments = new ArrayList<>();
    private int nextNumber = 1;

    public PostOffice(String name) {
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Post office name is required.");
        this.name = name;
    }

    public String getName() { return name; }
    public void addCustomer(Customer customer) {
        if (customer == null) throw new IllegalArgumentException("Customer is required.");
        customers.add(customer);
    }
    public void addCourier(Courier courier) {
        if (courier == null) throw new IllegalArgumentException("Courier is required.");
        couriers.add(courier);
    }
    public List<Customer> getCustomers() { return new ArrayList<>(customers); }
    public List<Courier> getCouriers() { return new ArrayList<>(couriers); }
    public List<Shipment> getShipments() { return new ArrayList<>(shipments); }

  public Shipment registerLetter(Customer sender, Customer receiver,
        ServiceLevel level, int weight, boolean certified) {

    checkCustomers(sender, receiver);

    Shipment shipment = new Letter(
            makeNumber(), sender, receiver, level, weight, certified);

    shipments.add(shipment);
    return shipment;
}

  public Shipment registerParcel(Customer sender, Customer receiver,
        ServiceLevel level, double weight, int length,
        int width, int height, boolean fragile) {

    checkCustomers(sender, receiver);

    Shipment shipment = new Parcel(
            makeNumber(), sender, receiver, level,
            weight, length, width, height, fragile);

    shipments.add(shipment);
    return shipment;
}

    public Shipment findShipment(String number) {
        for (Shipment shipment : shipments)
            if (shipment.getTrackingNumber().equalsIgnoreCase(number))
                return shipment;
        throw new IllegalArgumentException("Shipment not found.");
    }

    public Courier findCourier(String id) {
        for (Courier courier : couriers)
           if (courier.getCourierId().equalsIgnoreCase(id)) return courier;
        throw new IllegalArgumentException("Courier not found.");
    }

    public void assignCourier(String number, String courierId) {
        findShipment(number).assignCourier(findCourier(courierId));
    }

    public void updateStatus(String number, ShipmentStatus status) {
        findShipment(number).updateStatus(status);
    }

    public double calculateTotal() {
        double total = 0;
        for (Shipment shipment : shipments) total += shipment.calculatePrice();
        return total;
    }

    private String makeNumber() {
        return String.format("SN%04d", nextNumber++);
    }

    private void checkCustomers(Customer sender, Customer receiver) {
        if (sender == null || receiver == null
                || !customers.contains(sender) || !customers.contains(receiver))
            throw new IllegalArgumentException("Both customers must be registered.");
    }
}
