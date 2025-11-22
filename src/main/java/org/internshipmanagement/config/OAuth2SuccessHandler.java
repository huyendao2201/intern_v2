package org.internshipmanagement.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.internshipmanagement.model.User;
import org.internshipmanagement.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserService userService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        log.info("OAuth2 authentication successful");
        
        try {
            // Get user from database
            Optional<User> user = userService.getCurrentUser();
            
            if (user.isEmpty()) {
                log.error("User not found after OAuth2 authentication");
                getRedirectStrategy().sendRedirect(request, response, "/login?error=user_not_found");
                return;
            }

            User currentUser = user.get();
            log.info("User authenticated: {} (email: {}, role: {})", 
                currentUser.getName(), currentUser.getEmail(), currentUser.getRole());

            // Determine redirect URL based on user status
            String redirectUrl = determineRedirectUrl(currentUser);
            log.info("Redirecting to: {}", redirectUrl);
            
            getRedirectStrategy().sendRedirect(request, response, redirectUrl);
        } catch (Exception e) {
            log.error("Error processing OAuth2 success", e);
            getRedirectStrategy().sendRedirect(request, response, "/login?error=processing_failed");
        }
    }

    private String determineRedirectUrl(User user) {
        // Check if user needs to complete registration
        if (userService.needsRegistration(user)) {
            log.info("User needs registration, redirecting to role selection");
            return "/register/role";
        }

        // Redirect to appropriate dashboard based on role
        User.Role role = user.getRole();
        if (role == null) {
            log.warn("User has no role, redirecting to role selection");
            return "/register/role";
        }

        log.info("Redirecting user with role {} to dashboard", role);
        return switch (role) {
            case STUDENT -> "/student/dashboard";
            case LECTURER -> "/lecturer/dashboard";
            case COMPANY -> "/company/dashboard";
            case ADMIN -> "/admin/dashboard";
        };
    }
}

