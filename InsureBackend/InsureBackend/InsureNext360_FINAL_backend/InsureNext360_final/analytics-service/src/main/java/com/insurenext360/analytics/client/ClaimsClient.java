package com.insurenext360.analytics.client;
import com.insurenext360.analytics.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;
import java.util.Map;
@FeignClient(
    name = "claims-service",
    configuration = FeignConfig.class
)
public interface ClaimsClient {
    @GetMapping("/api/claims")
    List<Map<String, Object>> getAllClaims();
}
