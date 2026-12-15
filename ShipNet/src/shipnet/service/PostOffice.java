package shipnet.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import shipnet.enums.ServiceLevel;
import shipnet.enums.ShipmentStatus;
import shipnet.model.Courier;
import shipnet.model.Customer;
import shipnet.model.Letter;
import shipnet.model.Parcel;
import shipnet.model.Shipment;

/**
 * The post office owns every customer, courier and shipment. Other classes
 * never reach into these lists: the getters return copies, and every change
 * goes through a method here, which delegates the rule to the object it
 * concerns (Shipment, Courier).
 */
public class PostOffice {

    private final String name;
    private final List<Customer> customers = new ArrayList<>();
    private final List<Courier> couriers = new ArrayList<>();
    private final List<Shipment> shipments = new ArrayList<>();
    private int nextNumber = 1;

    public PostOffice(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Post office name is required.");
        }
        this.name = name.trim();
    }

    public String getName() {
        return name;
    }

    // ----- customers and couriers -----

    /** Adds a customer; the ID must not be used yet (Customer.equals compares IDs). */
    public void addCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer is required.");
        }
        if (customers.contains(customer)) {
            throw new IllegalArgumentException("Customer #" + customer.getId() + " already exists.");
        }
        customers.add(customer);
    }

    /** Adds a courier; the ID must not be used yet (Courier.equals compares IDs). */
    public void addCourier(Courier courier) {
        if (courier == null) {
            throw new IllegalArgumentException("Courier is required.");
        }
        if (couriers.contains(courier)) {
            throw new IllegalArgumentException("Courier " + courier.getCourierId() + " already exists.");
        }
        couriers.add(courier);
    }

    /** The next free customer ID, so the console does not have to work it out. */
    public int nextCustomerId() {
        int max = 0;
        for (Customer customer : customers) {
            max = Math.max(max, customer.getId());
        }
        return max + 1;
    }

    public Customer findCustomer(int id) {
        for (Customer customer : customers) {
            if (customer.getId() == id) {
                return customer;
            }
        }
        throw new IllegalArgumentException("Customer #" + id + " not found.");
    }

    public Courier findCourier(String id) {
        String wanted = clean(id);
        for (Courier courier : couriers) {
            if (courier.getCourierId().equalsIgnoreCase(wanted)) {
                return courier;
            }
        }
        throw new IllegalArgumentException("Courier " + wanted + " not found.");
    }

    /** Copy of the customers, sorted by name (Customer is Comparable). */
    public List<Customer> getCustomers() {
        List<Customer> copy = new ArrayList<>(customers);
        Collections.sort(copy);
        return copy;
    }

    public List<Courier> getCouriers() {
        return new ArrayList<>(couriers);
    }

    // ----- shipments -----

    public Shipment registerLetter(Customer sender, Customer receiver,
                                   ServiceLevel level, int weightGrams, boolean certified) {
        checkCustomers(sender, receiver);
        Shipment shipment = new Letter(makeNumber(), sender, receiver, level, weightGrams, certified);
        shipments.add(shipment);
        return shipment;
    }

    public Shipment registerParcel(Customer sender, Customer receiver, ServiceLevel level,
                                   double weightKg, int lengthCm, int widthCm, int heightCm,
                                   boolean fragile) {
        checkCustomers(sender, receiver);
        Shipment shipment = new Parcel(makeNumber(), sender, receiver, level,
                weightKg, lengthCm, widthCm, heightCm, fragile);
        shipments.add(shipment);
        return shipment;
    }

    public Shipment findShipment(String number) {
        String wanted = clean(number);
        for (Shipment shipment : shipments) {
            if (shipment.getTrackingNumber().equalsIgnoreCase(wanted)) {
                return shipment;
            }
        }
        throw new IllegalArgumentException("Shipment " + wanted + " not found.");
    }

    public List<Shipment> getShipments() {
        return new ArrayList<>(shipments);
    }

    /** Shipments sent or received by one customer. */
    public List<Shipment> getShipmentsOf(Customer customer) {
        List<Shipment> result = new ArrayList<>();
        for (Shipment shipment : shipments) {
            if (shipment.getSender().equals(customer) || shipment.getReceiver().equals(customer)) {
                result.add(shipment);
            }
        }
        return result;
    }

    /** The shipment and the courier must agree; Shipment.assignCourier checks both. */
    public void assignCourier(String number, String courierId) {
        findShipment(number).assignCourier(findCourier(courierId));
    }

    public void updateStatus(String number, ShipmentStatus status) {
        findShipment(number).updateStatus(status);
    }

    /**
     * Sum of all prices. The loop runs over List&lt;Shipment&gt;; each call to
     * calculatePrice() uses the Letter or Parcel base-price rule (polymorphism).
     */
    public double calculateTotal() {
        double total = 0;
        for (Shipment shipment : shipments) {
            total += shipment.calculatePrice();
        }
        return total;
    }

    /** Sum of the prices of shipments in one status, e.g. everything DELIVERED. */
    public double calculateTotal(ShipmentStatus status) {
        double total = 0;
        for (Shipment shipment : shipments) {
            if (shipment.getStatus() == status) {
                total += shipment.calculatePrice();
            }
        }
        return total;
    }

    private String makeNumber() {
        return String.format("SN%04d", nextNumber++);
    }

    private void checkCustomers(Customer sender, Customer receiver) {
        if (sender == null || receiver == null
                || !customers.contains(sender) || !customers.contains(receiver)) {
            throw new IllegalArgumentException("Both customers must be registered.");
        }
    }

    private static String clean(String text) {
        return text == null ? "" : text.trim();
    }
}
