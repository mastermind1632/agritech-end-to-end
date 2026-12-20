package tut.ac.za.AgriFinanceAPIs.donation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface PoolPledgeRepository extends JpaRepository<PoolPledge, Long> {
    List<PoolPledge> findByPoolIdOrderByCreatedAtAsc(Long poolId);

    List<PoolPledge> findByFarmerIdOrderByCreatedAtDesc(String farmerId);

    List<PoolPledge> findByPoolIdInAndStatus(Collection<Long> poolIds, String status);
}
