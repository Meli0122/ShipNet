package shipnet.model;

import java.time.LocalDate;
import java.util.Locale;

import shipnet.enums.ServiceLevel;
import shipnet.enums.ShipmentStatus;


public abstract class Shipment {

    private final String trackingNumber;
    private final Customer sender;
    private final Customer receiver;
    private final ServiceLevel serviceLevel;
    private final LocalDate registrationDate;
    private ShipmentStatus status;
    private Courier courier;

    protected Shipment(String trackingNumber, Customer sender, Customer receiver,
                       ServiceLevel serviceLevel) {
        this.trackingNumber = Validator.requireText(trackingNumber, "Tracking number").toUpperCase();
        this.sender = Validator.requireNonNull(sender, "Sender");
        this.receiver = Validator.requireNonNull(receiver, "Receiver");
        if (sender == receiver) {
            throw new IllegalArgumentException("Sender and receiver must be different customers.");
        }
        this.serviceLevel = Validator.requireNonNull(serviceLevel, "Service level");
        this.registrationDate = LocalDate.now();
        this.status = ShipmentStatus.REGISTERED;
        this.courier = null;
    }


    public abstract String getTypeName();

    
    public abstract String getDetails();

    public abstract double calculateBasePrice();


    public final double calculatePrice() {
        return calculatePriceFor(serviceLevel);
    }

   
    public double calculatePriceFor(ServiceLevel level) {
        Validator.requireNonNull(level, "Service level");
        return round(calculateBasePrice() * level.getPriceMultiplier());
    }

    public void assignCourier(Courier newCourier) {
        Validator.requireNonNull(newCourier, "Courier");
        if (status != ShipmentStatus.REGISTERED) {
            throw new IllegalStateException("A courier can only be assigned while the shipment is "
                    + ShipmentStatus.REGISTERED + " (current status: " + status + ").");
        }
        if (courier != null) {
            throw new IllegalStateException("Shipment " + trackingNumber
                    + " already has courier " + courier.getName() + ".");
        }
        newCourier.takeShipment(); 
        this.courier = newCourier;
    }

    public void updateStatus(ShipmentStatus next) {
        Validator.requireNonNull(next, "Status");
        if (!status.canChangeTo(next)) {
            throw new IllegalStateException(
                    "Invalid status change: " + status + " -> " + next + ".");
        }
        if (next == ShipmentStatus.IN_TRANSIT && courier == null) {
            throw new IllegalStateException(
                    "Assign a courier before the shipment can go " + ShipmentStatus.IN_TRANSIT + ".");
        }
        status = next;
        if (status.isFinal() && courier != null) {
            courier.releaseShipment();
        }
    }

    public LocalDate getEstimatedDeliveryDate() {
        return registrationDate.plusDays(serviceLevel.getEstimatedDays());
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public Customer getSender() {
        return sender;
    }

    public Customer getReceiver() {
        return receiver;
    }

    public ServiceLevel getServiceLevel() {
        return serviceLevel;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public ShipmentStatus getStatus() {
        return status;
    }
    public Courier getCourier() {
        return courier;
    }

    protected static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Shipment)) {
            return false;
        }
        return trackingNumber.equals(((Shipment) other).trackingNumber);
    }

    @Override
    public int hashCode() {
        return trackingNumber.hashCode();
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s [%s] %s -> %s, %s, %s, %.2f EUR",
                trackingNumber, getTypeName(), sender.getName(), receiver.getName(),
                serviceLevel, status, calculatePrice());
    }
}
