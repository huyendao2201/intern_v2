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

        // Only allow login if email exists in system
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> {
                log.warn("Login attempt with email not in system: {}", email);
                throw new OAuth2AuthenticationException(
                    "Email " + email + " không tồn tại trong hệ thống. " +
                    "Vui lòng liên hệ quản trị viên để được cấp quyền truy cập."
                );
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

        // User must have a role assigned by admin
        if (user.getRole() == null) {
            log.warn("User {} has no role assigned", email);
            throw new OAuth2AuthenticationException(
                "Tài khoản của bạn chưa được phân quyền. Vui lòng liên hệ quản trị viên."
            );
        }
        
        String role = user.getRole().name();
        log.info("User {} logged in with role {}", email, role);
        
        return new DefaultOAuth2User(
            Collections.singleton(new SimpleGrantedAuthority("ROLE_" + role)),
            attributes,
            "sub"
        );
    }
}

