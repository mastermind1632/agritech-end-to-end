package tut.ac.za.AgriFinanceAPIs.donation;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Request and response shapes of the community donation module. */
public final class DonationDtos {
    private DonationDtos() { }

    // ---------------------------------------------------------------- organisations

    public record OrganisationRequest(String orgType, String registrationNumber, String pboNumber, String address,
                                      String location, Double latitude, Double longitude, Integer serviceRadiusKm,
                                      String about) { }

    /** registrationNumber is only filled in for the organisation itself and for administrators. */
    public record OrganisationView(String id, String name, String contact, String orgType, String registrationNumber,
                                   String pboNumber, boolean taxReceipts, String address, String location,
                                   Double latitude, Double longitude, int serviceRadiusKm, String about,
                                   boolean verified, LocalDateTime verifiedAt, LocalDateTime createdAt) { }

    public record Decision(boolean approve, String note) { }

    // ---------------------------------------------------------------- surplus offers

    public record OfferRequest(String product, String category, String unit, BigDecimal quantity,
                               BigDecimal valuePerUnit, LocalDate collectBy, String location, Double latitude,
                               Double longitude, String pickupDetails, String conditionNote) { }

    public record OptionsView(long daysLeft, int nearbyOrganisations, int taxReceiptOrganisations,
                              BigDecimal marketAveragePrice, String marketUnit,
                              List<DonationRules.Option> options) { }

    /**
     * Details that identify the farm (name, phone, exact address) are only filled in for the farmer who made the
     * offer and for the organisation that claimed it.
     */
    public record OfferView(Long id, String product, String category, String unit, BigDecimal quantity,
                            BigDecimal valuePerUnit, BigDecimal estimatedValue, LocalDate collectBy, long daysLeft,
                            String location, Double distanceKm, String conditionNote, String status,
                            String farmerName, String farmerContact, String pickupDetails,
                            String claimedById, String claimedByName, LocalDateTime claimedAt, LocalDateTime receivedAt,
                            Long listingId, Long recordId, boolean mine, List<String> allowedActions,
                            LocalDateTime createdAt) { }

    public record Received(BigDecimal quantity) { }

    public record SellAtDiscount(BigDecimal pricePerUnit) { }

    public record SaleResult(Long listingId, String product, String unit, BigDecimal pricePerUnit,
                             BigDecimal quantity, BigDecimal expectedTotal) { }

    // ---------------------------------------------------------------- pooled drives

    public record PoolRequest(String title, String product, String unit, BigDecimal targetQuantity,
                              String description, LocalDate deadline) { }

    public record PoolView(Long id, String organisationId, String organisationName, String organisationLocation,
                           boolean taxReceipts, String title, String product, String unit, BigDecimal targetQuantity,
                           BigDecimal pledgedQuantity, BigDecimal remaining, String description, LocalDate deadline,
                           Long daysLeft, String status, int pledgeCount, boolean mine, LocalDateTime createdAt) { }

    public record PledgeRequest(BigDecimal quantity, BigDecimal valuePerUnit) { }

    /** farmerContact is only filled in for the organisation that owns the drive. */
    public record PledgeView(Long id, Long poolId, String poolTitle, String organisationName, String product,
                             String unit, BigDecimal quantity, BigDecimal valuePerUnit, String status,
                             String farmerName, String farmerContact, Long recordId, boolean mine,
                             LocalDateTime createdAt, LocalDateTime receivedAt) { }

    // ---------------------------------------------------------------- records and receipts

    public record RecordView(Long id, String receiptNumber, String source, String product, String unit,
                             BigDecimal quantity, BigDecimal valuePerUnit, BigDecimal totalValue, LocalDate donatedOn,
                             String farmerName, String farmerLocation, String organisationId, String organisationName,
                             String organisationType, String organisationLocation, String organisationAddress,
                             String registrationNumber, String pboNumber, boolean taxReceipt) { }

    public record Summary(long donations, BigDecimal totalValue, long counterparts, long openOffers) { }
}
