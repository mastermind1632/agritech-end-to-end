package tut.ac.za.AgriFinanceAPIs.donation;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** The permanent record of one completed donation. Receipts are produced from it; it is never edited afterwards. */
@Entity
@Table(name = "donation_records", indexes = {
        @Index(name = "idx_donation_records_farmer", columnList = "farmer_id"),
        @Index(name = "idx_donation_records_org", columnList = "organisation_id")
})
public class DonationRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "receipt_number", length = 30, unique = true)
    private String receiptNumber;

    /** OFFER (surplus produce) or POOL (pledge to a drive). */
    @Column(nullable = false, length = 10)
    private String source;

    @Column(name = "offer_id")
    private Long offerId;

    @Column(name = "pledge_id")
    private Long pledgeId;

    @Column(name = "farmer_id", nullable = false, length = 36)
    private String farmerId;

    @Column(name = "organisation_id", nullable = false, length = 36)
    private String organisationId;

    @Column(nullable = false, length = 100)
    private String product;

    @Column(nullable = false, length = 20)
    private String unit;

    @Column(name = "quantity", nullable = false, precision = 12, scale = 2)
    private BigDecimal quantity;

    @Column(name = "value_per_unit", nullable = false, precision = 12, scale = 2)
    private BigDecimal valuePerUnit;

    @Column(name = "total_value", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalValue;

    @Column(name = "donated_on", nullable = false)
    private LocalDate donatedOn;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public DonationRecord() { }

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) createdAt = now;
    }

    public Long getId() { return id; }
    public String getReceiptNumber() { return receiptNumber; }
    public void setReceiptNumber(String receiptNumber) { this.receiptNumber = receiptNumber; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public Long getOfferId() { return offerId; }
    public void setOfferId(Long offerId) { this.offerId = offerId; }
    public Long getPledgeId() { return pledgeId; }
    public void setPledgeId(Long pledgeId) { this.pledgeId = pledgeId; }
    public String getFarmerId() { return farmerId; }
    public void setFarmerId(String farmerId) { this.farmerId = farmerId; }
    public String getOrganisationId() { return organisationId; }
    public void setOrganisationId(String organisationId) { this.organisationId = organisationId; }
    public String getProduct() { return product; }
    public void setProduct(String product) { this.product = product; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
    public BigDecimal getValuePerUnit() { return valuePerUnit; }
    public void setValuePerUnit(BigDecimal valuePerUnit) { this.valuePerUnit = valuePerUnit; }
    public BigDecimal getTotalValue() { return totalValue; }
    public void setTotalValue(BigDecimal totalValue) { this.totalValue = totalValue; }
    public LocalDate getDonatedOn() { return donatedOn; }
    public void setDonatedOn(LocalDate donatedOn) { this.donatedOn = donatedOn; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
