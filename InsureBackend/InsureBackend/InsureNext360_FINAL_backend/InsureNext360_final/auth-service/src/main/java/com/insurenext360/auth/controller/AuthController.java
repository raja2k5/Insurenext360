package com.insurenext360.auth.controller;
import com.insurenext360.auth.dto.AuthDto.*;
import com.insurenext360.auth.dto.UpdateProfileRequest;
import com.insurenext360.auth.entity.AuditLog;
import com.insurenext360.auth.entity.User;
import com.insurenext360.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    @Operation(summary = "Policyholder self-registration")
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> registerPolicyholder(
            @Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.registerPolicyholder(request));
    }
    @Operation(
        summary = "Login",
        description = "Returns mustChangePassword=true for newly appointed staff. "
                + "Frontend must redirect to /change-password when this flag is true."
    )
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
    @Operation(
        summary = "Appoint a new staff member",
        description = "Admin only. System auto-generates username (e.g. AGENT1001) "
                + "and a secure temporary password. "
                + "Credentials are returned ONCE in this response — "
                + "Admin shares them with the staff member manually "
                + "(WhatsApp, phone call, printed slip). "
                + "Staff must change password on first login."
    )
    @PostMapping("/admin/appoint-staff")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StaffCredentialsResponse> appointStaff(
            @Valid @RequestBody AppointStaffRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(authService.appointStaff(request, authentication.getName()));
    }
    @Operation(
        summary = "Regenerate credentials for a staff member",
        description = "Admin only. Use when a staff member's temp password has expired "
                + "or was lost. New temp password returned ONCE."
    )
    @PostMapping("/admin/users/{userId}/regenerate-credentials")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StaffCredentialsResponse> regenerateCredentials(
            @PathVariable Long userId,
            Authentication authentication) {
        return ResponseEntity.ok(
                authService.regenerateCredentials(userId, authentication.getName()));
    }
    @Operation(summary = "Admin creates a policyholder account")
    @PostMapping("/admin/create-policyholder")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<AuthResponse> createPolicyholder(
            @Valid @RequestBody RegisterRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(
                authService.createPolicyholderByAdmin(request, authentication.getName()));
    }
    @GetMapping("/admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(authService.getAllUsers());
    }
    @GetMapping("/admin/users/role/{role}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getUsersByRole(@PathVariable User.Role role) {
        return ResponseEntity.ok(authService.getUsersByRole(role));
    }
    @PutMapping("/admin/users/{userId}/toggle-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> toggleUserStatus(
            @PathVariable Long userId, Authentication authentication) {
        authService.toggleUserStatus(userId, authentication.getName());
        return ResponseEntity.ok("User status updated successfully");
    }
    @DeleteMapping("/admin/users/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<String> deleteUser(
            @PathVariable Long userId, Authentication authentication) {
        authService.deleteUser(userId, authentication.getName());
        return ResponseEntity.ok("User deleted successfully");
    }
    @Operation(
        summary = "Change password",
        description = "Required for staff on first login (mustChangePassword=true). "
                + "After success, account status changes to ACTIVE and mustChangePassword=false. "
                + "Returns a fresh JWT token."
    )
    @PutMapping("/change-password")
    public ResponseEntity<AuthResponse> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(
                authService.changePassword(authentication.getName(), request));
    }
    @PutMapping("/profile")
    public ResponseEntity<AuthResponse> updateProfile(
            @RequestBody UpdateProfileRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(
                authService.updateProfile(authentication.getName(), request));
    }
    @GetMapping("/audit-logs")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<List<AuditLog>> getAuditLogs() {
        return ResponseEntity.ok(authService.getAuditLogs());
    }
}
