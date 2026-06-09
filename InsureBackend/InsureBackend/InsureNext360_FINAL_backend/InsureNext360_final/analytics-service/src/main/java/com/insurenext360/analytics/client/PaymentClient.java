package com.insurenext360.analytics.client;
import com.insurenext360.analytics.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;
import java.util.Map;
@FeignClient(
    name = "payment-service",
    configuration = FeignConfig.class
)
public interface PaymentClient {
    @GetMapping("/api/payments")
    List<Map<String, Object>> getAllPayments();
    @GetMapping("/api/payments/invoices")
    List<Map<String, Object>> getAllInvoices();
}
