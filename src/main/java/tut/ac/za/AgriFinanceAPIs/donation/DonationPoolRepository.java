package tut.ac.za.AgriFinanceAPIs.donation;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DonationPoolRepository extends JpaRepository<DonationPool, Long> {

    /** Row lock: pledges are counted one at a time, so a drive can never go past its target. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from DonationPool p where p.id = :id")
    Optional<DonationPool> findForUpdate(@Param("id") Long id);

    List<DonationPool> findByStatusOrderByDeadlineAscCreatedAtDesc(String status);

    List<DonationPool> findByOrganisationIdOrderByCreatedAtDesc(String organisationId);

    List<DonationPool> findByStatusAndDeadlineBefore(String status, LocalDate day);
}
