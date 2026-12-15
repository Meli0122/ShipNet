package shipnet.enums;

/**
 * Delivery service options. Every constant carries real values:
 * a label, a price multiplier and an estimated number of delivery days.
 */
public enum ServiceLevel {
    STANDARD("Standard", 1.0, 5),
    EXPRESS("Express", 1.5, 2),
    OVERNIGHT("Overnight", 2.5, 1);

    private final String label;
    private final double priceMultiplier;
    private final int estimatedDays;

    ServiceLevel(String label, double priceMultiplier, int estimatedDays) {
        this.label = label;
        this.priceMultiplier = priceMultiplier;
        this.estimatedDays = estimatedDays;
    }

    public String getLabel() {
        return label;
    }

    public double getPriceMultiplier() {
        return priceMultiplier;
    }

    public int getEstimatedDays() {
        return estimatedDays;
    }

    @Override
    public String toString() {
        return label;
    }
}