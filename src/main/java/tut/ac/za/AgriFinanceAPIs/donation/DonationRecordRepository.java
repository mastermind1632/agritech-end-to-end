package tut.ac.za.AgriFinanceAPIs.donation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface DonationRecordRepository extends JpaRepository<DonationRecord, Long> {
    List<DonationRecord> findByFarmerIdOrderByDonatedOnDescIdDesc(String farmerId);

    List<DonationRecord> findByOrganisationIdOrderByDonatedOnDescIdDesc(String organisationId);

    List<DonationRecord> findBySourceAndOfferIdIn(String source, Collection<Long> offerIds);

    List<DonationRecord> findBySourceAndPledgeIdIn(String source, Collection<Long> pledgeIds);
}
