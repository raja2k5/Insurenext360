package com.insurenext360.customer.dto;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;
public class CustomerDto {
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateCustomerRequest {
        @NotNull(message = "User ID is required")
        private Long userId;
        @NotBlank(message = "Full name is required")
        private String fullName;
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate dateOfBirth;
        @Email
        private String email;
        private String phone;
        private String address;
        private String city;
        private String state;
        private String pincode;
    }
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UpdateCustomerRequest {
        private String fullName;
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate dateOfBirth;
        private String phone;
        private String address;
        private String city;
        private String state;
        private String pincode;
    }
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class KycRequest {
        @NotBlank(message = "Document type is required")
        private String documentType;
        @NotBlank(message = "Document number is required")
        private String documentNumber;
    }
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CustomerResponse {
        private Long id;
        private Long userId;
        private String fullName;
        private String dateOfBirth;
        private String email;
        private String phone;
        private String address;
        private String city;
        private String state;
        private String pincode;
        private String kycStatus;
        private String kycDocumentType;
        private String kycDocumentNumber;
        private boolean kycDocumentUploaded;
        private String createdAt;
    }
}
