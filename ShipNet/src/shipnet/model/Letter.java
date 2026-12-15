package shipnet.model;

import java.util.Locale;

import shipnet.enums.ServiceLevel;

/**
 * A letter. Pricing rule (proposed, see README):
 *   base 1.00 EUR for up to 50g, +0.50 EUR for each further started 50g,
 *   +2.00 EUR if certified; the result is multiplied by the service level.
 */
public class Letter extends Shipment {

    public static final int MAX_WEIGHT_GRAMS = 2000;

    private static final double BASE_PRICE = 1.00;
    private static final double PRICE_PER_EXTRA_50G = 0.50;
    private static final double CERTIFIED_FEE = 2.00;

    private final int weightGrams;
    private final boolean certified;

    public Letter(String trackingNumber, Customer sender, Customer receiver,
                  ServiceLevel serviceLevel, int weightGrams, boolean certified) {
        super(trackingNumber, sender, receiver, serviceLevel);
        this.weightGrams = Validator.requireIntInRange(weightGrams, 1, MAX_WEIGHT_GRAMS,
                "Letter weight (g)");
        this.certified = certified;
    }

    public int getWeightGrams() {
        return weightGrams;
    }

    public boolean isCertified() {
        return certified;
    }

    @Override
    public String getTypeName() {
        return "Letter";
    }

    @Override
    public String getDetails() {
        return String.format(Locale.US, "%d g%s", weightGrams, certified ? ", certified" : "");
    }

    @Override
    public double calculateBasePrice() {
        int extraBlocks = (weightGrams - 1) / 50; // started 50 g blocks after the first
        double price = BASE_PRICE + extraBlocks * PRICE_PER_EXTRA_50G;
        if (certified) {
            price += CERTIFIED_FEE;
        }
        return round(price);
    }
}
