package com.example.demo.controller;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;

@Controller
public class UserController {

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserRepository userRepo,
                          PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    // Display registration page
    @GetMapping("/register")
    public String showRegister(Model model) {

        model.addAttribute("user", new User());

        return "register";
    }

    // Save customer registration
    @PostMapping("/saveUser")
    public String saveUser(@ModelAttribute User user, Model model) {

        if (user.getName() == null || user.getName().isBlank()
                || user.getEmail() == null || user.getEmail().isBlank()
                || user.getPassword() == null || user.getPassword().isBlank()
                || user.getPhone() == null || user.getPhone().isBlank()) {

            model.addAttribute("error", "Please fill in all fields.");
            model.addAttribute("user", user);

            return "register";
        }

        if (userRepo.existsByEmail(user.getEmail())) {

            model.addAttribute("error", "Email already registered.");
            model.addAttribute("user", user);

            return "register";
        }

        // Encrypt password before saving
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Customers cannot choose their own role
        user.setRole("CUSTOMER");

        userRepo.save(user);

        return "redirect:/login?registered=true";
    }

    // Display login page
    @GetMapping("/login")
    public String showLogin() {

        return "login";
    }
}
