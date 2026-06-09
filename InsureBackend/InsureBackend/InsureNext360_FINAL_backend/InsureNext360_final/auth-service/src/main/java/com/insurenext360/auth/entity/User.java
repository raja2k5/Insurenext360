package com.insurenext360.auth.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String username;
    @Column(nullable = false)
    private String password;
    @Column(nullable = false, unique = true)
    private String email;
    @Column(nullable = false)
    private String fullName;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;
    @Builder.Default
    @Column(nullable = false)
    private boolean enabled = true;
    @Builder.Default
    @Column(nullable = false)
    private boolean accountNonLocked = true;
    @Builder.Default
    @Column(nullable = false)
    private boolean mustChangePassword = false;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private AccountStatus accountStatus = AccountStatus.ACTIVE;
    private LocalDateTime tempPasswordExpiresAt;
    private String phone;
    @Column(updatable = false)
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    public enum Role {
        ADMIN, AGENT, POLICYHOLDER, CLAIMS_ADJUSTER, UNDERWRITER, COMPLIANCE_OFFICER
    }
    public enum AccountStatus {
        PENDING_PASSWORD_CHANGE, ACTIVE, DISABLED
    }
}
