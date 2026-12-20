package tut.ac.za.AgriFinanceAPIs.donation;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SurplusOfferRepository extends JpaRepository<SurplusOffer, Long> {

    /** Row lock: two organisations pressing "Collect this" at the same moment can never both win. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from SurplusOffer o where o.id = :id")
    Optional<SurplusOffer> findForUpdate(@Param("id") Long id);

    List<SurplusOffer> findByFarmerIdOrderByCreatedAtDesc(String farmerId);

    List<SurplusOffer> findByStatusOrderByCollectByAsc(String status);

    List<SurplusOffer> findByClaimedByOrderByCreatedAtDesc(String organisationId);

    List<SurplusOffer> findByStatusAndCollectByBefore(String status, LocalDate day);

    List<SurplusOffer> findByStatusAndCollectBy(String status, LocalDate day);

    long countByFarmerIdAndStatus(String farmerId, String status);
}
