package shipnet.model;

/**
 * A delivery employee. The courier owns its own availability rule:
 * it must be on duty and may carry at most MAX_ACTIVE_SHIPMENTS shipments at once.
 */
public class Courier {

    public static final int MAX_ACTIVE_SHIPMENTS = 3;

    private final String courierId;
    private final String name;
    private boolean onDuty;
    private int activeShipments;

    public Courier(String courierId, String name) {
        this.courierId = Validator.requireText(courierId, "Courier ID").toUpperCase();
        this.name = Validator.requireText(name, "Courier name");
        this.onDuty = true;
        this.activeShipments = 0;
    }

    public String getCourierId() {
        return courierId;
    }

    public String getName() {
        return name;
    }

    public boolean isOnDuty() {
        return onDuty;
    }

    public int getActiveShipments() {
        return activeShipments;
    }

    public void setOnDuty(boolean onDuty) {
        this.onDuty = onDuty;
    }

    /** A courier is available when on duty and below the shipment limit. */
    public boolean isAvailable() {
        return onDuty && activeShipments < MAX_ACTIVE_SHIPMENTS;
    }

    /** Called by Shipment when this courier is assigned to it. */
    void takeShipment() {
        if (!onDuty) {
            throw new IllegalStateException("Courier " + name + " is not on duty.");
        }
        if (activeShipments >= MAX_ACTIVE_SHIPMENTS) {
            throw new IllegalStateException("Courier " + name + " already carries the maximum of "
                    + MAX_ACTIVE_SHIPMENTS + " shipments.");
        }
        activeShipments++;
    }

    /** Called by Shipment when a shipment it carried is delivered or returned. */
    void releaseShipment() {
        if (activeShipments > 0) {
            activeShipments--;
        }
    }

    /** Couriers are identified by their ID. */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Courier)) {
            return false;
        }
        return courierId.equals(((Courier) other).courierId);
    }

    @Override
    public int hashCode() {
        return courierId.hashCode();
    }

    @Override
    public String toString() {
        return courierId + " - " + name + " | " + (onDuty ? "on duty" : "off duty")
                + " | " + activeShipments + "/" + MAX_ACTIVE_SHIPMENTS + " shipments";
    }
}