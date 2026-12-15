package shipnet.model;

import java.time.LocalDate;
import java.util.Locale;

import shipnet.enums.ServiceLevel;
import shipnet.enums.ShipmentStatus;

/**
 * Abstract parent of every shipment. It holds the data and rules shared by
 * Letter and Parcel. The subclasses decide how a price is calculated and how
 * they describe themselves (polymorphism).
 *
 * A shipment is identified by its tracking number, so equals() and hashCode()
 * are based only on that field.
 */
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

    // ----- methods every subclass must implement (overridden) -----

    /** Name of the shipment type, e.g. "Letter". */
    public abstract String getTypeName();

    /** Short type-specific description, e.g. weight and options. */
    public abstract String getDetails();

    /** Price before the service level is applied. Each subclass has its own rule. */
    public abstract double calculateBasePrice();

    // ----- shared behaviour -----

    /**
     * Final price for this shipment's own service level. Written once here:
     * it calls the overridden calculateBasePrice(), so Java runs the Letter or
     * Parcel rule without any instanceof check.
     */
    public final double calculatePrice() {
        return calculatePriceFor(serviceLevel);
    }

    /** Price this shipment would cost with a different service level (for comparisons). */
    public double calculatePriceFor(ServiceLevel level) {
        Validator.requireNonNull(level, "Service level");
        return round(calculateBasePrice() * level.getPriceMultiplier());
    }

    /**
     * Assigns a courier. Rule that needs both objects to agree: the shipment must
     * still be REGISTERED without a courier, and the courier must be available.
     */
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
        newCourier.takeShipment(); // throws if the courier is not available
        this.courier = newCourier;
    }

    /** Moves the shipment to the next status if the change is allowed. */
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
            courier.releaseShipment(); // the courier is free again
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

    /** The assigned courier, or null if none has been assigned yet. */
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