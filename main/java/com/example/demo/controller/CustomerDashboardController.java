
package com.example.demo.controller;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.entity.Booking;
import com.example.demo.entity.User;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.UserRepository;

@Controller
public class CustomerDashboardController {

    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;

    public CustomerDashboardController(
            UserRepository userRepository,
            BookingRepository bookingRepository) {

        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
    }

    // CUSTOMER DASHBOARD
    @GetMapping("/customer/dashboard")
    public String customerDashboard(
            Principal principal,
            Model model) {

        String email = principal.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Customer not found"));

        List<Booking> bookings =
                bookingRepository
                .findByCustomerEmailOrderByCheckInDateDesc(email);

        model.addAttribute("user", user);
        model.addAttribute("bookings", bookings);
        model.addAttribute("today", LocalDate.now());

        return "customerdashboard";
    }

    // CANCEL CUSTOMER BOOKING WITHOUT DELETING IT
    @PostMapping("/customer/cancel/{id}")
    public String cancelBooking(
            @PathVariable int id,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        String email = principal.getName();

        Booking booking =
                bookingRepository.findById(id).orElse(null);

        if (booking == null) {
            redirectAttributes.addFlashAttribute(
                    "error", "Booking not found.");

            return "redirect:/customer/dashboard";
        }

        // Check booking owner
        if (booking.getCustomerEmail() == null ||
            !booking.getCustomerEmail().equalsIgnoreCase(email)) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "You cannot cancel another customer's booking.");

            return "redirect:/customer/dashboard";
        }

        // Check if already cancelled
        if ("CANCELLED".equalsIgnoreCase(booking.getStatus())) {

            redirectAttributes.addFlashAttribute(
                    "error", "This booking is already cancelled.");

            return "redirect:/customer/dashboard";
        }

        // Prevent cancellation of past bookings
        if (booking.getCheckInDate().isBefore(LocalDate.now())) {

            redirectAttributes.addFlashAttribute(
                    "error", "Past bookings cannot be cancelled.");

            return "redirect:/customer/dashboard";
        }

        // Update status instead of deleting
        booking.setStatus("CANCELLED");
        bookingRepository.save(booking);

        redirectAttributes.addFlashAttribute(
                "success",
                "Your booking has been cancelled successfully.");

        return "redirect:/customer/dashboard";
    }
}
