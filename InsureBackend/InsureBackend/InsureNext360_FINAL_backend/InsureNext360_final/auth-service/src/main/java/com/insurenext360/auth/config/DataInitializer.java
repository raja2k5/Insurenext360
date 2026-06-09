package com.insurenext360.auth.config;
import com.insurenext360.auth.entity.User;
import com.insurenext360.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    @Override
    public void run(String... args) {
        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("Admin@123"))
                    .email("admin@insurenext360.com")
                    .fullName("System Administrator")
                    .phone("9999999999")
                    .role(User.Role.ADMIN)
                    .enabled(true)
                    .accountNonLocked(true)
                    .mustChangePassword(false)
                    .accountStatus(User.AccountStatus.ACTIVE)
                    .build();
            userRepository.save(admin);
            log.info("================================================");
            log.info("  Default Admin Account Created");
            log.info("  Username : admin");
            log.info("  Password : Admin@123");
            log.info("================================================");
        } else {
            User admin = userRepository.findByUsername("admin").get();
            admin.setPassword(passwordEncoder.encode("Admin@123"));
            admin.setEnabled(true);
            admin.setAccountNonLocked(true);
            admin.setMustChangePassword(false);
            admin.setAccountStatus(User.AccountStatus.ACTIVE);
            userRepository.save(admin);
            log.info("================================================");
            log.info("  Admin Password Reset on Startup");
            log.info("  Username : admin");
            log.info("  Password : Admin@123");
            log.info("================================================");
        }
    }
}
