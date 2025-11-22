package org.internshipmanagement.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.internshipmanagement.model.User;
import org.internshipmanagement.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Optional;

@Controller
@RequiredArgsConstructor
@Slf4j
public class HomeController {

    private final UserService userService;

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/login/success")
    public String loginSuccess() {
        log.info("Processing login success");
        Optional<User> user = userService.getCurrentUser();
        if (user.isEmpty()) {
            log.warn("User not found after login, redirecting to login page");
            return "redirect:/login?error=true";
        }

        log.info("User logged in: {} (email: {})", user.get().getName(), user.get().getEmail());

        // Check if user needs to complete registration
        if (userService.needsRegistration(user.get())) {
            log.info("User needs registration, redirecting to role selection");
            return "redirect:/register/role";
        }

        User.Role role = user.get().getRole();
        log.info("Redirecting user with role {} to dashboard", role);
        return switch (role) {
            case STUDENT -> "redirect:/student/dashboard";
            case LECTURER -> "redirect:/lecturer/dashboard";
            case COMPANY -> "redirect:/company/dashboard";
            case ADMIN -> "redirect:/admin/dashboard";
        };
    }
}

