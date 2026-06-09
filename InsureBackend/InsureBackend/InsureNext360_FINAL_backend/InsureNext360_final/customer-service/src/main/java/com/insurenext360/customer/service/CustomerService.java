package com.insurenext360.customer.service;
import com.insurenext360.customer.dto.CustomerDto.*;
import com.insurenext360.customer.entity.Customer;
import com.insurenext360.customer.repository.CustomerRepository;
import com.insurenext360.customer.client.NotificationClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerService {
    private final CustomerRepository customerRepository;
    private final NotificationClient notificationClient;
    @Value("${file.upload.kyc-dir:./uploads/kyc}")
    private String kycUploadDir;
    @Transactional
    public CustomerResponse createCustomerProfile(CreateCustomerRequest request) {
        if (customerRepository.existsByUserId(request.getUserId())) {
            throw new RuntimeException(
                    "Customer profile already exists for userId: " + request.getUserId());
        }
        Customer customer = Customer.builder()
                .userId(request.getUserId())
                .fullName(request.getFullName())
                .dateOfBirth(request.getDateOfBirth())
                .email(request.getEmail())
                .phone(request.getPhone())
                .address(request.getAddress())
                .city(request.getCity())
                .state(request.getState())
                .pincode(request.getPincode())
                .kycStatus(Customer.KycStatus.PENDING)
                .build();
        CustomerResponse saved = mapToResponse(customerRepository.save(customer));
        sendNotification(saved.getUserId(), saved.getEmail(), saved.getFullName(),
                "Welcome to InsureNext360 — Profile Created",
                "Your customer profile has been successfully created."
                + "<br><br><strong>Name:</strong> " + saved.getFullName()
                + "<br><strong>Customer ID:</strong> " + saved.getId()
                + "<br><br>You can now upload your KYC documents and purchase insurance policies.",
                "CUSTOMER_CREATED");
        return saved;
    }
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerByUserId(Long userId) {
        Customer customer = customerRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException(
                        "Customer not found for userId: " + userId));
        return mapToResponse(customer);
    }
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found: " + id));
        return mapToResponse(customer);
    }
    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(this::mapToResponse).collect(Collectors.toList());
    }
    @Transactional(readOnly = true)
    public List<CustomerResponse> getCustomersByKycStatus(Customer.KycStatus status) {
        return customerRepository.findByKycStatus(status).stream()
                .map(this::mapToResponse).collect(Collectors.toList());
    }
    @Transactional
    public CustomerResponse updateCustomer(Long id, UpdateCustomerRequest request) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        if (request.getFullName() != null) customer.setFullName(request.getFullName());
        if (request.getDateOfBirth() != null) customer.setDateOfBirth(request.getDateOfBirth());
        if (request.getPhone() != null) customer.setPhone(request.getPhone());
        if (request.getAddress() != null) customer.setAddress(request.getAddress());
        if (request.getCity() != null) customer.setCity(request.getCity());
        if (request.getState() != null) customer.setState(request.getState());
        if (request.getPincode() != null) customer.setPincode(request.getPincode());
        return mapToResponse(customerRepository.save(customer));
    }
    @Transactional
    public CustomerResponse uploadKycDocument(Long customerId,
            KycRequest kycRequest, MultipartFile file) throws IOException {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        Path uploadPath = Paths.get(kycUploadDir)
                .toAbsolutePath().normalize();
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) originalFilename = "document";
        String filename = "kyc_" + customerId + "_"
                + System.currentTimeMillis() + "_" + originalFilename;
        Path filePath = uploadPath.resolve(filename);
        Files.copy(file.getInputStream(), filePath,
                StandardCopyOption.REPLACE_EXISTING);
        customer.setKycDocumentType(kycRequest.getDocumentType());
        customer.setKycDocumentNumber(kycRequest.getDocumentNumber());
        customer.setKycDocumentPath(filePath.toAbsolutePath().toString());
        customer.setKycStatus(Customer.KycStatus.UPLOADED);
        return mapToResponse(customerRepository.save(customer));
    }
    @Transactional(readOnly = true)
    public String getKycDocumentPath(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        if (customer.getKycDocumentPath() == null) {
            throw new RuntimeException(
                    "No KYC document uploaded for this customer");
        }
        return customer.getKycDocumentPath();
    }
    @Transactional
    public CustomerResponse updateKycStatus(Long customerId,
            Customer.KycStatus status) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        customer.setKycStatus(status);
        CustomerResponse saved = mapToResponse(customerRepository.save(customer));
        if (status == Customer.KycStatus.VERIFIED) {
            sendNotification(saved.getUserId(), saved.getEmail(), saved.getFullName(),
                    "✅ KYC Verified — You Can Now Buy Policies",
                    "Your identity has been successfully verified."
                    + "<br><br><strong>KYC Status:</strong> VERIFIED ✅"
                    + "<br><br>You are now eligible to purchase insurance policies on InsureNext360.",
                    "KYC_VERIFIED");
        } else if (status == Customer.KycStatus.REJECTED) {
            sendNotification(saved.getUserId(), saved.getEmail(), saved.getFullName(),
                    "❌ KYC Rejected — Please Re-upload Documents",
                    "Your KYC documents could not be verified."
                    + "<br><br><strong>KYC Status:</strong> REJECTED ❌"
                    + "<br><br>Please log in and upload a clear, valid government-issued ID document.",
                    "KYC_REJECTED");
        }
        return saved;
    }
    @Async
    public void sendNotification(Long userId, String email, String name,
            String subject, String message, String category) {
        if (email == null || email.isBlank()) return;
        try {
            Map<String, Object> notif = new HashMap<>();
            notif.put("userId",         userId);
            notif.put("recipientEmail", email);
            notif.put("recipientName",  name != null ? name : "Valued Customer");
            notif.put("subject",        subject);
            notif.put("message",        message);
            notif.put("category",       category);
            notif.put("channel",        "EMAIL");
            notificationClient.sendNotification(notif);
        } catch (Exception e) {
            log.warn("Failed to send notification [{}]: {}", category, e.getMessage());
        }
    }
    private CustomerResponse mapToResponse(Customer c) {
        return CustomerResponse.builder()
                .id(c.getId())
                .userId(c.getUserId())
                .fullName(c.getFullName())
                .dateOfBirth(c.getDateOfBirth() != null
                        ? c.getDateOfBirth().toString() : null)
                .email(c.getEmail())
                .phone(c.getPhone())
                .address(c.getAddress())
                .city(c.getCity())
                .state(c.getState())
                .pincode(c.getPincode())
                .kycStatus(c.getKycStatus() != null
                        ? c.getKycStatus().name() : null)
                .kycDocumentType(c.getKycDocumentType())
                .kycDocumentNumber(c.getKycDocumentNumber())
                .kycDocumentUploaded(c.getKycDocumentPath() != null)
                .createdAt(c.getCreatedAt() != null
                        ? c.getCreatedAt().toString() : null)
                .build();
    }
}
