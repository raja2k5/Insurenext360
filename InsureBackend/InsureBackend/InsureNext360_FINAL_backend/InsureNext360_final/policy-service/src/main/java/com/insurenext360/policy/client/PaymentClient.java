package com.insurenext360.policy.client;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.Map;
@FeignClient(name = "payment-service")
public interface PaymentClient {
    @PostMapping("/api/payments/invoices")
    Map<String, Object> createInvoice(@RequestBody Map<String, Object> request);
}
