package com.insurenext360.claims.repository;
import com.insurenext360.claims.entity.Claim;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
@Repository
public interface ClaimRepository extends JpaRepository<Claim, Long> {
    List<Claim> findByCustomerId(Long customerId);
    List<Claim> findByPolicyId(Long policyId);
    List<Claim> findByStatus(Claim.ClaimStatus status);
    List<Claim> findByAssignedAdjusterId(Long adjusterId);
    Optional<Claim> findByClaimNumber(String claimNumber);
}
