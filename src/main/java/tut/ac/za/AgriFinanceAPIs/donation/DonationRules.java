package tut.ac.za.AgriFinanceAPIs.donation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * The plain rules of the community donation module: who counts as "nearby", what a sensible discount is for produce
 * that is about to spoil, how the farmer's options compare and how receipt numbers look. No database and no Spring,
 * so every rule can be unit tested on its own (the same approach as CompanionRules).
 */
public final class DonationRules {

    /** Same units as the Farm Market, so an offer can become a discounted listing without conversion. */
    public static final Set<String> UNITS = Set.of("kg", "tonne", "crate", "bag", "bunch", "head", "dozen", "litre");
    public static final Set<String> ORG_TYPES = Set.of("ORPHANAGE", "SCHOOL", "SHELTER", "FOOD_BANK", "OTHER");

    public static final int DEFAULT_RADIUS_KM = 50;
    public static final int MAX_RADIUS_KM = 200;

    private DonationRules() { }

    /** One way the farmer can use produce that is close to spoiling. */
    public record Option(String code, String title, String summary, BigDecimal estimatedValue,
                         BigDecimal pricePerUnit, boolean available, boolean recommended, boolean taxReceiptPossible) { }

    /** Great-circle distance in kilometres. */
    public static double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        double r = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return r * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    /**
     * An organisation is "nearby" when both places have coordinates and they are inside the organisation's service
     * radius. When either side has no coordinates, both being in the same town (the free-text location the farmer
     * and the organisation typed in) is enough.
     */
    public static boolean nearby(Double orgLat, Double orgLng, Integer radiusKm, String orgTown,
                                 Double lat, Double lng, String town) {
        if (orgLat != null && orgLng != null && lat != null && lng != null) {
            int radius = radiusKm == null || radiusKm <= 0 ? DEFAULT_RADIUS_KM : Math.min(radiusKm, MAX_RADIUS_KM);
            return distanceKm(orgLat, orgLng, lat, lng) <= radius;
        }
        return sameTown(orgTown, town);
    }

    /** Compares the town part only, so "Polokwane, Limpopo" and "polokwane" count as the same place. */
    public static boolean sameTown(String a, String b) {
        String x = townOf(a);
        return !x.isEmpty() && x.equals(townOf(b));
    }

    private static String townOf(String place) {
        if (place == null) return "";
        int comma = place.indexOf(',');
        return (comma >= 0 ? place.substring(0, comma) : place).trim().toLowerCase();
    }

    /** The shorter the time left, the bigger the discount needed to sell it fast: 40%, 25% or 15% off. */
    public static BigDecimal suggestedDiscountRate(long daysLeft) {
        if (daysLeft <= 2) return new BigDecimal("0.40");
        if (daysLeft <= 5) return new BigDecimal("0.25");
        return new BigDecimal("0.15");
    }

    public static BigDecimal discountedPrice(BigDecimal normalPrice, BigDecimal rate) {
        if (normalPrice == null || normalPrice.signum() <= 0) return BigDecimal.ZERO;
        BigDecimal price = normalPrice.multiply(BigDecimal.ONE.subtract(rate)).setScale(2, RoundingMode.HALF_UP);
        return price.signum() <= 0 ? new BigDecimal("0.01") : price;
    }

    public static BigDecimal total(BigDecimal quantity, BigDecimal pricePerUnit) {
        if (quantity == null || pricePerUnit == null) return BigDecimal.ZERO;
        return quantity.multiply(pricePerUnit).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * The three choices side by side. The suggestion is simple and explainable: with a day or less left there is no
     * time to find a buyer, so give it away; with a few days a discounted sale usually brings the most; with more
     * time, keep it on the normal market.
     *
     * @param valuePerUnit   what the farmer would normally sell one unit for
     * @param daysLeft       days until it must be collected / sold (0 = today)
     * @param nearbyOrgs     verified organisations that would be told
     * @param taxReceiptOrgs how many of those hold a Section 18A (PBO) number
     */
    public static List<Option> options(BigDecimal quantity, BigDecimal valuePerUnit, long daysLeft,
                                       int nearbyOrgs, int taxReceiptOrgs) {
        BigDecimal rate = suggestedDiscountRate(daysLeft);
        BigDecimal salePrice = discountedPrice(valuePerUnit, rate);
        boolean canDonate = nearbyOrgs > 0;

        String recommended;
        if (daysLeft <= 1 && canDonate) recommended = "DONATE";
        else if (daysLeft <= 5) recommended = "DISCOUNT_SALE";
        else recommended = "KEEP_SELLING";

        List<Option> out = new ArrayList<>();
        out.add(new Option("DONATE", "Give it to people who need it",
                canDonate ? nearbyOrgs + (nearbyOrgs == 1 ? " organisation" : " organisations") + " near you will be told straight away."
                        : "No registered organisation near you yet. You can still post it and we will tell them as they join.",
                total(quantity, valuePerUnit), null, true, "DONATE".equals(recommended), taxReceiptOrgs > 0));
        out.add(new Option("DISCOUNT_SALE", "Sell it cheaper to local buyers",
                "About " + rate.movePointRight(2).stripTrailingZeros().toPlainString() + "% off the normal price, listed on the Farm Market today.",
                total(quantity, salePrice), salePrice, true, "DISCOUNT_SALE".equals(recommended), false));
        out.add(new Option("KEEP_SELLING", "Keep it on the market at the normal price",
                daysLeft <= 3 ? "Risky: it may spoil before a buyer is found." : "There is still time to find a buyer at the normal price.",
                total(quantity, valuePerUnit), valuePerUnit, true, "KEEP_SELLING".equals(recommended), false));
        return out;
    }

    /** AGR-2026-000123: easy to read out over the phone and unique because it is built from the record id. */
    public static String receiptNumber(long recordId, LocalDate on) {
        return String.format("AGR-%d-%06d", on.getYear(), recordId);
    }
}
