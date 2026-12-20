package tut.ac.za.AgriFinanceAPIs.donation;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DonationRulesTest {

    @Test
    void distanceBetweenPolokwaneAndTzaneenIsAboutOneHundredKilometres() {
        double d = DonationRules.distanceKm(-23.9045, 29.4689, -23.8333, 30.1667);
        assertTrue(d > 65 && d < 85, "was " + d);
    }

    @Test
    void organisationsWithinTheirServiceRadiusAreNearby() {
        assertTrue(DonationRules.nearby(-23.90, 29.46, 30, "Polokwane", -23.95, 29.50, "Seshego"));
        assertFalse(DonationRules.nearby(-23.90, 29.46, 30, "Polokwane", -23.83, 30.17, "Tzaneen"));
    }

    @Test
    void radiusFallsBackToDefaultAndIsCapped() {
        assertTrue(DonationRules.nearby(-23.90, 29.46, null, null, -23.83, 29.80, null), "default 50 km");
        assertFalse(DonationRules.nearby(-23.90, 29.46, 5000, null, -26.20, 28.04, null), "capped at 200 km");
    }

    @Test
    void withoutCoordinatesTheSameTownIsEnough() {
        assertTrue(DonationRules.nearby(null, null, 50, " polokwane ", -23.9, 29.4, "Polokwane"));
        assertTrue(DonationRules.nearby(-23.9, 29.4, 50, "Polokwane", null, null, "POLOKWANE"));
        assertFalse(DonationRules.nearby(null, null, 50, "Polokwane", null, null, "Tzaneen"));
        assertFalse(DonationRules.nearby(null, null, 50, null, null, null, null));
    }

    @Test
    void theProvincePartOfALocationIsIgnoredWhenComparingTowns() {
        assertTrue(DonationRules.sameTown("Polokwane, Limpopo", "polokwane"));
        assertTrue(DonationRules.sameTown(" Tzaneen ,Limpopo", "Tzaneen, Limpopo"));
        assertFalse(DonationRules.sameTown("Polokwane, Limpopo", "Tzaneen, Limpopo"));
        assertFalse(DonationRules.sameTown(", Limpopo", ", Gauteng"), "an empty town never matches");
    }

    @Test
    void discountGrowsAsTheTimeRunsOut() {
        assertEquals(new BigDecimal("0.40"), DonationRules.suggestedDiscountRate(0));
        assertEquals(new BigDecimal("0.40"), DonationRules.suggestedDiscountRate(2));
        assertEquals(new BigDecimal("0.25"), DonationRules.suggestedDiscountRate(4));
        assertEquals(new BigDecimal("0.15"), DonationRules.suggestedDiscountRate(9));
        assertEquals(new BigDecimal("6.00"), DonationRules.discountedPrice(new BigDecimal("10"), new BigDecimal("0.40")));
        assertTrue(DonationRules.discountedPrice(new BigDecimal("0.01"), new BigDecimal("0.40")).signum() > 0);
    }

    @Test
    void lastDayWithOrganisationsNearbyRecommendsDonating() {
        List<DonationRules.Option> o = DonationRules.options(new BigDecimal("200"), new BigDecimal("12"), 1, 3, 2);
        assertEquals("DONATE", recommended(o));
        assertEquals(new BigDecimal("2400.00"), find(o, "DONATE").estimatedValue());
        assertTrue(find(o, "DONATE").taxReceiptPossible());
        assertEquals(new BigDecimal("7.20"), find(o, "DISCOUNT_SALE").pricePerUnit());
    }

    @Test
    void lastDayWithNobodyNearbyRecommendsADiscountedSale() {
        List<DonationRules.Option> o = DonationRules.options(new BigDecimal("50"), new BigDecimal("10"), 0, 0, 0);
        assertEquals("DISCOUNT_SALE", recommended(o));
        assertFalse(find(o, "DONATE").taxReceiptPossible());
    }

    @Test
    void aFewDaysLeftRecommendsDiscountAndPlentyOfTimeRecommendsKeeping() {
        assertEquals("DISCOUNT_SALE", recommended(DonationRules.options(BigDecimal.TEN, BigDecimal.TEN, 4, 2, 0)));
        assertEquals("KEEP_SELLING", recommended(DonationRules.options(BigDecimal.TEN, BigDecimal.TEN, 8, 2, 0)));
        assertEquals(1, DonationRules.options(BigDecimal.TEN, BigDecimal.TEN, 4, 2, 0).stream().filter(DonationRules.Option::recommended).count());
    }

    @Test
    void receiptNumbersAreReadableAndCarryTheYear() {
        assertEquals("AGR-2026-000123", DonationRules.receiptNumber(123, LocalDate.of(2026, 12, 19)));
    }

    private static String recommended(List<DonationRules.Option> o) {
        return o.stream().filter(DonationRules.Option::recommended).findFirst().orElseThrow().code();
    }

    private static DonationRules.Option find(List<DonationRules.Option> o, String code) {
        return o.stream().filter(x -> x.code().equals(code)).findFirst().orElseThrow();
    }
}
