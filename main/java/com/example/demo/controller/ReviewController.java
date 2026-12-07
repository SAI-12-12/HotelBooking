
package com.example.demo.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.entity.Hotel;
import com.example.demo.entity.Review;
import com.example.demo.entity.User;
import com.example.demo.repository.HotelRepository;
import com.example.demo.repository.ReviewRepository;
import com.example.demo.repository.UserRepository;

import org.springframework.security.core.Authentication;

@Controller
public class ReviewController {

    private final ReviewRepository reviewRepository;
    private final HotelRepository hotelRepository;
    private final UserRepository userRepository;

    public ReviewController(
            ReviewRepository reviewRepository,
            HotelRepository hotelRepository,
            UserRepository userRepository) {

        this.reviewRepository = reviewRepository;
        this.hotelRepository = hotelRepository;
        this.userRepository = userRepository;
    }

    // Display hotel details and reviews
    @GetMapping("/hotel/{id}")
    public String hotelDetails(
            @PathVariable int id,
            Model model,
            Authentication authentication) {

        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() ->
                    new IllegalArgumentException("Hotel not found"));

        List<Review> reviews =
                reviewRepository.findByHotel_IdOrderByCreatedAtDesc(id);

        Double averageRating = reviewRepository.getAverageRating(id);

        model.addAttribute("hotel", hotel);
        model.addAttribute("reviews", reviews);
        model.addAttribute("averageRating",
                averageRating == null ? 0.0 : averageRating);
        model.addAttribute("reviewCount",
                reviewRepository.countByHotel_Id(id));

        boolean hasReviewed = false;

        if (authentication != null && authentication.isAuthenticated()) {
            hasReviewed = reviewRepository
                    .existsByHotel_IdAndCustomerEmail(
                            id, authentication.getName());
        }

        model.addAttribute("hasReviewed", hasReviewed);

        return "hotel-details";
    }

    // Submit customer review
    @PostMapping("/hotel/{hotelId}/review")
    public String submitReview(
            @PathVariable int hotelId,
            @RequestParam int rating,
            @RequestParam String comment,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() ->
                    new IllegalArgumentException("Hotel not found"));

        String email = authentication.getName();

        if (rating < 1 || rating > 5) {
            redirectAttributes.addFlashAttribute(
                    "error", "Please select a rating between 1 and 5.");

            return "redirect:/hotel/" + hotelId;
        }

        if (comment == null || comment.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "error", "Please enter your review.");

            return "redirect:/hotel/" + hotelId;
        }

        if (reviewRepository.existsByHotel_IdAndCustomerEmail(
                hotelId, email)) {

            redirectAttributes.addFlashAttribute(
                    "error", "You have already reviewed this hotel.");

            return "redirect:/hotel/" + hotelId;
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new IllegalArgumentException("Customer not found"));

        Review review = new Review();

        review.setHotel(hotel);
        review.setCustomerName(user.getName());
        review.setCustomerEmail(email);
        review.setRating(rating);
        review.setComment(comment.trim());
        review.setCreatedAt(LocalDateTime.now());

        reviewRepository.save(review);

        redirectAttributes.addFlashAttribute(
                "success", "Your review has been submitted successfully!");

        return "redirect:/hotel/" + hotelId;
    }
}
