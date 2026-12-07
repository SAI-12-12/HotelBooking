
package com.example.demo.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;

@Controller
public class CustomerProfileController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomerProfileController(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Display customer profile
    @GetMapping("/customer/profile")
    public String viewProfile(Authentication authentication, Model model) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Customer not found"));

        model.addAttribute("user", user);

        return "customer-profile";
    }

    // Update customer name and phone
    @PostMapping("/customer/update-profile")
    public String updateProfile(
            @RequestParam String name,
            @RequestParam String phone,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Customer not found"));

        if (name == null || name.isBlank()
                || phone == null || phone.isBlank()) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Name and phone are required.");

            return "redirect:/customer/profile";
        }

        user.setName(name.trim());
        user.setPhone(phone.trim());

        userRepository.save(user);

        redirectAttributes.addFlashAttribute(
                "successMessage", "Profile updated successfully!");

        return "redirect:/customer/profile";
    }

    // Display change password page
    @GetMapping("/customer/change-password")
    public String showChangePasswordPage() {

        return "change-password";
    }

    // Change customer password
    @PostMapping("/customer/change-password")
    public String changePassword(
            @RequestParam String currentPassword,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Customer not found"));

        // Verify current password
        if (!passwordEncoder.matches(
                currentPassword, user.getPassword())) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Current password is incorrect.");

            return "redirect:/customer/change-password";
        }

        // Validate new password
        if (newPassword == null || newPassword.length() < 8) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "New password must contain at least 8 characters.");

            return "redirect:/customer/change-password";
        }

        // Check confirmation
        if (!newPassword.equals(confirmPassword)) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage", "New passwords do not match.");

            return "redirect:/customer/change-password";
        }

        // Prevent reusing the current password
        if (passwordEncoder.matches(newPassword, user.getPassword())) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "New password must be different from current password.");

            return "redirect:/customer/change-password";
        }

        // Encode and save new password
        user.setPassword(passwordEncoder.encode(newPassword));

        userRepository.save(user);

        redirectAttributes.addFlashAttribute(
                "successMessage", "Password changed successfully!");

        return "redirect:/customer/change-password";
    }
}
