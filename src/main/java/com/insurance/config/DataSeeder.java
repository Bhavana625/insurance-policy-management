package com.insurance.config;

import com.insurance.model.Policy;
import com.insurance.model.PolicyType;
import com.insurance.model.Role;
import com.insurance.model.User;
import com.insurance.repository.PolicyRepository;
import com.insurance.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/** Creates a default admin and three sample policies on first start. */
@Component
public class DataSeeder implements CommandLineRunner {

    public static final String ADMIN_EMAIL = "admin@insurance.com";
    public static final String ADMIN_PASSWORD = "admin123";

    private final UserRepository userRepository;
    private final PolicyRepository policyRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, PolicyRepository policyRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.policyRepository = policyRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail(ADMIN_EMAIL)) {
            userRepository.save(new User("System Admin", ADMIN_EMAIL,
                    passwordEncoder.encode(ADMIN_PASSWORD), 40, Role.ADMIN));
        }
        if (policyRepository.count() == 0) {
            policyRepository.saveAll(List.of(
                new Policy("Health Shield", PolicyType.HEALTH,
                    "Covers hospital stays, surgery and day-care treatment.",
                    new BigDecimal("8000"), new BigDecimal("500000"), 1),
                new Policy("Life Secure Term", PolicyType.LIFE,
                    "Pays the full sum assured to your nominee.",
                    new BigDecimal("6000"), new BigDecimal("5000000"), 20),
                new Policy("Drive Safe Motor", PolicyType.VEHICLE,
                    "Covers damage to your vehicle and third-party liability.",
                    new BigDecimal("4500"), new BigDecimal("300000"), 1)));
        }
    }
}
