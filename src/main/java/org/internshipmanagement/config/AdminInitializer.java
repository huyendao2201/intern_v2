package org.internshipmanagement.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.internshipmanagement.model.Admin;
import org.internshipmanagement.model.User;
import org.internshipmanagement.repository.AdminRepository;
import org.internshipmanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class AdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final AdminRepository adminRepository;

    @Value("${admin.email:admin@example.com}")
    private String adminEmail;

    @Value("${admin.name:System Administrator}")
    private String adminName;

    @Value("${admin.department:IT Department}")
    private String adminDepartment;

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Checking for admin user with email: {}", adminEmail);
        
        // Check if admin user already exists
        Optional<User> existingUser = userRepository.findByEmail(adminEmail);
        
        if (existingUser.isPresent()) {
            User user = existingUser.get();
            log.info("User with email {} already exists", adminEmail);
            
            // Check if user already has ADMIN role
            if (user.getRole() == User.Role.ADMIN) {
                // Check if admin profile exists
                if (adminRepository.findByUser(user).isEmpty()) {
                    log.info("Creating admin profile for existing user");
                    createAdminProfile(user);
                } else {
                    log.info("Admin user and profile already exist");
                }
            } else {
                // Update user role to ADMIN
                log.info("Updating user role to ADMIN");
                user.setRole(User.Role.ADMIN);
                userRepository.save(user);
                
                // Create admin profile if it doesn't exist
                if (adminRepository.findByUser(user).isEmpty()) {
                    log.info("Creating admin profile");
                    createAdminProfile(user);
                }
            }
        } else {
            // Create new admin user
            log.info("Creating new admin user with email: {}", adminEmail);
            User adminUser = new User();
            adminUser.setEmail(adminEmail);
            adminUser.setName(adminName);
            adminUser.setRole(User.Role.ADMIN);
            adminUser.setGoogleId("admin-" + System.currentTimeMillis()); // Temporary Google ID
            
            User savedUser = userRepository.save(adminUser);
            log.info("Admin user created with ID: {}", savedUser.getId());
            
            // Create admin profile
            createAdminProfile(savedUser);
        }
        
        log.info("Admin initialization completed");
    }

    private void createAdminProfile(User user) {
        Admin admin = new Admin();
        admin.setUser(user);
        admin.setDepartment(adminDepartment);
        
        Admin savedAdmin = adminRepository.save(admin);
        log.info("Admin profile created with ID: {} for user: {}", savedAdmin.getId(), user.getEmail());
    }
}



