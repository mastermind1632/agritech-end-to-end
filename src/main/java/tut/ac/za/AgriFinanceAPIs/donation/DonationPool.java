package tut.ac.za.AgriFinanceAPIs.donation;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** A drive posted by an organisation ("200 kg of maize meal for the school feeding scheme") that several farmers pledge towards together. */
@Entity
@Table(name = "donation_pools", indexes = {
        @Index(name = "idx_donation_pools_org", columnList = "organisation_id"),
        @Index(name = "idx_donation_pools_status", columnList = "status, deadline")
})
public class DonationPool {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "organisation_id", nullable = false, length = 36)
    private String organisationId;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 100)
    private String product;

    @Column(nullable = false, length = 20)
    private String unit;

    @Column(name = "target_quantity", nullable = false, precision = 12, scale = 2)
    private BigDecimal targetQuantity;

    /** Sum of pledges that are still PLEDGED or already RECEIVED. */
    @Column(name = "pledged_quantity", nullable = false, precision = 12, scale = 2)
    private BigDecimal pledgedQuantity = BigDecimal.ZERO;

    @Column(length = 500)
    private String description;

    @Column(name = "deadline")
    private LocalDate deadline;

    /** OPEN, FILLED, CLOSED or EXPIRED. */
    @Column(nullable = false, length = 20)
    private String status = "OPEN";

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public DonationPool() { }

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() { updatedAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public String getOrganisationId() { return organisationId; }
    public void setOrganisationId(String organisationId) { this.organisationId = organisationId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getProduct() { return product; }
    public void setProduct(String product) { this.product = product; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public BigDecimal getTargetQuantity() { return targetQuantity; }
    public void setTargetQuantity(BigDecimal targetQuantity) { this.targetQuantity = targetQuantity; }
    public BigDecimal getPledgedQuantity() { return pledgedQuantity; }
    public void setPledgedQuantity(BigDecimal pledgedQuantity) { this.pledgedQuantity = pledgedQuantity; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
