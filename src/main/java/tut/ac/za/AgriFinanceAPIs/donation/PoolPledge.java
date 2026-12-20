package tut.ac.za.AgriFinanceAPIs.donation;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** One farmer's promise to a pool. The organisation marks it RECEIVED at drop-off, which creates the donation record. */
@Entity
@Table(name = "donation_pledges", indexes = {
        @Index(name = "idx_donation_pledges_pool", columnList = "pool_id"),
        @Index(name = "idx_donation_pledges_farmer", columnList = "farmer_id")
})
public class PoolPledge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pool_id", nullable = false)
    private Long poolId;

    @Column(name = "farmer_id", nullable = false, length = 36)
    private String farmerId;

    @Column(name = "quantity", nullable = false, precision = 12, scale = 2)
    private BigDecimal quantity;

    @Column(name = "value_per_unit", nullable = false, precision = 12, scale = 2)
    private BigDecimal valuePerUnit;

    /** PLEDGED, RECEIVED or CANCELLED. */
    @Column(nullable = false, length = 20)
    private String status = "PLEDGED";

    @Column(name = "received_at")
    private LocalDateTime receivedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public PoolPledge() { }

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) createdAt = now;
    }

    public Long getId() { return id; }
    public Long getPoolId() { return poolId; }
    public void setPoolId(Long poolId) { this.poolId = poolId; }
    public String getFarmerId() { return farmerId; }
    public void setFarmerId(String farmerId) { this.farmerId = farmerId; }
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
    public BigDecimal getValuePerUnit() { return valuePerUnit; }
    public void setValuePerUnit(BigDecimal valuePerUnit) { this.valuePerUnit = valuePerUnit; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getReceivedAt() { return receivedAt; }
    public void setReceivedAt(LocalDateTime receivedAt) { this.receivedAt = receivedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
