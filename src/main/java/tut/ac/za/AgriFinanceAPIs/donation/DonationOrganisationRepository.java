package tut.ac.za.AgriFinanceAPIs.donation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DonationOrganisationRepository extends JpaRepository<DonationOrganisation, String> {
    List<DonationOrganisation> findByVerifiedTrue();

    List<DonationOrganisation> findAllByOrderByCreatedAtDesc();
}
