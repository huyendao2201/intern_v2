package org.internshipmanagement.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.internshipmanagement.model.*;
import org.internshipmanagement.service.RegistrationService;
import org.internshipmanagement.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/register")
@RequiredArgsConstructor
@Slf4j
public class RegistrationController {

    private final UserService userService;
    private final RegistrationService registrationService;

    @GetMapping("/role")
    public String chooseRole(Model model) {
        Optional<User> user = userService.getCurrentUser();
        if (user.isEmpty()) {
            return "redirect:/login";
        }
        
        // If user already has a role and completed profile, redirect to dashboard
        if (!userService.needsRegistration(user.get())) {
            return redirectToDashboard(user.get().getRole());
        }
        
        model.addAttribute("user", user.get());
        return "registration/choose-role";
    }

    @PostMapping("/role")
    public String selectRole(@RequestParam String role, RedirectAttributes redirectAttributes) {
        Optional<User> user = userService.getCurrentUser();
        if (user.isEmpty()) {
            return "redirect:/login";
        }
        
        try {
            User.Role userRole = User.Role.valueOf(role.toUpperCase());
            
            // Set role immediately when user selects it
            User currentUser = user.get();
            currentUser.setRole(userRole);
            userService.saveUser(currentUser);
            
            log.info("User {} selected role: {}", currentUser.getEmail(), userRole);
            return "redirect:/register/profile/" + role.toLowerCase();
        } catch (IllegalArgumentException e) {
            log.error("Invalid role: {}", role, e);
            redirectAttributes.addFlashAttribute("error", "Vai trò không hợp lệ");
            return "redirect:/register/role";
        }
    }

    @GetMapping("/profile/student")
    public String studentProfileForm(Model model) {
        Optional<User> user = userService.getCurrentUser();
        if (user.isEmpty()) {
            return "redirect:/login";
        }
        
        if (userService.hasCompletedProfile(user.get())) {
            return redirectToDashboard(user.get().getRole());
        }
        
        model.addAttribute("student", new Student());
        model.addAttribute("user", user.get());
        return "registration/student-form";
    }

    @PostMapping("/profile/student")
    public String submitStudentProfile(@ModelAttribute Student student,
                                      RedirectAttributes redirectAttributes) {
        try {
            registrationService.createStudentProfile(student);
            redirectAttributes.addFlashAttribute("success", "Đã đăng ký thành công!");
            return "redirect:/student/dashboard";
        } catch (Exception e) {
            log.error("Error creating student profile", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
            return "redirect:/register/profile/student";
        }
    }

    @GetMapping("/profile/lecturer")
    public String lecturerProfileForm(Model model) {
        Optional<User> user = userService.getCurrentUser();
        if (user.isEmpty()) {
            return "redirect:/login";
        }
        
        if (userService.hasCompletedProfile(user.get())) {
            return redirectToDashboard(user.get().getRole());
        }
        
        model.addAttribute("lecturer", new Lecturer());
        model.addAttribute("user", user.get());
        return "registration/lecturer-form";
    }

    @PostMapping("/profile/lecturer")
    public String submitLecturerProfile(@ModelAttribute Lecturer lecturer,
                                      RedirectAttributes redirectAttributes) {
        try {
            registrationService.createLecturerProfile(lecturer);
            redirectAttributes.addFlashAttribute("success", "Đã đăng ký thành công!");
            return "redirect:/lecturer/dashboard";
        } catch (Exception e) {
            log.error("Error creating lecturer profile", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
            return "redirect:/register/profile/lecturer";
        }
    }

    @GetMapping("/profile/company")
    public String companyProfileForm(Model model) {
        Optional<User> user = userService.getCurrentUser();
        if (user.isEmpty()) {
            return "redirect:/login";
        }
        
        if (userService.hasCompletedProfile(user.get())) {
            return redirectToDashboard(user.get().getRole());
        }
        
        model.addAttribute("company", new Company());
        model.addAttribute("user", user.get());
        return "registration/company-form";
    }

    @PostMapping("/profile/company")
    public String submitCompanyProfile(@ModelAttribute Company company,
                                      RedirectAttributes redirectAttributes) {
        try {
            registrationService.createCompanyProfile(company);
            redirectAttributes.addFlashAttribute("success", 
                "Đã đăng ký thành công! Thông tin công ty đang chờ được duyệt.");
            return "redirect:/company/dashboard";
        } catch (Exception e) {
            log.error("Error creating company profile", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
            return "redirect:/register/profile/company";
        }
    }

    private String redirectToDashboard(User.Role role) {
        return switch (role) {
            case STUDENT -> "redirect:/student/dashboard";
            case LECTURER -> "redirect:/lecturer/dashboard";
            case COMPANY -> "redirect:/company/dashboard";
            case ADMIN -> "redirect:/admin/dashboard";
        };
    }
}

