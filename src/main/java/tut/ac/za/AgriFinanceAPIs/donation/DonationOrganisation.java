package tut.ac.za.AgriFinanceAPIs.donation;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** A community organisation (orphanage, school, shelter, food bank) that can receive donated produce. One per CHARITY account; an administrator verifies it before it is told about any offer. */
@Entity
@Table(name = "donation_organisations")
public class DonationOrganisation {

    @Id
    @Column(name = "farmer_id", length = 36)
    private String farmerId;

    /** ORPHANAGE, SCHOOL, SHELTER, FOOD_BANK or OTHER. */
    @Column(name = "org_type", nullable = false, length = 20)
    private String orgType = "OTHER";

    /** NPO / company registration number, shown to the administrator who verifies the organisation. */
    @Column(name = "registration_number", length = 40)
    private String registrationNumber;

    /** SARS public benefit organisation number. Only when this is present can a receipt mention Section 18A. */
    @Column(name = "pbo_number", length = 40)
    private String pboNumber;

    @Column(length = 200)
    private String address;

    /** Town or area, typed the same way farmers type their location. */
    @Column(length = 150)
    private String location;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    /** How far the organisation can travel to collect. */
    @Column(name = "service_radius_km", nullable = false)
    private int serviceRadiusKm = 50;

    @Column(length = 500)
    private String about;

    @Column(nullable = false)
    private boolean verified;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(name = "verified_by", length = 36)
    private String verifiedBy;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public DonationOrganisation() { }

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() { updatedAt = LocalDateTime.now(); }

    public String getFarmerId() { return farmerId; }
    public void setFarmerId(String farmerId) { this.farmerId = farmerId; }
    public String getOrgType() { return orgType; }
    public void setOrgType(String orgType) { this.orgType = orgType; }
    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
    public String getPboNumber() { return pboNumber; }
    public void setPboNumber(String pboNumber) { this.pboNumber = pboNumber; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public int getServiceRadiusKm() { return serviceRadiusKm; }
    public void setServiceRadiusKm(int serviceRadiusKm) { this.serviceRadiusKm = serviceRadiusKm; }
    public String getAbout() { return about; }
    public void setAbout(String about) { this.about = about; }
    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }
    public LocalDateTime getVerifiedAt() { return verifiedAt; }
    public void setVerifiedAt(LocalDateTime verifiedAt) { this.verifiedAt = verifiedAt; }
    public String getVerifiedBy() { return verifiedBy; }
    public void setVerifiedBy(String verifiedBy) { this.verifiedBy = verifiedBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
