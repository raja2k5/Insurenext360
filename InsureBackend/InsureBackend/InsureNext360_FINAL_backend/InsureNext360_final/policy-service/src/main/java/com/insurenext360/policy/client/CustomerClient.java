package com.insurenext360.policy.client;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
@FeignClient(name = "customer-service")
public interface CustomerClient {
    @GetMapping("/api/customers/{id}")
    CustomerInfo getCustomerById(@PathVariable Long id);
    class CustomerInfo {
        private Long id;
        private String fullName;
        private String email;
        private String phone;
        private String kycStatus;
        public Long getId()            { return id; }
        public String getFullName()    { return fullName; }
        public String getEmail()       { return email; }
        public String getPhone()       { return phone; }
        public String getKycStatus()   { return kycStatus; }
        public void setId(Long id)                   { this.id = id; }
        public void setFullName(String fullName)     { this.fullName = fullName; }
        public void setEmail(String email)           { this.email = email; }
        public void setPhone(String phone)           { this.phone = phone; }
        public void setKycStatus(String kycStatus)   { this.kycStatus = kycStatus; }
    }
}
