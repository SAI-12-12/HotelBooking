
package com.example.demo.controller;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.entity.Hotel;
import com.example.demo.repository.HotelRepository;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.ReviewRepository;

@Controller
public class HotelPageController {

    private final HotelRepository repo;
    private final BookingRepository bookingRepo;
    private final ReviewRepository reviewRepo;

    public HotelPageController(
            HotelRepository repo,
            BookingRepository bookingRepo,
            ReviewRepository reviewRepo) {

        this.repo = repo;
        this.bookingRepo = bookingRepo;
        this.reviewRepo = reviewRepo;
    }

    // Display normal home page
    @GetMapping("/")
    public String home(Model model) {

        List<Hotel> hotels = repo.findAll();

        model.addAttribute("hotels", hotels);

        addReviewStatistics(model, hotels);

        return "index";
    }

    // Search hotels by location and dates
    @GetMapping("/search")
    public String searchHotels(

            @RequestParam(required = false)
            String location,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate checkInDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate checkOutDate,

            Model model) {

        List<Hotel> hotels;

        boolean hasCheckIn = checkInDate != null;
        boolean hasCheckOut = checkOutDate != null;

        // Check whether both dates are selected
        if (hasCheckIn != hasCheckOut) {

            model.addAttribute(
                    "searchError",
                    "Please select both check-in and check-out dates."
            );

            hotels = location != null && !location.isBlank()
                    ? repo.findByLocationContainingIgnoreCase(location)
                    : repo.findAll();
        }

        // Search by dates
        else if (hasCheckIn && hasCheckOut) {

            if (checkInDate.isBefore(LocalDate.now())
                    || !checkOutDate.isAfter(checkInDate)) {

                model.addAttribute(
                        "searchError",
                        "Please enter valid check-in and check-out dates."
                );

                hotels = location != null && !location.isBlank()
                        ? repo.findByLocationContainingIgnoreCase(location)
                        : repo.findAll();

            } else {

                hotels = bookingRepo.findAvailableHotels(
                        checkInDate,
                        checkOutDate
                );

                // Filter by location if entered
                if (location != null && !location.isBlank()) {

                    String search = location.trim();

                    hotels = hotels.stream()
                            .filter(h -> h.getLocation() != null
                                    && h.getLocation().toLowerCase()
                                            .contains(search.toLowerCase()))
                            .toList();
                }
            }
        }

        // Search only by location
        else if (location != null && !location.isBlank()) {

            hotels = repo.findByLocationContainingIgnoreCase(location);
        }

        // Display all hotels
        else {

            hotels = repo.findAll();
        }

        model.addAttribute("hotels", hotels);
        model.addAttribute("searchLocation", location);
        model.addAttribute("checkInDate", checkInDate);
        model.addAttribute("checkOutDate", checkOutDate);

        // Add customer review statistics
        addReviewStatistics(model, hotels);

        return "index";
    }

    // Calculate average rating and review count for each hotel
    private void addReviewStatistics(Model model, List<Hotel> hotels) {

        Map<Integer, Map<String, Object>> reviewStats = new HashMap<>();

        for (Hotel hotel : hotels) {

            Double averageRating =
                    reviewRepo.getAverageRating(hotel.getId());

            long reviewCount =
                    reviewRepo.countByHotel_Id(hotel.getId());

            Map<String, Object> statistics = new HashMap<>();

            statistics.put(
                    "average",
                    averageRating == null ? 0.0 : averageRating
            );

            statistics.put("count", reviewCount);

            reviewStats.put(hotel.getId(), statistics);
        }

        model.addAttribute("reviewStats", reviewStats);
    }
}
