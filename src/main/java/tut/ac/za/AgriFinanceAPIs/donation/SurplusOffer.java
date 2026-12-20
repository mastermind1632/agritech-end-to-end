package tut.ac.za.AgriFinanceAPIs.donation;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Produce a farmer cannot sell in time and offers to nearby organisations. OPEN -> CLAIMED -> COLLECTED, or CANCELLED, EXPIRED or SOLD (moved to a discounted Farm Market listing). */
@Entity
@Table(name = "donation_offers", indexes = {
        @Index(name = "idx_donation_offers_farmer", columnList = "farmer_id"),
        @Index(name = "idx_donation_offers_status", columnList = "status, collect_by")
})
public class SurplusOffer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "farmer_id", nullable = false, length = 36)
    private String farmerId;

    @Column(nullable = false, length = 100)
    private String product;

    @Column(length = 50)
    private String category;

    @Column(nullable = false, length = 20)
    private String unit;

    @Column(name = "quantity", nullable = false, precision = 12, scale = 2)
    private BigDecimal quantity;

    /** What one unit would normally sell for. Used for the estimated value on the receipt. */
    @Column(name = "value_per_unit", nullable = false, precision = 12, scale = 2)
    private BigDecimal valuePerUnit;

    /** Last day the produce is still good to collect. */
    @Column(name = "collect_by", nullable = false)
    private LocalDate collectBy;

    @Column(length = 150)
    private String location;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    /** Address and directions. Only shown to the organisation that claimed the offer. */
    @Column(name = "pickup_details", length = 500)
    private String pickupDetails;

    @Column(name = "condition_note", length = 300)
    private String conditionNote;

    @Column(nullable = false, length = 20)
    private String status = "OPEN";

    @Column(name = "claimed_by", length = 36)
    private String claimedBy;

    @Column(name = "claimed_at")
    private LocalDateTime claimedAt;

    @Column(name = "received_at")
    private LocalDateTime receivedAt;

    /** The Farm Market listing, when the farmer chose to sell at a discount instead. */
    @Column(name = "listing_id")
    private Long listingId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public SurplusOffer() { }

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() { updatedAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public String getFarmerId() { return farmerId; }
    public void setFarmerId(String farmerId) { this.farmerId = farmerId; }
    public String getProduct() { return product; }
    public void setProduct(String product) { this.product = product; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
    public BigDecimal getValuePerUnit() { return valuePerUnit; }
    public void setValuePerUnit(BigDecimal valuePerUnit) { this.valuePerUnit = valuePerUnit; }
    public LocalDate getCollectBy() { return collectBy; }
    public void setCollectBy(LocalDate collectBy) { this.collectBy = collectBy; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public String getPickupDetails() { return pickupDetails; }
    public void setPickupDetails(String pickupDetails) { this.pickupDetails = pickupDetails; }
    public String getConditionNote() { return conditionNote; }
    public void setConditionNote(String conditionNote) { this.conditionNote = conditionNote; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getClaimedBy() { return claimedBy; }
    public void setClaimedBy(String claimedBy) { this.claimedBy = claimedBy; }
    public LocalDateTime getClaimedAt() { return claimedAt; }
    public void setClaimedAt(LocalDateTime claimedAt) { this.claimedAt = claimedAt; }
    public LocalDateTime getReceivedAt() { return receivedAt; }
    public void setReceivedAt(LocalDateTime receivedAt) { this.receivedAt = receivedAt; }
    public Long getListingId() { return listingId; }
    public void setListingId(Long listingId) { this.listingId = listingId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
