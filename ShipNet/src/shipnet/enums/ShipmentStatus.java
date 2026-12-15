package shipnet.enums;

/**
 * The stages of a shipment. The enum also knows which status changes are
 * allowed, so the rule lives in one place.
 *
 * REGISTERED -> IN_TRANSIT -> OUT_FOR_DELIVERY -> DELIVERED
 *                   |               |
 *                   +--> RETURNED <-+
 */
public enum ShipmentStatus {
    REGISTERED("Registered"),
    IN_TRANSIT("In transit"),
    OUT_FOR_DELIVERY("Out for delivery"),
    DELIVERED("Delivered"),
    RETURNED("Returned");

    private final String label;

    ShipmentStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** DELIVERED and RETURNED are final: nothing can follow them. */
    public boolean isFinal() {
        return this == DELIVERED || this == RETURNED;
    }

    /** Returns true if a shipment may move from this status to {@code next}. */
    public boolean canChangeTo(ShipmentStatus next) {
        switch (this) {
            case REGISTERED:
                return next == IN_TRANSIT;
            case IN_TRANSIT:
                return next == OUT_FOR_DELIVERY || next == RETURNED;
            case OUT_FOR_DELIVERY:
                return next == DELIVERED || next == RETURNED;
            default:
                return false;
        }
    }

    @Override
    public String toString() {
        return label;
    }
}