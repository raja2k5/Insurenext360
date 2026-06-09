package com.insurenext360.auth.service;
import com.insurenext360.auth.dto.AuthDto.*;
import com.insurenext360.auth.dto.UpdateProfileRequest;
import com.insurenext360.auth.entity.AuditLog;
import com.insurenext360.auth.entity.User;
import com.insurenext360.auth.repository.AuditLogRepository;
import com.insurenext360.auth.repository.UserRepository;
import com.insurenext360.auth.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    private final UserRepository userRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    @Value("${auth.temp-password.expiry-hours:72}")
    private int tempPasswordExpiryHours;
    private static final String UPPER = "ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final String LOWER = "abcdefghjkmnpqrstuvwxyz";
    private static final String DIGITS = "23456789";
    private static final String SPECIAL = "@#$!";
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final AtomicLong agentCounter = new AtomicLong(1000);
    private static final AtomicLong adjusterCounter = new AtomicLong(1000);
    private static final AtomicLong underwriterCounter = new AtomicLong(1000);
    private static final AtomicLong complianceCounter = new AtomicLong(1000);
    @Transactional
    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(), request.getPassword()));
        } catch (DisabledException e) {
            throw new RuntimeException("Your account has been disabled. Contact administrator.");
        } catch (LockedException e) {
            throw new RuntimeException("Your account is locked. Contact administrator.");
        } catch (BadCredentialsException e) {
            saveAuditLog(null, request.getUsername(), "LOGIN_FAILED", "Bad credentials");
            throw new RuntimeException("Invalid username or password");
        }
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (user.isMustChangePassword() && user.getTempPasswordExpiresAt() != null
                && LocalDateTime.now().isAfter(user.getTempPasswordExpiresAt())) {
            saveAuditLog(user.getId(), user.getUsername(),
                    "LOGIN_FAILED", "Temporary password expired");
            throw new RuntimeException(
                    "Your temporary password has expired. "
                    + "Please ask the Administrator to regenerate your credentials.");
        }
        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
        String token = jwtUtil.generateToken(userDetails, user.getId(), user.getRole().name());
        saveAuditLog(user.getId(), user.getUsername(), "LOGIN_SUCCESS",
                "Login successful | mustChangePassword=" + user.isMustChangePassword());
        return AuthResponse.builder()
                .token(token)
                .username(user.getUsername())
                .role(user.getRole().name())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .userId(user.getId())
                .accountStatus(user.getAccountStatus().name())
                .mustChangePassword(user.isMustChangePassword())
                .message(user.isMustChangePassword()
                        ? "You must change your password before accessing the system."
                        : "Login successful")
                .build();
    }
    @Transactional
    public AuthResponse registerPolicyholder(RegisterRequest request) {
        validateNewUsername(request.getUsername());
        if (request.getEmail() == null || request.getEmail().isBlank())
            throw new RuntimeException("Email is required");
        validateNewEmail(request.getEmail());
        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .role(User.Role.POLICYHOLDER)
                .enabled(true)
                .accountNonLocked(true)
                .mustChangePassword(false)
                .accountStatus(User.AccountStatus.ACTIVE)
                .build();
        User saved = userRepository.save(user);
        saveAuditLog(saved.getId(), saved.getUsername(),
                "REGISTRATION", "Policyholder self-registered");
        UserDetails userDetails = userDetailsService.loadUserByUsername(saved.getUsername());
        String token = jwtUtil.generateToken(userDetails, saved.getId(), saved.getRole().name());
        return AuthResponse.builder()
                .token(token)
                .username(saved.getUsername())
                .role(saved.getRole().name())
                .fullName(saved.getFullName())
                .email(saved.getEmail())
                .phone(saved.getPhone())
                .userId(saved.getId())
                .accountStatus(saved.getAccountStatus().name())
                .mustChangePassword(false)
                .message("Registration successful")
                .build();
    }
    @Transactional
    public StaffCredentialsResponse appointStaff(AppointStaffRequest request,
            String adminUsername) {
        if (request.getRole() == null
                || request.getRole() == User.Role.ADMIN
                || request.getRole() == User.Role.POLICYHOLDER) {
            throw new RuntimeException(
                    "Admin can only appoint: AGENT, CLAIMS_ADJUSTER, UNDERWRITER, COMPLIANCE_OFFICER");
        }
        String username = (request.getPreferredUsername() != null
                && !request.getPreferredUsername().isBlank())
                ? request.getPreferredUsername().toUpperCase().trim()
                : generateUsername(request.getRole());
        validateNewUsername(username);
        if (request.getEmail() == null || request.getEmail().isBlank())
            throw new RuntimeException("Email is required");
        validateNewEmail(request.getEmail());
        String tempPassword = generateTemporaryPassword();
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(tempPasswordExpiryHours);
        User user = User.builder()
                .username(username)
                .password(passwordEncoder.encode(tempPassword))
                .email(request.getEmail())
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .role(request.getRole())
                .enabled(true)
                .accountNonLocked(true)
                .mustChangePassword(true)
                .accountStatus(User.AccountStatus.PENDING_PASSWORD_CHANGE)
                .tempPasswordExpiresAt(expiresAt)
                .build();
        User saved = userRepository.save(user);
        saveAuditLog(saved.getId(), saved.getUsername(),
                "STAFF_APPOINTED",
                "Appointed by Admin: " + adminUsername
                + " | Role: " + request.getRole()
                + " | mustChangePassword=true"
                + " | tempExpiry=" + expiresAt);
        log.info("Staff appointed: {} | Role: {} | By: {}",
                username, request.getRole(), adminUsername);
        return StaffCredentialsResponse.builder()
                .userId(saved.getId())
                .username(saved.getUsername())
                .temporaryPassword(tempPassword)
                .fullName(saved.getFullName())
                .role(saved.getRole().name())
                .accountStatus(saved.getAccountStatus().name())
                .tempPasswordExpiresAt(expiresAt.toString())
                .message("Staff account created successfully.")
                .adminNote("Share these credentials with " + saved.getFullName()
                        + " via WhatsApp, phone call, or printed slip. "
                        + "Credentials expire in " + tempPasswordExpiryHours + " hours. "
                        + "This is the only time the temporary password is shown.")
                .build();
    }
    @Transactional
    public StaffCredentialsResponse regenerateCredentials(Long userId, String adminUsername) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        if (user.getRole() == User.Role.ADMIN || user.getRole() == User.Role.POLICYHOLDER) {
            throw new RuntimeException("Cannot regenerate credentials for this role.");
        }
        String tempPassword = generateTemporaryPassword();
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(tempPasswordExpiryHours);
        user.setPassword(passwordEncoder.encode(tempPassword));
        user.setMustChangePassword(true);
        user.setAccountStatus(User.AccountStatus.PENDING_PASSWORD_CHANGE);
        user.setTempPasswordExpiresAt(expiresAt);
        userRepository.save(user);
        saveAuditLog(userId, user.getUsername(),
                "CREDENTIALS_REGENERATED",
                "Regenerated by Admin: " + adminUsername);
        return StaffCredentialsResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .temporaryPassword(tempPassword)
                .fullName(user.getFullName())
                .role(user.getRole().name())
                .accountStatus(user.getAccountStatus().name())
                .tempPasswordExpiresAt(expiresAt.toString())
                .message("Credentials regenerated successfully.")
                .adminNote("Share the new temporary password with " + user.getFullName()
                        + ". Expires in " + tempPasswordExpiryHours + " hours.")
                .build();
    }
    @Transactional
    public AuthResponse changePassword(String username, ChangePasswordRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new RuntimeException("Current password is incorrect");
        }
        if (request.getOldPassword().equals(request.getNewPassword())) {
            throw new RuntimeException(
                    "New password must be different from the temporary password");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setMustChangePassword(false);
        user.setAccountStatus(User.AccountStatus.ACTIVE);
        user.setTempPasswordExpiresAt(null);
        userRepository.save(user);
        saveAuditLog(user.getId(), username,
                "PASSWORD_CHANGED",
                "Password changed successfully — account now ACTIVE");
        log.info("Password changed for user: {} — account is now ACTIVE", username);
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        String token = jwtUtil.generateToken(userDetails, user.getId(), user.getRole().name());
        return AuthResponse.builder()
                .token(token)
                .username(user.getUsername())
                .role(user.getRole().name())
                .fullName(user.getFullName())
                .userId(user.getId())
                .accountStatus(User.AccountStatus.ACTIVE.name())
                .mustChangePassword(false)
                .message("Password changed successfully. Welcome to InsureNext360!")
                .build();
    }
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapToUserResponse).collect(Collectors.toList());
    }
    @Transactional(readOnly = true)
    public List<UserResponse> getUsersByRole(User.Role role) {
        return userRepository.findByRole(role).stream()
                .map(this::mapToUserResponse).collect(Collectors.toList());
    }
    @Transactional
    public void toggleUserStatus(Long userId, String adminUsername) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        boolean newEnabled = !user.isEnabled();
        user.setEnabled(newEnabled);
        user.setAccountStatus(newEnabled
                ? User.AccountStatus.ACTIVE : User.AccountStatus.DISABLED);
        userRepository.save(user);
        saveAuditLog(userId, user.getUsername(), "STATUS_CHANGED",
                "Toggled by Admin: " + adminUsername + " → enabled=" + newEnabled);
    }
    @Transactional
    public void deleteUser(Long userId, String adminUsername) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (user.getUsername().equals(adminUsername))
            throw new RuntimeException("You cannot delete your own account");
        if (user.getRole() == User.Role.ADMIN)
            throw new RuntimeException("Admin accounts cannot be deleted");
        String deletedUsername = user.getUsername();
        userRepository.deleteById(userId);
        saveAuditLog(userId, adminUsername, "USER_DELETED",
                "Deleted by Admin: " + adminUsername + " | User: " + deletedUsername);
    }
    @Transactional
    public AuthResponse updateProfile(String username, UpdateProfileRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (request.getFullName() != null && !request.getFullName().isBlank())
            user.setFullName(request.getFullName());
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            if (!request.getEmail().equals(user.getEmail())
                    && userRepository.existsByEmail(request.getEmail()))
                throw new RuntimeException("Email already in use");
            user.setEmail(request.getEmail());
        }
        if (request.getPhone() != null) user.setPhone(request.getPhone());
        User saved = userRepository.save(user);
        saveAuditLog(saved.getId(), username, "PROFILE_UPDATED", "Updated by: " + username);
        return AuthResponse.builder()
                .userId(saved.getId()).username(saved.getUsername())
                .fullName(saved.getFullName()).email(saved.getEmail())
                .phone(saved.getPhone()).role(saved.getRole().name())
                .accountStatus(saved.getAccountStatus().name())
                .mustChangePassword(saved.isMustChangePassword())
                .message("Profile updated successfully").build();
    }
    @Transactional(readOnly = true)
    public List<AuditLog> getAuditLogs() {
        return auditLogRepository.findAll();
    }
    @Transactional
    public AuthResponse createPolicyholderByAdmin(RegisterRequest request,
            String adminUsername) {
        validateNewUsername(request.getUsername());
        if (request.getEmail() == null || request.getEmail().isBlank())
            throw new RuntimeException("Email is required");
        validateNewEmail(request.getEmail());
        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .role(User.Role.POLICYHOLDER)
                .enabled(true).accountNonLocked(true)
                .mustChangePassword(false)
                .accountStatus(User.AccountStatus.ACTIVE)
                .build();
        User saved = userRepository.save(user);
        saveAuditLog(saved.getId(), adminUsername, "POLICYHOLDER_CREATED",
                "Created by Admin: " + adminUsername);
        return AuthResponse.builder()
                .userId(saved.getId()).username(saved.getUsername())
                .role(saved.getRole().name()).fullName(saved.getFullName())
                .accountStatus(User.AccountStatus.ACTIVE.name())
                .mustChangePassword(false)
                .message("Policyholder account created").build();
    }
    private String generateUsername(User.Role role) {
        String prefix;
        long number;
        switch (role) {
            case AGENT:
                prefix = "AGENT";
                number = agentCounter.incrementAndGet();
                break;
            case CLAIMS_ADJUSTER:
                prefix = "ADJUSTER";
                number = adjusterCounter.incrementAndGet();
                break;
            case UNDERWRITER:
                prefix = "UNDERWRITER";
                number = underwriterCounter.incrementAndGet();
                break;
            case COMPLIANCE_OFFICER:
                prefix = "COMPLIANCE";
                number = complianceCounter.incrementAndGet();
                break;
            default:
                prefix = "STAFF";
                number = System.currentTimeMillis() % 9999;
        }
        String candidate = prefix + number;
        while (userRepository.existsByUsername(candidate)) {
            candidate = prefix + (number++);
        }
        return candidate;
    }
    private String generateTemporaryPassword() {
        StringBuilder sb = new StringBuilder();
        sb.append(UPPER.charAt(RANDOM.nextInt(UPPER.length())));
        sb.append(LOWER.charAt(RANDOM.nextInt(LOWER.length())));
        sb.append(SPECIAL.charAt(RANDOM.nextInt(SPECIAL.length())));
        sb.append(DIGITS.charAt(RANDOM.nextInt(DIGITS.length())));
        sb.append(DIGITS.charAt(RANDOM.nextInt(DIGITS.length())));
        String all = UPPER + LOWER + DIGITS + SPECIAL;
        for (int i = 0; i < 3; i++) {
            sb.append(all.charAt(RANDOM.nextInt(all.length())));
        }
        char[] chars = sb.toString().toCharArray();
        for (int i = chars.length - 1; i > 0; i--) {
            int j = RANDOM.nextInt(i + 1);
            char tmp = chars[i]; chars[i] = chars[j]; chars[j] = tmp;
        }
        return new String(chars);
    }
    private void validateNewUsername(String username) {
        if (userRepository.existsByUsername(username))
            throw new RuntimeException("Username already exists: " + username);
    }
    private void validateNewEmail(String email) {
        if (userRepository.existsByEmail(email))
            throw new RuntimeException("Email already exists: " + email);
    }
    private void saveAuditLog(Long userId, String username,
            String action, String details) {
        auditLogRepository.save(AuditLog.builder()
                .userId(userId).username(username)
                .action(action).details(details).build());
    }
    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .phone(user.getPhone())
                .role(user.getRole().name())
                .enabled(user.isEnabled())
                .accountStatus(user.getAccountStatus().name())
                .mustChangePassword(user.isMustChangePassword())
                .createdAt(user.getCreatedAt() != null
                        ? user.getCreatedAt().toString() : null)
                .build();
    }
}
