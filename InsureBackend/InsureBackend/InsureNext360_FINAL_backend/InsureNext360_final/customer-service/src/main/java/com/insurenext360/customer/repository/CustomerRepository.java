package com.insurenext360.customer.repository;
import com.insurenext360.customer.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByUserId(Long userId);
    Optional<Customer> findByEmail(String email);
    List<Customer> findByKycStatus(Customer.KycStatus status);
    boolean existsByUserId(Long userId);
}
