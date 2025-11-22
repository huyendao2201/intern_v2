package org.internshipmanagement.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Slf4j
public class OAuth2FailureHandler extends SimpleUrlAuthenticationFailureHandler {

    public OAuth2FailureHandler() {
        super("/login?error=true");
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException, ServletException {
        log.error("OAuth2 authentication failed", exception);
        log.error("Exception message: {}", exception.getMessage());
        log.error("Exception cause: {}", exception.getCause());
        
        // Log more details about the error
        if (exception.getCause() != null) {
            log.error("Root cause: {}", exception.getCause().getMessage());
            if (exception.getCause().getCause() != null) {
                log.error("Root cause of root cause: {}", exception.getCause().getCause().getMessage());
            }
        }
        
        // Check for specific error types
        String errorMessage = exception.getMessage();
        if (errorMessage != null) {
            if (errorMessage.contains("401") || errorMessage.contains("Unauthorized")) {
                log.error("OAuth2 401 Unauthorized - Check client-secret and redirect-uri configuration in Google Cloud Console");
                log.error("Current redirect-uri should be: http://localhost:8080/login/oauth2/code/google");
            } else if (errorMessage.contains("invalid_token")) {
                log.error("Invalid token - Token may have expired or been revoked");
            } else if (errorMessage.contains("access_denied")) {
                log.error("Access denied - User may have denied permission");
            }
        }
        
        // Safely redirect to login page with error
        try {
            String redirectUrl = "/login?error=true";
            response.sendRedirect(redirectUrl);
        } catch (Exception e) {
            log.error("Failed to redirect after OAuth2 failure", e);
            // Fallback to parent implementation
            super.onAuthenticationFailure(request, response, exception);
        }
    }
}

