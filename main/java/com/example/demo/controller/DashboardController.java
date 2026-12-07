
package com.example.demo.controller;

import java.math.BigDecimal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.demo.repository.HotelRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.BookingRepository;

@Controller
public class DashboardController {

    private final HotelRepository hotelRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;

    public DashboardController(
            HotelRepository hotelRepository,
            UserRepository userRepository,
            BookingRepository bookingRepository) {

        this.hotelRepository = hotelRepository;
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        long totalHotels = hotelRepository.count();
        long totalCustomers = userRepository.countByRole("CUSTOMER");
        long totalBookings = bookingRepository.count();
        long confirmedBookings =
                bookingRepository.countByStatus("CONFIRMED");
        long cancelledBookings =
                bookingRepository.countByStatus("CANCELLED");

        BigDecimal totalRevenue = bookingRepository.getTotalRevenue();

        model.addAttribute("totalHotels", totalHotels);
        model.addAttribute("totalCustomers", totalCustomers);
        model.addAttribute("totalBookings", totalBookings);
        model.addAttribute("confirmedBookings", confirmedBookings);
        model.addAttribute("cancelledBookings", cancelledBookings);
        model.addAttribute("totalRevenue", totalRevenue);

        return "dashboard";
    }
}
