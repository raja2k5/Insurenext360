package com.insurenext360.policy.repository;
import com.insurenext360.policy.entity.Policy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
@Repository
public interface PolicyRepository extends JpaRepository<Policy, Long> {
    List<Policy> findByCustomerId(Long customerId);
    Optional<Policy> findByPolicyNumber(String policyNumber);
    List<Policy> findByStatus(Policy.PolicyStatus status);
    List<Policy> findByAgentId(Long agentId);
    List<Policy> findByPolicyType(Policy.PolicyType policyType);
    boolean existsByCustomerIdAndPolicyTypeAndStatusIn(
            Long customerId,
            Policy.PolicyType policyType,
            List<Policy.PolicyStatus> statuses);
}
