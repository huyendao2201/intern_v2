package org.internshipmanagement.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.internshipmanagement.model.User;
import org.internshipmanagement.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class OAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oauth2User = super.loadUser(userRequest);
        
        try {
            return processOAuth2User(oauth2User, userRequest);
        } catch (Exception e) {
            log.error("Error processing OAuth2 user", e);
            throw new OAuth2AuthenticationException("Error processing OAuth2 user");
        }
    }

    private OAuth2User processOAuth2User(OAuth2User oauth2User, OAuth2UserRequest userRequest) {
        Map<String, Object> attributes = oauth2User.getAttributes();
        
        log.debug("Processing OAuth2 user with attributes: {}", attributes.keySet());
        
        String email = (String) attributes.get("email");
        String name = (String) attributes.get("name");
        String picture = (String) attributes.get("picture");
        String googleId = (String) attributes.get("sub");

        if (email == null || email.isEmpty()) {
            log.error("Email is missing from OAuth2 attributes");
            throw new OAuth2AuthenticationException("Email is required but not provided");
        }

        log.info("Processing OAuth2 login for email: {}", email);

        User user = userRepository.findByEmail(email)
            .orElseGet(() -> {
                log.info("Creating new user for email: {}", email);
                User newUser = new User();
                newUser.setEmail(email);
                newUser.setName(name);
                newUser.setPicture(picture);
                newUser.setGoogleId(googleId);
                // Don't set role yet - user will choose during registration
                newUser.setRole(null);
                User savedUser = userRepository.save(newUser);
                // Flush to ensure user is persisted immediately
                userRepository.flush();
                log.info("Successfully created and saved new user with id: {} for email: {}", savedUser.getId(), email);
                return savedUser;
            });

        log.debug("Found user: {} (role: {})", user.getEmail(), user.getRole());

        // Update user info if changed
        boolean updated = false;
        if (user.getGoogleId() == null || !user.getGoogleId().equals(googleId)) {
            user.setGoogleId(googleId);
            updated = true;
        }
        if (name != null && !name.equals(user.getName())) {
            user.setName(name);
            updated = true;
        }
        if (picture != null && !picture.equals(user.getPicture())) {
            user.setPicture(picture);
            updated = true;
        }
        if (updated) {
            userRepository.save(user);
            log.debug("Updated user info");
        }

        // If user has no role, give them a temporary role to access registration
        String role = user.getRole() != null ? user.getRole().name() : "GUEST";
        log.info("Assigning role {} to user {}", role, email);
        
        return new DefaultOAuth2User(
            Collections.singleton(new SimpleGrantedAuthority("ROLE_" + role)),
            attributes,
            "sub"
        );
    }
}

