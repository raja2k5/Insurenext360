package com.insurenext360.analytics.client;
import com.insurenext360.analytics.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;
import java.util.Map;
@FeignClient(
    name = "customer-service",
    configuration = FeignConfig.class
)
public interface CustomerClient {
    @GetMapping("/api/customers")
    List<Map<String, Object>> getAllCustomers();
}
