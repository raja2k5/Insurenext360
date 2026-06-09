package com.insurenext360.customer.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
@Entity
@Table(name = "customers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private Long userId; 
    @Column(nullable = false)
    private String fullName;
    private LocalDate dateOfBirth;
    @Column(unique = true)
    private String email;
    private String phone;
    private String address;
    private String city;
    private String state;
    private String pincode;
    @Enumerated(EnumType.STRING)
    private KycStatus kycStatus;
    private String kycDocumentType;
    private String kycDocumentNumber;
    private String kycDocumentPath;  
    @Column(updatable = false)
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (kycStatus == null) kycStatus = KycStatus.PENDING;
    }
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    public enum KycStatus {
        PENDING, UPLOADED, VERIFIED, REJECTED
    }
}
