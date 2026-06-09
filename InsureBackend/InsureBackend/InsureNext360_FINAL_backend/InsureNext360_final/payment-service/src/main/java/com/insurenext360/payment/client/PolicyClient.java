package com.insurenext360.payment.client;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.Map;
@FeignClient(name = "policy-service")
public interface PolicyClient {
    @PutMapping("/api/policies/number/{policyNumber}/status")
    Map<String, Object> activatePolicy(
            @PathVariable String policyNumber,
            @RequestBody Map<String, Object> request);
    @PutMapping("/api/policies/{id}/extend")
    Map<String, Object> extendPolicy(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int years);
}
