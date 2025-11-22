package org.internshipmanagement.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.internshipmanagement.model.User;
import org.internshipmanagement.repository.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final LecturerRepository lecturerRepository;
    private final CompanyRepository companyRepository;
    private final AdminRepository adminRepository;

    public Optional<User> getCurrentUser() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                log.debug("No authenticated user found");
                return Optional.empty();
            }
            
            if (authentication.getPrincipal() instanceof OAuth2User) {
                OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
                String email = oauth2User.getAttribute("email");
                
                if (email == null || email.isEmpty()) {
                    log.warn("OAuth2User has no email attribute");
                    return Optional.empty();
                }
                
                log.debug("Getting user with email: {}", email);
                Optional<User> user = userRepository.findByEmail(email);
                
                // If user not found, create a new one from OAuth2User attributes (fallback)
                if (user.isEmpty()) {
                    log.warn("User not found in database for email: {}, creating new user", email);
                    try {
                        User newUser = createUserFromOAuth2(oauth2User);
                        user = Optional.of(newUser);
                        log.info("Successfully created new user for email: {}", email);
                    } catch (Exception e) {
                        log.error("Failed to create user from OAuth2User", e);
                        return Optional.empty();
                    }
                }
                
                return user;
            }
            
            log.debug("Principal is not OAuth2User: {}", authentication.getPrincipal().getClass().getName());
            return Optional.empty();
        } catch (Exception e) {
            log.error("Error getting current user", e);
            return Optional.empty();
        }
    }

    /**
     * Create a new User from OAuth2User attributes
     */
    private User createUserFromOAuth2(OAuth2User oauth2User) {
        String email = oauth2User.getAttribute("email");
        String name = oauth2User.getAttribute("name");
        String picture = oauth2User.getAttribute("picture");
        String googleId = oauth2User.getAttribute("sub");
        
        if (email == null || email.isEmpty()) {
            throw new IllegalArgumentException("Email is required to create user");
        }
        
        User newUser = new User();
        newUser.setEmail(email);
        newUser.setName(name);
        newUser.setPicture(picture);
        newUser.setGoogleId(googleId);
        newUser.setRole(null); // User will choose role during registration
        
        log.info("Creating new user: email={}, name={}, googleId={}", email, name, googleId);
        return userRepository.save(newUser);
    }

    public User getCurrentUserOrThrow() {
        return getCurrentUser()
            .orElseThrow(() -> new RuntimeException("User not found"));
    }

    /**
     * Check if user has completed their profile based on their role
     */
    public boolean hasCompletedProfile(User user) {
        if (user.getRole() == null) {
            return false;
        }
        return switch (user.getRole()) {
            case STUDENT -> studentRepository.findByUser(user).isPresent();
            case LECTURER -> lecturerRepository.findByUser(user).isPresent();
            case COMPANY -> companyRepository.findByUser(user).isPresent();
            case ADMIN -> adminRepository.findByUser(user).isPresent();
        };
    }

    /**
     * Check if user needs to complete registration (no role set or no profile)
     */
    public boolean needsRegistration(User user) {
        if (user.getRole() == null) {
            return true;
        }
        return !hasCompletedProfile(user);
    }

    /**
     * Save or update user
     */
    public User saveUser(User user) {
        return userRepository.save(user);
    }
}

