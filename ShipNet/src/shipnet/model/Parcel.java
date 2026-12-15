package shipnet.model;

import java.util.Locale;

import shipnet.enums.ServiceLevel;

/**
 * A parcel. Pricing rule (proposed, see README):
 *   base 4.00 EUR + 1.80 EUR per chargeable kg (the larger of the real weight and
 *   the volumetric weight L*W*H/5000), +3.00 EUR if fragile; the result is
 *   multiplied by the service level.
 */
public class Parcel extends Shipment {

    public static final double MAX_WEIGHT_KG = 30.0;
    public static final int MAX_SIDE_CM = 150;

    private static final double BASE_PRICE = 4.00;
    private static final double PRICE_PER_KG = 1.80;
    private static final double FRAGILE_FEE = 3.00;
    private static final double VOLUMETRIC_DIVISOR = 5000.0;

    private final double weightKg;
    private final int lengthCm;
    private final int widthCm;
    private final int heightCm;
    private final boolean fragile;

    public Parcel(String trackingNumber, Customer sender, Customer receiver,
                  ServiceLevel serviceLevel, double weightKg,
                  int lengthCm, int widthCm, int heightCm, boolean fragile) {
        super(trackingNumber, sender, receiver, serviceLevel);
        this.weightKg = Validator.requireDoubleInRange(weightKg, 0.01, MAX_WEIGHT_KG,
                "Parcel weight (kg)");
        this.lengthCm = Validator.requireIntInRange(lengthCm, 1, MAX_SIDE_CM, "Length (cm)");
        this.widthCm = Validator.requireIntInRange(widthCm, 1, MAX_SIDE_CM, "Width (cm)");
        this.heightCm = Validator.requireIntInRange(heightCm, 1, MAX_SIDE_CM, "Height (cm)");
        this.fragile = fragile;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public int getLengthCm() {
        return lengthCm;
    }

    public int getWidthCm() {
        return widthCm;
    }

    public int getHeightCm() {
        return heightCm;
    }

    public boolean isFragile() {
        return fragile;
    }

    /** The weight used for pricing: real weight or volumetric weight, whichever is larger. */
    public double getChargeableWeightKg() {
        double volumetric = (double) lengthCm * widthCm * heightCm / VOLUMETRIC_DIVISOR;
        return Math.max(weightKg, volumetric);
    }

    @Override
    public String getTypeName() {
        return "Parcel";
    }

    @Override
    public String getDetails() {
        return String.format(Locale.US, "%.2f kg, %dx%dx%d cm%s",
                weightKg, lengthCm, widthCm, heightCm, fragile ? ", fragile" : "");
    }

    @Override
    public double calculateBasePrice() {
        double price = BASE_PRICE + getChargeableWeightKg() * PRICE_PER_KG;
        if (fragile) {
            price += FRAGILE_FEE;
        }
        return round(price);
    }
}
