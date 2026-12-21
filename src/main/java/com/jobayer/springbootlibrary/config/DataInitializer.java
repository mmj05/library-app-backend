package com.jobayer.springbootlibrary.config;

import com.jobayer.springbootlibrary.dao.UserRepository;
import com.jobayer.springbootlibrary.entity.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Seeds an admin and a demo user ONLY when their credentials are supplied
 * through environment variables. Nothing is hardcoded and no password is logged.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private final String adminEmail;
    private final String adminPassword;
    private final String demoUserEmail;
    private final String demoUserPassword;

    public DataInitializer(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           @Value("${app.seed.admin-email:}") String adminEmail,
                           @Value("${app.seed.admin-password:}") String adminPassword,
                           @Value("${app.seed.demo-user-email:}") String demoUserEmail,
                           @Value("${app.seed.demo-user-password:}") String demoUserPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
        this.demoUserEmail = demoUserEmail;
        this.demoUserPassword = demoUserPassword;
    }

    @Override
    public void run(String... args) {
        seed(adminEmail, adminPassword, "Admin", User.Role.ADMIN);
        seed(demoUserEmail, demoUserPassword, "Demo", User.Role.USER);
    }

    private void seed(String email, String password, String firstName, User.Role role) {
        if (!StringUtils.hasText(email) || !StringUtils.hasText(password)) {
            return;
        }
        if (userRepository.existsByEmail(email)) {
            return;
        }
        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setFirstName(firstName);
        user.setLastName("User");
        user.setRole(role);
        userRepository.save(user);
        log.info("Seeded {} account {}", role, email);
    }
}
